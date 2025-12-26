package com.example.computerscience.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 系统通知发布记录实体类
 * 对应数据库中的system_notifications表
 */
@Entity
@Table(name = "system_notifications")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SystemNotification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", nullable = false)
    @JsonIgnore
    private User admin;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 50)
    private TargetType targetType;
    
    @Column(name = "target_user_ids", columnDefinition = "TEXT")
    private String targetUserIds; // JSON格式的用户ID列表
    
    @Column(name = "sent_count", nullable = false)
    private Integer sentCount = 0;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (sentCount == null) {
            sentCount = 0;
        }
    }
    
    public SystemNotification() {}
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getAdmin() {
        return admin;
    }
    
    public void setAdmin(User admin) {
        this.admin = admin;
    }
    
    public Long getAdminId() {
        return admin != null ? admin.getId() : null;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public TargetType getTargetType() {
        return targetType;
    }
    
    public void setTargetType(TargetType targetType) {
        this.targetType = targetType;
    }
    
    public String getTargetUserIds() {
        return targetUserIds;
    }
    
    public void setTargetUserIds(String targetUserIds) {
        this.targetUserIds = targetUserIds;
    }
    
    public Integer getSentCount() {
        return sentCount;
    }
    
    public void setSentCount(Integer sentCount) {
        this.sentCount = sentCount;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * 目标类型枚举
     */
    public enum TargetType {
        ALL("全体用户"),
        ALL_TEACHERS("全体教师"),
        ALL_STUDENTS("全体学生"),
        SPECIFIC_USER("指定用户");
        
        private final String description;
        
        TargetType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}

