package com.example.computerscience.service;

import com.example.computerscience.model.FileUploadRequest;
import com.example.computerscience.model.FileUploadResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class UploadService {

    @Autowired
    private RedisProgressService redisProgressService;

    @Autowired
    private FileStorageService fileStorageService;
    
    @Autowired(required = false)
    private CloudStorageService cloudStorageService;

    public FileUploadResponse uploadChunk(FileUploadRequest request) {
        FileUploadResponse response = new FileUploadResponse();

        try {
            // 检查分片是否已经上传
            if (redisProgressService.isChunkUploaded(request.getFileIdentifier(), request.getChunkNumber())) {
                response.setSuccess(true);
                response.setMessage("分片已存在");
                response.setFileIdentifier(request.getFileIdentifier());
                return response;
            }

            // 保存分片
            fileStorageService.saveChunk(
                    request.getFileIdentifier(),
                    request.getChunkNumber(),
                    request.getFile()
            );

            // 更新Redis中的上传进度
            redisProgressService.saveUploadProgress(request.getFileIdentifier(), request.getTotalChunks());
            redisProgressService.markChunkUploaded(request.getFileIdentifier(), request.getChunkNumber());

            // 检查是否所有分片都已上传完成
            // 对于单分片文件（totalChunks = 1），直接合并，不依赖 Redis
            boolean isComplete = false;
            if (request.getTotalChunks() == 1) {
                // 单分片文件，直接完成
                isComplete = true;
            } else {
                // 多分片文件，检查 Redis 进度
                isComplete = redisProgressService.isUploadComplete(request.getFileIdentifier());
            }

            if (isComplete) {
                // 合并所有分片
                String filePath = fileStorageService.mergeChunks(
                        request.getFileIdentifier(),
                        request.getFileName(),
                        request.getTotalChunks()
                );

                // 清理Redis中的进度记录
                redisProgressService.clearProgress(request.getFileIdentifier());

                // 生成文件访问URL
                String fileUrl;
                if (cloudStorageService != null && cloudStorageService.isCloudStorageEnabled()) {
                    // 云存储：filePath应该是 /api/files/{filename} 格式
                    // 如果返回的是旧格式 /api/files/url/{filename}，需要修复
                    if (filePath != null && filePath.startsWith("/api/files/url/")) {
                        // 修复旧格式URL
                        fileUrl = filePath.replace("/api/files/url/", "/api/files/");
                    } else {
                        fileUrl = filePath;
                    }
                } else {
                    // 本地存储：返回本地路径
                    fileUrl = "/api/files/" + request.getFileName();
                }

                response.setSuccess(true);
                response.setMessage("文件上传完成");
                response.setFileIdentifier(request.getFileIdentifier());
                response.setFilePath(filePath);
                response.setFileUrl(fileUrl);
            } else {
                // 返回当前上传进度
                double percentage = redisProgressService.getUploadPercentage(request.getFileIdentifier());
                List<Integer> uploadedChunks = redisProgressService.getUploadedChunks(request.getFileIdentifier());
                int totalChunks = request.getTotalChunks();

                FileUploadResponse.UploadProgress progress = new FileUploadResponse.UploadProgress();
                progress.setUploadedChunks(uploadedChunks);
                progress.setTotalChunks(totalChunks);
                progress.setPercentage(percentage);

                response.setSuccess(true);
                response.setMessage("分片上传成功");
                response.setFileIdentifier(request.getFileIdentifier());
                response.setProgress(progress);
            }
        } catch (IOException e) {
            response.setSuccess(false);
            response.setMessage("文件上传失败: " + e.getMessage());
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("文件上传失败: " + e.getMessage());
        }

        return response;
    }

    public FileUploadResponse getUploadProgress(String fileIdentifier) {
        FileUploadResponse response = new FileUploadResponse();

        try {
            double percentage = redisProgressService.getUploadPercentage(fileIdentifier);
            List<Integer> uploadedChunks = redisProgressService.getUploadedChunks(fileIdentifier);
            int totalChunks = redisProgressService.getTotalChunks(fileIdentifier);

            if (totalChunks == 0) {
                response.setSuccess(false);
                response.setMessage("未找到上传进度");
                return response;
            }

            FileUploadResponse.UploadProgress progress = new FileUploadResponse.UploadProgress();
            progress.setUploadedChunks(uploadedChunks);
            progress.setTotalChunks(totalChunks);
            progress.setPercentage(percentage);

            response.setSuccess(true);
            response.setMessage("获取上传进度成功");
            response.setFileIdentifier(fileIdentifier);
            response.setProgress(progress);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("获取上传进度失败: " + e.getMessage());
        }

        return response;
    }

    public FileUploadResponse checkUploadedChunks(String fileIdentifier) {
        FileUploadResponse response = new FileUploadResponse();

        try {
            List<Integer> uploadedChunks = redisProgressService.getUploadedChunks(fileIdentifier);
            int totalChunks = redisProgressService.getTotalChunks(fileIdentifier);

            FileUploadResponse.UploadProgress progress = new FileUploadResponse.UploadProgress();
            progress.setUploadedChunks(uploadedChunks);
            progress.setTotalChunks(totalChunks);
            if (totalChunks > 0) {
                progress.setPercentage(redisProgressService.getUploadPercentage(fileIdentifier));
            }

            response.setSuccess(true);
            response.setMessage("获取已上传分片成功");
            response.setFileIdentifier(fileIdentifier);
            response.setProgress(progress);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("获取已上传分片失败: " + e.getMessage());
        }

        return response;
    }
}