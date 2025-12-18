package com.example.computerscience.service;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.exception.CosServiceException;
import com.qcloud.cos.http.HttpMethodName;
import com.qcloud.cos.model.*;
import com.qcloud.cos.region.Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;

/**
 * 云存储服务（腾讯云COS）
 * 支持文件上传、删除、生成临时访问URL等功能
 */
@Service
public class CloudStorageService {
    
    private static final Logger logger = LoggerFactory.getLogger(CloudStorageService.class);
    
    @Value("${cloud.storage.type:local}") // local/cos
    private String storageType;
    
    @Value("${cos.secret-id:}")
    private String secretId;
    
    @Value("${cos.secret-key:}")
    private String secretKey;
    
    @Value("${cos.region:ap-chengdu}")
    private String region;
    
    @Value("${cos.bucket-name:}")
    private String bucketName;
    
    @Value("${cos.domain:}") // 自定义域名，可选
    private String domain;
    
    private COSClient cosClient;
    
    @PostConstruct
    public void init() {
        if ("cos".equals(storageType) && secretId != null && !secretId.isEmpty() && !secretId.startsWith("your-")) {
            try {
                COSCredentials cred = new BasicCOSCredentials(secretId, secretKey);
                Region regionObj = new Region(region);
                ClientConfig clientConfig = new ClientConfig(regionObj);
                cosClient = new COSClient(cred, clientConfig);
                logger.info("腾讯云COS客户端初始化成功，存储桶: {}, 地域: {}", bucketName, region);
            } catch (Exception e) {
                logger.error("腾讯云COS客户端初始化失败", e);
                cosClient = null;
            }
        } else {
            logger.info("使用本地存储模式 (storageType={}, secretId配置={})", 
                storageType, secretId != null && !secretId.isEmpty() ? "已配置" : "未配置");
        }
    }
    
    @PreDestroy
    public void destroy() {
        if (cosClient != null) {
            cosClient.shutdown();
            logger.info("腾讯云COS客户端已关闭");
        }
    }
    
    /**
     * 上传文件到云存储
     * @param fileName 文件名（包含路径）
     * @param inputStream 文件输入流
     * @return 文件访问URL（后端代理URL，需要通过getFileUrl获取临时URL）
     */
    public String uploadFile(String fileName, InputStream inputStream) {
        if ("cos".equals(storageType) && cosClient != null) {
            return uploadToCOS(fileName, inputStream);
        }
        // 降级到本地存储
        return null;
    }
    
    /**
     * 上传到腾讯云COS
     */
    private String uploadToCOS(String fileName, InputStream inputStream) {
        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                bucketName, 
                fileName, 
                inputStream, 
                null
            );
            
            // 设置存储类型：标准存储
            putObjectRequest.setStorageClass(StorageClass.Standard);
            
            // 设置权限：私有读写（只有有密钥的人可以访问）
            putObjectRequest.setCannedAcl(CannedAccessControlList.Private);
            
            // 上传文件
            PutObjectResult putObjectResult = cosClient.putObject(putObjectRequest);
            
            logger.info("文件上传到COS成功: {}, ETag: {}", fileName, putObjectResult.getETag());
            
            // 返回标准文件URL，StaticFileController会自动处理云存储
            return "/api/files/" + fileName;
            
        } catch (CosServiceException e) {
            logger.error("COS服务异常: {} - {}", e.getErrorCode(), e.getErrorMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getErrorMessage(), e);
        } catch (CosClientException e) {
            logger.error("COS客户端异常: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("文件上传异常: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 生成文件访问URL（带签名，可设置过期时间）
     * @param fileName 文件名
     * @param expireTime 过期时间（毫秒），默认1小时
     * @return 带签名的临时URL
     */
    public String getFileUrl(String fileName, long expireTime) {
        if ("cos".equals(storageType) && cosClient != null) {
            try {
                Date expirationDate = new Date(System.currentTimeMillis() + expireTime);
                GeneratePresignedUrlRequest req = new GeneratePresignedUrlRequest(
                    bucketName, 
                    fileName, 
                    HttpMethodName.GET
                );
                req.setExpiration(expirationDate);
                URL url = cosClient.generatePresignedUrl(req);
                return url.toString();
            } catch (Exception e) {
                logger.error("生成文件访问URL失败: {}", fileName, e);
                return null;
            }
        }
        // 本地存储模式，返回本地路径
        return "/api/files/" + fileName;
    }
    
    /**
     * 生成文件访问URL（默认1小时过期）
     */
    public String getFileUrl(String fileName) {
        return getFileUrl(fileName, 3600000); // 1小时
    }
    
    /**
     * 删除文件
     */
    public boolean deleteFile(String fileName) {
        if ("cos".equals(storageType) && cosClient != null) {
            try {
                cosClient.deleteObject(bucketName, fileName);
                logger.info("文件从COS删除成功: {}", fileName);
                return true;
            } catch (Exception e) {
                logger.error("文件删除失败: {}", fileName, e);
                return false;
            }
        }
        return false;
    }
    
    /**
     * 检查文件是否存在
     */
    public boolean fileExists(String fileName) {
        if ("cos".equals(storageType) && cosClient != null) {
            try {
                return cosClient.doesObjectExist(bucketName, fileName);
            } catch (Exception e) {
                logger.error("检查文件存在性失败: {}", fileName, e);
                return false;
            }
        }
        return false;
    }
    
    /**
     * 是否启用云存储
     */
    public boolean isCloudStorageEnabled() {
        return "cos".equals(storageType) && cosClient != null;
    }

    /**
     * 获取 COSClient（仅在启用COS时可用）
     * 供 multipart upload 等高级能力使用
     */
    public COSClient getCosClient() {
        return cosClient;
    }
}

