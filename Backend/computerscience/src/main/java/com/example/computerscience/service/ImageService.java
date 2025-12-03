package com.example.computerscience.service;

import com.example.computerscience.entity.Image;
import com.example.computerscience.repository.ImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.Optional;

/**
 * 图片服务类
 * 负责将图片存储到数据库（base64 格式）
 */
@Service
public class ImageService {
    
    @Autowired
    private ImageRepository imageRepository;
    
    /**
     * 保存图片到数据库
     * @param file 图片文件
     * @return 保存后的 Image 实体
     * @throws IOException 文件读取异常
     */
    @Transactional
    public Image saveImage(MultipartFile file) throws IOException {
        // 读取文件内容并转换为 base64
        byte[] fileBytes = file.getBytes();
        String base64Data = Base64.getEncoder().encodeToString(fileBytes);
        
        // 创建 Image 实体
        Image image = new Image();
        image.setFilename(file.getOriginalFilename());
        image.setMimeType(file.getContentType());
        image.setBase64Data(base64Data);
        image.setFileSize(file.getSize());
        
        // 保存到数据库
        return imageRepository.save(image);
    }
    
    /**
     * 根据 ID 获取图片
     * @param id 图片 ID
     * @return Image 实体
     */
    public Optional<Image> getImageById(Long id) {
        return imageRepository.findById(id);
    }
    
    /**
     * 删除图片
     * @param id 图片 ID
     */
    @Transactional
    public void deleteImage(Long id) {
        imageRepository.deleteById(id);
    }
}

