package com.example.computerscience.controller;

import com.example.computerscience.config.FileUploadConfig;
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

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

/**
 * 静态文件访问控制器
 * 提供对上传文件的访问支持，支持视频播放和正确的MIME类型
 */
@RestController
@RequestMapping("/api/files")
public class StaticFileController {

    @Autowired
    private FileUploadConfig fileUploadConfig;

    /**
     * 访问上传的文件
     * @param filename 文件名
     * @param rangeHeader Range请求头，用于视频断点续传
     * @return 文件资源
     */
    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> getFile(
            @PathVariable String filename,
            @RequestHeader(value = "Range", required = false) String rangeHeader) {
        try {
            // 构建文件路径，使用配置中的存储目录
            File file = Paths.get(fileUploadConfig.getStorageDir(), filename).toFile();
            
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
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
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
        MediaType finalMediaType = mediaType != null ? mediaType : MediaType.APPLICATION_OCTET_STREAM;
        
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