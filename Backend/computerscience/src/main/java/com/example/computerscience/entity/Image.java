package com.example.computerscience.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 图片实体类
 * 将图片以 base64 格式存储到数据库
 */
@Entity
@Table(name = "images")
public class Image {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "filename", nullable = false, length = 255)
    private String filename; // 原始文件名
    
    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType; // 图片 MIME 类型，如 image/png, image/jpeg
    
    @Column(name = "base64_data", nullable = false, columnDefinition = "LONGTEXT")
    private String base64Data; // base64 编码的图片数据
    
    @Column(name = "file_size", nullable = false)
    private Long fileSize; // 文件大小（字节）
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    public Image() {}
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFilename() {
        return filename;
    }
    
    public void setFilename(String filename) {
        this.filename = filename;
    }
    
    public String getMimeType() {
        return mimeType;
    }
    
    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
    
    public String getBase64Data() {
        return base64Data;
    }
    
    public void setBase64Data(String base64Data) {
        this.base64Data = base64Data;
    }
    
    public Long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

