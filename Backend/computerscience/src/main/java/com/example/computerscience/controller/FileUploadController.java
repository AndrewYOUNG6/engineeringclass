package com.example.computerscience.controller;

import com.example.computerscience.model.FileUploadRequest;
import com.example.computerscience.model.FileUploadResponse;
import com.example.computerscience.service.UploadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    private static final Logger logger = LoggerFactory.getLogger(FileUploadController.class);
    
    @Autowired
    private UploadService uploadService;

    /**
     * 文件分片上传接口
     * 仅允许教师和管理者上传
     */
    @PostMapping("/chunk")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    public FileUploadResponse uploadChunk(@ModelAttribute FileUploadRequest request) {
        try {
            logger.info("Received chunk upload request for file: {}", request.getFileName());
            return uploadService.uploadChunk(request);
        } catch (MaxUploadSizeExceededException e) {
            logger.error("File size exceeded limit: {}", e.getMessage());
            FileUploadResponse response = new FileUploadResponse();
            response.setSuccess(false);
            response.setMessage("文件大小超过限制");
            return response;
        } catch (Exception e) {
            logger.error("Error processing chunk upload: {}", e.getMessage(), e);
            FileUploadResponse response = new FileUploadResponse();
            response.setSuccess(false);
            response.setMessage("上传处理失败: " + e.getMessage());
            return response;
        }
    }

    @GetMapping("/progress/{fileIdentifier}")
    public FileUploadResponse getUploadProgress(@PathVariable String fileIdentifier) {
        try {
            logger.info("Requesting upload progress for file: {}", fileIdentifier);
            return uploadService.getUploadProgress(fileIdentifier);
        } catch (Exception e) {
            logger.error("Error getting upload progress: {}", e.getMessage(), e);
            FileUploadResponse response = new FileUploadResponse();
            response.setSuccess(false);
            response.setMessage("获取上传进度失败: " + e.getMessage());
            return response;
        }
    }

    @GetMapping("/chunks/{fileIdentifier}")
    public FileUploadResponse checkUploadedChunks(@PathVariable String fileIdentifier) {
        try {
            logger.info("Checking uploaded chunks for file: {}", fileIdentifier);
            return uploadService.checkUploadedChunks(fileIdentifier);
        } catch (Exception e) {
            logger.error("Error checking uploaded chunks: {}", e.getMessage(), e);
            FileUploadResponse response = new FileUploadResponse();
            response.setSuccess(false);
            response.setMessage("检查已上传分片失败: " + e.getMessage());
            return response;
        }
    }
}