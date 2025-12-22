package com.example.computerscience.controller;

import com.example.computerscience.config.FileUploadConfig;
import com.example.computerscience.service.CloudStorageService;
import com.example.computerscience.util.XssSanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.InputStreamResource;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * 静态文件访问控制器
 * 提供对上传文件的访问支持，支持视频播放和正确的MIME类型
 * 支持云存储（腾讯云COS）和本地存储两种模式
 */
@RestController
@RequestMapping("/api/files")
public class StaticFileController {

    private static final Logger logger = LoggerFactory.getLogger(StaticFileController.class);

    @Autowired
    private FileUploadConfig fileUploadConfig;
    
    @Autowired(required = false)
    private CloudStorageService cloudStorageService;

    /**
     * 获取文件访问URL（支持云存储和本地存储）
     * 如果使用云存储，返回带签名的临时URL
     * 如果使用本地存储，返回本地路径
     */
    @GetMapping("/url/{filename:.+}")
    public ResponseEntity<Map<String, String>> getFileUrl(@PathVariable String filename) {
        Map<String, String> response = new HashMap<>();
        
        try {
            // 1. 检测路径遍历攻击
            if (XssSanitizer.containsPathTraversal(filename)) {
                logger.warn("检测到路径遍历攻击尝试: filename={}", filename);
                response.put("error", "文件名包含非法字符");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 2. 清理文件名
            String sanitizedFilename = XssSanitizer.sanitizeFilename(filename, fileUploadConfig.getStorageDir());
            if (sanitizedFilename == null) {
                logger.warn("文件名清理失败，可能存在路径遍历攻击: filename={}", filename);
                response.put("error", "文件名无效");
                return ResponseEntity.badRequest().body(response);
            }
            
            String fileUrl;
            
            // 如果启用了云存储，生成临时URL
            if (cloudStorageService != null && cloudStorageService.isCloudStorageEnabled()) {
                // 生成1小时有效的临时URL（使用清理后的文件名）
                fileUrl = cloudStorageService.getFileUrl(sanitizedFilename, 3600000);
                if (fileUrl == null) {
                    return ResponseEntity.notFound().build();
                }
            } else {
                // 本地存储，验证路径安全性
                Path basePath = Paths.get(fileUploadConfig.getStorageDir()).toAbsolutePath().normalize();
                Path filePath = basePath.resolve(sanitizedFilename).normalize();
                
                if (!XssSanitizer.isPathSafe(filePath, basePath)) {
                    logger.warn("文件路径不在允许的目录内: filePath={}, basePath={}", filePath, basePath);
                    response.put("error", "文件路径无效");
                    return ResponseEntity.badRequest().body(response);
                }
                
                File file = filePath.toFile();
                if (!file.exists()) {
                    return ResponseEntity.notFound().build();
                }
                fileUrl = "/api/files/" + sanitizedFilename;
            }
            
            response.put("url", fileUrl);
            response.put("filename", sanitizedFilename);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("文件名参数无效: filename={}, error={}", filename, e.getMessage());
            response.put("error", "文件名参数无效");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("获取文件URL失败: filename={}", filename, e);
            response.put("error", "服务器内部错误");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 访问上传的文件
     * 如果使用云存储，重定向到临时URL
     * 如果使用本地存储，直接返回文件
     * @param filename 文件名
     * @param rangeHeader Range请求头，用于视频断点续传
     * @return 文件资源或重定向
     */
    @GetMapping("/{filename:.+}")
    public ResponseEntity<?> getFile(
            @PathVariable String filename,
            @RequestHeader(value = "Range", required = false) String rangeHeader) {
        
        try {
            // 兼容旧格式URL：/api/files/url/{filename} -> /api/files/{filename}
            if (filename.startsWith("url/")) {
                filename = filename.substring(4); // 移除 "url/" 前缀
                logger.info("检测到旧格式URL，已修复: {}", filename);
            }
            
            logger.info("文件访问请求: filename={}, rangeHeader={}, cloudStorageEnabled={}", 
                filename, rangeHeader, cloudStorageService != null && cloudStorageService.isCloudStorageEnabled());
            
            // 1. 检测路径遍历攻击
            if (XssSanitizer.containsPathTraversal(filename)) {
                logger.warn("检测到路径遍历攻击尝试: filename={}", filename);
                return ResponseEntity.badRequest().build();
            }
            
            // 2. 清理文件名
            String sanitizedFilename = XssSanitizer.sanitizeFilename(filename, fileUploadConfig.getStorageDir());
            if (sanitizedFilename == null) {
                logger.warn("文件名清理失败，可能存在路径遍历攻击: filename={}", filename);
                return ResponseEntity.badRequest().build();
            }
            
            // 使用清理后的文件名继续处理
            filename = sanitizedFilename;
        
        // 如果使用云存储，代理文件内容（而不是重定向，因为重定向对img/video标签不工作）
        if (cloudStorageService != null && cloudStorageService.isCloudStorageEnabled()) {
            logger.info("使用云存储模式，原始文件名: {}", filename);
            
            // 确保文件名格式正确（移除可能的前导斜杠）
            if (filename.startsWith("/")) {
                filename = filename.substring(1);
                logger.info("移除前导斜杠后的文件名: {}", filename);
            }
            
            // 移除 /api/files/ 前缀（如果存在）
            if (filename.startsWith("api/files/")) {
                filename = filename.substring("api/files/".length());
                logger.info("移除 /api/files/ 前缀后的文件名: {}", filename);
            }
            
            // 记录最终用于COS访问的文件名
            logger.info("最终用于COS访问的文件名: {}", filename);
            
            // 先检查文件是否存在（用于调试）
            boolean fileExists = cloudStorageService.fileExists(filename);
            logger.info("COS文件存在性检查: filename={}, exists={}", filename, fileExists);
            
            // 尝试生成临时URL（即使fileExists检查失败，也尝试生成URL，因为检查可能不准确）
            logger.info("开始生成临时URL，文件名: {}", filename);
            
            try {
                // 生成临时URL（1小时有效）
                String tempUrl = cloudStorageService.getFileUrl(filename, 3600000);
                if (tempUrl == null || tempUrl.isEmpty()) {
                    logger.error("无法生成文件临时URL: {}", filename);
                    // 如果无法生成URL，再检查文件是否存在
                    boolean exists = cloudStorageService.fileExists(filename);
                    logger.info("文件存在于COS检查结果: filename={}, exists={}", filename, exists);
                    if (!exists) {
                        logger.warn("文件不存在于COS: {}", filename);
                        // 尝试列出COS中的文件来调试
                        logger.warn("请检查COS中是否存在文件: {}", filename);
                        return ResponseEntity.notFound().build();
                    }
                    // 如果文件存在但无法生成URL，返回服务器错误
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                }
                
                logger.info("已生成临时URL（前100字符）: {}", 
                    tempUrl.length() > 100 ? tempUrl.substring(0, 100) + "..." : tempUrl);
            
                try {
                // 从COS临时URL获取文件流
                URL url = new URL(tempUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000); // 10秒连接超时
                connection.setReadTimeout(60000); // 60秒读取超时
                
                // 处理Range请求（视频播放需要）
                if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                    connection.setRequestProperty("Range", rangeHeader);
                    logger.info("设置Range请求头: {}", rangeHeader);
                }
                
                int responseCode = connection.getResponseCode();
                logger.info("COS响应码: {}, filename={}", responseCode, filename);
                
                // 如果是206 Partial Content或200 OK，代理文件内容
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_PARTIAL) {
                    InputStream inputStream = connection.getInputStream();
                    String contentType = connection.getContentType();
                    if (contentType == null || contentType.isEmpty()) {
                        contentType = determineContentType(filename);
                    }
                    
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.parseMediaType(contentType != null ? contentType : "application/octet-stream"));
                    headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"");
                    
                    // 处理Content-Range和Content-Length
                    String contentRange = connection.getHeaderField("Content-Range");
                    String contentLength = connection.getHeaderField("Content-Length");
                    
                    if (contentRange != null) {
                        headers.add(HttpHeaders.CONTENT_RANGE, contentRange);
                        headers.add(HttpHeaders.ACCEPT_RANGES, "bytes");
                    }
                    if (contentLength != null) {
                        headers.setContentLength(Long.parseLong(contentLength));
                    }
                    
                    // 对于视频/音频，支持范围请求
                    if (contentType != null && (contentType.startsWith("video/") || contentType.startsWith("audio/"))) {
                        headers.add(HttpHeaders.ACCEPT_RANGES, "bytes");
                    }
                    
                    InputStreamResource resource = new InputStreamResource(inputStream);
                    
                    HttpStatus status = responseCode == HttpURLConnection.HTTP_PARTIAL 
                        ? HttpStatus.PARTIAL_CONTENT 
                        : HttpStatus.OK;
                    
                    return ResponseEntity.status(status)
                            .headers(headers)
                            .body(resource);
                } else {
                    // 读取错误响应
                    InputStream errorStream = connection.getErrorStream();
                    String errorMessage = "未知错误";
                    if (errorStream != null) {
                        try {
                            byte[] errorBytes = new byte[1024];
                            int len = errorStream.read(errorBytes);
                            if (len > 0) {
                                errorMessage = new String(errorBytes, 0, len);
                            }
                        } catch (IOException ex) {
                            // 忽略
                        }
                    }
                    logger.error("从COS获取文件失败，响应码: {}, 错误信息: {}", responseCode, errorMessage);
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                }
            } catch (Exception e) {
                logger.error("生成或访问COS文件URL时发生异常: filename={}, 错误: {}", filename, e.getMessage(), e);
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
            } catch (Exception e) {
                logger.error("处理COS文件请求时发生异常: filename={}, 错误: {}", filename, e.getMessage(), e);
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }
        
            // 本地存储模式的原有逻辑
            // 构建文件路径，使用配置中的存储目录
            Path basePath = Paths.get(fileUploadConfig.getStorageDir()).toAbsolutePath().normalize();
            Path filePath = basePath.resolve(filename).normalize();
            
            // 验证路径安全性（双重检查）
            if (!XssSanitizer.isPathSafe(filePath, basePath)) {
                logger.warn("文件路径不在允许的目录内: filePath={}, basePath={}", filePath, basePath);
                return ResponseEntity.badRequest().build();
            }
            
            File file = filePath.toFile();
            
            // 检查文件是否存在
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }
            
            // 创建文件系统资源
            FileSystemResource resource = new FileSystemResource(file);
            
            // 根据文件扩展名确定Content-Type
            String contentType = determineContentType(filename);
            MediaType mediaType = MediaType.parseMediaType(contentType != null ? contentType : "application/octet-stream");
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(mediaType);
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"");
            
            // 对于视频文件，支持范围请求（Range requests）以实现视频播放和断点续传
            if (contentType != null && (contentType.startsWith("video/") || contentType.startsWith("audio/"))) {
                headers.add(HttpHeaders.ACCEPT_RANGES, "bytes");
                
                // 处理Range请求
                if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                    return handleRangeRequest(file, rangeHeader, headers, mediaType);
                }
            }
            
