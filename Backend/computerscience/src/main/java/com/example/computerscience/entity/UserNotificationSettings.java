package com.example.computerscience.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 用户通知设置实体类
 * 对应数据库中的user_notification_settings表
 */
@Entity
@Table(name = "user_notification_settings")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class UserNotificationSettings {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @JsonIgnore
    private User user;
    
    @Column(name = "system_notification_enabled", nullable = false)
    private Boolean systemNotificationEnabled = true;
    
    @Column(name = "learning_reminder_enabled", nullable = false)
    private Boolean learningReminderEnabled = true;
    
    @Column(name = "qa_reply_enabled", nullable = false)
    private Boolean qaReplyEnabled = true;
    
    @Column(name = "comment_reply_enabled", nullable = false)
    private Boolean commentReplyEnabled = true;
    
    @Column(name = "comment_like_enabled", nullable = false)
    private Boolean commentLikeEnabled = true;
    
    @Column(name = "comment_delete_enabled", nullable = false)
    private Boolean commentDeleteEnabled = true;
    
    @Column(name = "resource_comment_enabled", nullable = false)
    private Boolean resourceCommentEnabled = true;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (systemNotificationEnabled == null) {
            systemNotificationEnabled = true;
        }
        if (learningReminderEnabled == null) {
            learningReminderEnabled = true;
        }
        if (qaReplyEnabled == null) {
            qaReplyEnabled = true;
        }
        if (commentReplyEnabled == null) {
            commentReplyEnabled = true;
        }
        if (commentLikeEnabled == null) {
            commentLikeEnabled = true;
        }
        if (commentDeleteEnabled == null) {
            commentDeleteEnabled = true;
        }
        if (resourceCommentEnabled == null) {
            resourceCommentEnabled = true;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public UserNotificationSettings() {}
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Long getUserId() {
        return user != null ? user.getId() : null;
    }
    
    public Boolean getSystemNotificationEnabled() {
        return systemNotificationEnabled;
    }
    
    public void setSystemNotificationEnabled(Boolean systemNotificationEnabled) {
        this.systemNotificationEnabled = systemNotificationEnabled;
    }
    
    public Boolean getLearningReminderEnabled() {
        return learningReminderEnabled;
    }
    
    public void setLearningReminderEnabled(Boolean learningReminderEnabled) {
        this.learningReminderEnabled = learningReminderEnabled;
    }
    
    public Boolean getQaReplyEnabled() {
        return qaReplyEnabled;
    }
    
    public void setQaReplyEnabled(Boolean qaReplyEnabled) {
        this.qaReplyEnabled = qaReplyEnabled;
    }
    
    public Boolean getCommentReplyEnabled() {
        return commentReplyEnabled;
    }
    
    public void setCommentReplyEnabled(Boolean commentReplyEnabled) {
        this.commentReplyEnabled = commentReplyEnabled;
    }
    
    public Boolean getCommentLikeEnabled() {
        return commentLikeEnabled;
    }
    
    public void setCommentLikeEnabled(Boolean commentLikeEnabled) {
        this.commentLikeEnabled = commentLikeEnabled;
    }
    
    public Boolean getCommentDeleteEnabled() {
        return commentDeleteEnabled;
    }
    
    public void setCommentDeleteEnabled(Boolean commentDeleteEnabled) {
        this.commentDeleteEnabled = commentDeleteEnabled;
    }
    
    public Boolean getResourceCommentEnabled() {
        return resourceCommentEnabled;
    }
    
    public void setResourceCommentEnabled(Boolean resourceCommentEnabled) {
        this.resourceCommentEnabled = resourceCommentEnabled;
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
    
    /**
     * 检查指定类型的通知是否启用
     */
    public boolean isNotificationEnabled(NotificationType type) {
        switch (type) {
            case SYSTEM:
                return systemNotificationEnabled != null && systemNotificationEnabled;
            case LEARNING_REMINDER:
                return learningReminderEnabled != null && learningReminderEnabled;
            case QA_REPLY:
                return qaReplyEnabled != null && qaReplyEnabled;
            case COMMENT_REPLY:
                return commentReplyEnabled != null && commentReplyEnabled;
            case COMMENT_LIKE:
                return commentLikeEnabled != null && commentLikeEnabled;
            case COMMENT_DELETE:
                return commentDeleteEnabled != null && commentDeleteEnabled;
            case RESOURCE_COMMENT:
                return resourceCommentEnabled != null && resourceCommentEnabled;
            default:
                return true;
        }
    }
}

