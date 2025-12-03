package com.example.computerscience.controller;

import com.example.computerscience.entity.Image;
import com.example.computerscience.service.ImageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 简单图片上传控制器（不依赖 Redis、分片进度）
 * 将图片以 base64 格式存储到 TiDB 数据库，而不是文件系统
 */
@RestController
@RequestMapping("/api/simple-upload")
public class SimpleImageUploadController {

    private static final Logger logger = LoggerFactory.getLogger(SimpleImageUploadController.class);

    @Autowired
    private ImageService imageService;

    /**
     * 简单图片上传接口（存储到数据库）
     * @param file 图片文件
     * @return { success, message, url, imageId }
     */
    @PostMapping("/image")
    public Map<String, Object> uploadImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();

        if (file == null || file.isEmpty()) {
            result.put("success", false);
            result.put("message", "文件为空");
            return result;
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            result.put("success", false);
            result.put("message", "只能上传图片文件");
            return result;
        }

        // 验证文件大小（限制为 5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            result.put("success", false);
            result.put("message", "图片大小不能超过 5MB");
            return result;
        }

        try {
            // 保存图片到数据库
            Image image = imageService.saveImage(file);

            // 生成前端可直接访问的 URL（由 ImageController 提供）
            String url = "/api/images/" + image.getId();

            result.put("success", true);
            result.put("message", "图片上传成功");
            result.put("url", url);
            result.put("imageId", image.getId());
            result.put("filename", image.getFilename());

            logger.info("Image uploaded to database, ID: {}, filename: {}", image.getId(), image.getFilename());
        } catch (IOException e) {
            logger.error("Image upload failed: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "图片上传失败: " + e.getMessage());
        }

        return result;
    }
}

