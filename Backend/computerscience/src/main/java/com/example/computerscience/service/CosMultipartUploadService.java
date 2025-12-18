package com.example.computerscience.service;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.exception.CosServiceException;
import com.qcloud.cos.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * COS 分片上传服务
 * 实现大文件分片直传 COS，不落本地磁盘
 */
@Service
public class CosMultipartUploadService {
    
    private static final Logger logger = LoggerFactory.getLogger(CosMultipartUploadService.class);
    
    @Autowired(required = false)
    private CloudStorageService cloudStorageService;
    
    @Autowired(required = false)
    private RedisProgressService redisProgressService;
    
    @Value("${cos.bucket-name:}")
    private String bucketName;
    
    /**
     * 初始化分片上传
     * @param cosKey COS存储键（文件名路径）
     * @param contentType MIME类型（可选）
     * @return uploadId（用于后续上传分片）
     */
    public String initMultipartUpload(String cosKey, String contentType) {
        if (!cloudStorageService.isCloudStorageEnabled()) {
            throw new RuntimeException("COS未启用，无法进行分片上传");
        }
        
        COSClient cosClient = cloudStorageService.getCosClient();
        if (cosClient == null) {
            throw new RuntimeException("COS客户端未初始化");
        }
        
        try {
            InitiateMultipartUploadRequest request = new InitiateMultipartUploadRequest(bucketName, cosKey);
            
            // 设置存储类型和权限
            request.setStorageClass(StorageClass.Standard);
            request.setCannedACL(CannedAccessControlList.Private);
            
            // 设置ContentType（如果提供）
            if (contentType != null && !contentType.isEmpty()) {
                ObjectMetadata metadata = new ObjectMetadata();
                metadata.setContentType(contentType);
                request.setObjectMetadata(metadata);
            }
            
            InitiateMultipartUploadResult result = cosClient.initiateMultipartUpload(request);
            String uploadId = result.getUploadId();
            
            logger.info("初始化分片上传成功: cosKey={}, uploadId={}", cosKey, uploadId);
            
            // 保存 uploadId 到 Redis（用于后续查询）
            if (redisProgressService != null) {
                redisProgressService.saveMultipartUploadId(cosKey, uploadId);
            }
            
            return uploadId;
            
        } catch (CosServiceException e) {
            logger.error("COS服务异常: {} - {}", e.getErrorCode(), e.getErrorMessage(), e);
            throw new RuntimeException("初始化分片上传失败: " + e.getErrorMessage(), e);
        } catch (CosClientException e) {
            logger.error("COS客户端异常: {}", e.getMessage(), e);
            throw new RuntimeException("初始化分片上传失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 上传分片
     * @param cosKey COS存储键
     * @param uploadId 分片上传ID
     * @param partNumber 分片编号（从1开始）
     * @param inputStream 分片数据流
     * @return ETag（用于完成分片上传）
     */
    public String uploadPart(String cosKey, String uploadId, int partNumber, InputStream inputStream) {
        throw new UnsupportedOperationException("请使用 uploadPart(cosKey, uploadId, partNumber, partSize, inputStream)");
    }

    /**
     * 上传分片（必须提供 partSize）
     */
    public String uploadPart(String cosKey, String uploadId, int partNumber, long partSize, InputStream inputStream) {
        if (!cloudStorageService.isCloudStorageEnabled()) {
            throw new RuntimeException("COS未启用，无法上传分片");
        }
        
        COSClient cosClient = cloudStorageService.getCosClient();
        if (cosClient == null) {
            throw new RuntimeException("COS客户端未初始化");
        }
        
        try {
            UploadPartRequest request = new UploadPartRequest();
            request.setBucketName(bucketName);
            request.setKey(cosKey);
            request.setUploadId(uploadId);
            request.setPartNumber(partNumber);
            request.setInputStream(inputStream);
            request.setPartSize(partSize);
            
            UploadPartResult result = cosClient.uploadPart(request);
            String etag = result.getETag();
            
            logger.debug("上传分片成功: cosKey={}, uploadId={}, partNumber={}, etag={}", 
                cosKey, uploadId, partNumber, etag);
            
            // 保存 partNumber -> ETag 映射到 Redis
            if (redisProgressService != null) {
                redisProgressService.savePartEtag(cosKey, uploadId, partNumber, etag);
            }
            
            return etag;
            
        } catch (CosServiceException e) {
            logger.error("COS服务异常: {} - {}", e.getErrorCode(), e.getErrorMessage(), e);
            throw new RuntimeException("上传分片失败: " + e.getErrorMessage(), e);
        } catch (CosClientException e) {
            logger.error("COS客户端异常: {}", e.getMessage(), e);
            throw new RuntimeException("上传分片失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 完成分片上传（合并所有分片）
     * @param cosKey COS存储键
     * @param uploadId 分片上传ID
     * @param partETags 所有分片的 partNumber 和 ETag 列表
     * @return 最终文件的访问URL
     */
    public String completeMultipartUpload(String cosKey, String uploadId, List<PartETag> partETags) {
        if (!cloudStorageService.isCloudStorageEnabled()) {
            throw new RuntimeException("COS未启用，无法完成分片上传");
        }
        
        COSClient cosClient = cloudStorageService.getCosClient();
        if (cosClient == null) {
            throw new RuntimeException("COS客户端未初始化");
        }
        
        try {
            CompleteMultipartUploadRequest request = new CompleteMultipartUploadRequest(
                bucketName, 
                cosKey, 
                uploadId, 
                partETags
            );
            
            cosClient.completeMultipartUpload(request);
            
            logger.info("完成分片上传成功: cosKey={}, uploadId={}, partCount={}", 
                cosKey, uploadId, partETags.size());
            
            // 清理 Redis 中的分片上传记录
            if (redisProgressService != null) {
                redisProgressService.clearMultipartUpload(cosKey, uploadId);
            }
            
            // 返回标准文件URL
            return "/api/files/" + cosKey;
            
        } catch (CosServiceException e) {
            logger.error("COS服务异常: {} - {}", e.getErrorCode(), e.getErrorMessage(), e);
            throw new RuntimeException("完成分片上传失败: " + e.getErrorMessage(), e);
        } catch (CosClientException e) {
            logger.error("COS客户端异常: {}", e.getMessage(), e);
            throw new RuntimeException("完成分片上传失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 取消分片上传（清理未完成的分片）
     * @param cosKey COS存储键
     * @param uploadId 分片上传ID
     */
    public void abortMultipartUpload(String cosKey, String uploadId) {
        if (!cloudStorageService.isCloudStorageEnabled()) {
            return;
        }
        
        COSClient cosClient = cloudStorageService.getCosClient();
        if (cosClient == null) {
            return;
        }
        
        try {
            AbortMultipartUploadRequest request = new AbortMultipartUploadRequest(
                bucketName, 
                cosKey, 
                uploadId
            );
            
            cosClient.abortMultipartUpload(request);
            
            logger.info("取消分片上传成功: cosKey={}, uploadId={}", cosKey, uploadId);
            
            // 清理 Redis 中的分片上传记录
            if (redisProgressService != null) {
                redisProgressService.clearMultipartUpload(cosKey, uploadId);
            }
            
        } catch (Exception e) {
            logger.error("取消分片上传失败: cosKey={}, uploadId={}", cosKey, uploadId, e);
        }
    }
    
    /**
     * 从 Redis 获取已上传的分片 ETag 列表
     * @param cosKey COS存储键
     * @param uploadId 分片上传ID
     * @return PartETag 列表
     */
    public List<PartETag> getUploadedParts(String cosKey, String uploadId) {
        if (redisProgressService == null) {
            return new ArrayList<>();
        }
        
        Map<Integer, String> partETags = redisProgressService.getPartETags(cosKey, uploadId);
        List<PartETag> result = new ArrayList<>();
        
        for (Map.Entry<Integer, String> entry : partETags.entrySet()) {
            result.add(new PartETag(entry.getKey(), entry.getValue()));
        }
        
        return result;
    }
    
    // 不再使用反射获取 COSClient
}


