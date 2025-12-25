package com.example.computerscience.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 资源评论回复实体类
 * 对应数据库中的resource_comment_replies表
 */
@Entity
@Table(name = "resource_comment_replies")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ResourceCommentReply {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id", nullable = false)
    @JsonIgnore
    private ResourceComment comment; // 关联的评论
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // 回复用户
    
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content; // 回复内容
    
    @Column(name = "like_count", nullable = false)
    private Integer likeCount = 0; // 点赞数
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (likeCount == null) {
            likeCount = 0;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public ResourceCommentReply() {}
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public ResourceComment getComment() {
        return comment;
    }
    
    public void setComment(ResourceComment comment) {
        this.comment = comment;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public Integer getLikeCount() {
        return likeCount;
    }
    
    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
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
    
    // 业务方法：增加点赞数
    public void incrementLikeCount() {
        if (likeCount == null) {
            likeCount = 0;
        }
        likeCount++;
    }
    
    // 业务方法：减少点赞数
    public void decrementLikeCount() {
        if (likeCount == null) {
            likeCount = 0;
        }
        if (likeCount > 0) {
            likeCount--;
        }
    }
    
    @Override
    public String toString() {
        return "ResourceCommentReply{" +
                "id=" + id +
                ", commentId=" + (comment != null ? comment.getId() : null) +
                ", userId=" + (user != null ? user.getId() : null) +
                ", content='" + (content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content) + '\'' +
                ", likeCount=" + likeCount +
                ", createdAt=" + createdAt +
                '}';
    }
}

