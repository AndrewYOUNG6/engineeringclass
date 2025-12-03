package com.example.computerscience.controller;

import com.example.computerscience.entity.Image;
import com.example.computerscience.service.ImageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;
import java.util.Optional;

/**
 * 图片访问控制器
 * 从数据库读取图片并返回给前端
 */
@RestController
@RequestMapping("/api/images")
public class ImageController {

    private static final Logger logger = LoggerFactory.getLogger(ImageController.class);

    @Autowired
    private ImageService imageService;

    /**
     * 根据图片 ID 获取图片
     * @param id 图片 ID
     * @return 图片数据（base64 解码后的二进制数据）
     */
    @GetMapping("/{id}")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {
        try {
            Optional<Image> imageOpt = imageService.getImageById(id);
            
            if (!imageOpt.isPresent()) {
                logger.warn("Image not found: {}", id);
                return ResponseEntity.notFound().build();
            }
            
            Image image = imageOpt.get();
            
            // 将 base64 数据解码为二进制
            byte[] imageBytes = Base64.getDecoder().decode(image.getBase64Data());
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(image.getMimeType()));
            headers.setContentLength(imageBytes.length);
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + image.getFilename() + "\"");
            
            return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
            
        } catch (Exception e) {
            logger.error("Error retrieving image {}: {}", id, e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
}

