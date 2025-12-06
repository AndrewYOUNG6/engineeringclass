package com.example.computerscience.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 禁用关键词实体类
 * 对应数据库中的forbidden_keywords表
 */
@Entity
@Table(name = "forbidden_keywords")
public class ForbiddenKeyword {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "keyword", nullable = false, unique = true, length = 100)
    private String keyword; // 关键词内容
    
    @Column(name = "description", length = 500)
    private String description; // 关键词描述（为什么被禁用）
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true; // 是否启用（可以临时禁用某个关键词）
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isActive == null) {
            isActive = true;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public ForbiddenKeyword() {}
    
    public ForbiddenKeyword(String keyword) {
        this.keyword = keyword;
        this.isActive = true;
    }
    
    public ForbiddenKeyword(String keyword, String description) {
        this.keyword = keyword;
        this.description = description;
        this.isActive = true;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getKeyword() {
        return keyword;
    }
    
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return "ForbiddenKeyword{" +
                "id=" + id +
                ", keyword='" + keyword + '\'' +
                ", description='" + description + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                '}';
    }
}