            // 返回文件资源
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(file.length())
                    .body(resource);
                    
        } catch (IllegalArgumentException e) {
            logger.warn("文件名参数无效: filename={}, error={}", filename, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("访问文件失败: filename={}", filename, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 处理Range请求，支持视频/音频的断点续传
     */
    private ResponseEntity<Resource> handleRangeRequest(
            File file, String rangeHeader, HttpHeaders headers, MediaType mediaType) throws IOException {
        // 确保mediaType不为null
        if (mediaType == null) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        long fileSize = file.length();
        String range = rangeHeader.substring(6); // 移除 "bytes=" 前缀
        
        long start = 0;
        long end = fileSize - 1;
        
        if (range.contains("-")) {
            String[] ranges = range.split("-");
            if (ranges.length == 2) {
                if (!ranges[0].isEmpty()) {
                    start = Long.parseLong(ranges[0]);
                }
                if (!ranges[1].isEmpty()) {
                    end = Long.parseLong(ranges[1]);
                }
            } else if (ranges.length == 1) {
                if (range.startsWith("-")) {
                    // 格式: -500，表示最后500字节
                    end = fileSize - 1;
                    start = fileSize - Long.parseLong(ranges[0]);
                } else {
                    // 格式: 500-，表示从500字节到文件末尾
                    start = Long.parseLong(ranges[0]);
                    end = fileSize - 1;
                }
            }
        }
        
        // 确保范围有效
        if (start > end || start < 0 || end >= fileSize) {
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE).build();
        }
        
        long contentLength = end - start + 1;
        headers.add(HttpHeaders.CONTENT_RANGE, 
                String.format("bytes %d-%d/%d", start, end, fileSize));
        headers.setContentLength(contentLength);
        
        // 注意：实际的文件读取需要根据范围进行，这里简化处理
        // 在生产环境中，可能需要使用RandomAccessFile来读取指定范围
        FileSystemResource resource = new FileSystemResource(file);
        
        // 确保mediaType不为null
        MediaType finalMediaType;
        if (mediaType != null) {
            finalMediaType = mediaType;
        } else {
            finalMediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        
        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .headers(headers)
                .contentType(finalMediaType)
                .body(resource);
    }

    /**
     * 根据文件扩展名确定Content-Type
     */
    private String determineContentType(String filename) {
        String extension = "";
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            extension = filename.substring(lastDotIndex + 1).toLowerCase();
        }
        
        switch (extension) {
            // 视频格式
            case "mp4": return "video/mp4";
            case "webm": return "video/webm";
            case "avi": return "video/x-msvideo";
            case "mov": return "video/quicktime";
            case "wmv": return "video/x-ms-wmv";
            case "flv": return "video/x-flv";
            case "mkv": return "video/x-matroska";
            
            // 音频格式（ogg通常用于音频，如果需要视频ogg可以添加oggv）
            case "mp3": return "audio/mpeg";
            case "wav": return "audio/wav";
            case "ogg": return "audio/ogg";
            case "aac": return "audio/aac";
            case "m4a": return "audio/mp4";
            
            // 文档格式
            case "pdf": return "application/pdf";
            case "doc": return "application/msword";
            case "docx": return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls": return "application/vnd.ms-excel";
            case "xlsx": return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "ppt": return "application/vnd.ms-powerpoint";
            case "pptx": return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            case "txt": return "text/plain; charset=utf-8";
            case "html": return "text/html; charset=utf-8";
            case "css": return "text/css; charset=utf-8";
            case "js": return "application/javascript";
            case "json": return "application/json";
            
            // 图片格式
            case "jpg":
            case "jpeg": return "image/jpeg";
            case "png": return "image/png";
            case "gif": return "image/gif";
            case "bmp": return "image/bmp";
            case "svg": return "image/svg+xml";
            case "webp": return "image/webp";
            case "ico": return "image/x-icon";
            
            // 压缩文件
            case "zip": return "application/zip";
            case "rar": return "application/x-rar-compressed";
            case "7z": return "application/x-7z-compressed";
            case "tar": return "application/x-tar";
            case "gz": return "application/gzip";
            
            default: return "application/octet-stream";
        }
    }
}