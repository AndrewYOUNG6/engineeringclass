package com.example.computerscience.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 资源评论实体类
 * 对应数据库中的resource_comments表
 */
@Entity
@Table(name = "resource_comments")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ResourceComment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resource_id", nullable = false)
    @JsonIgnore
    private Resource resource; // 关联的资源
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // 评论用户
    
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content; // 评论内容
    
    @Column(name = "like_count", nullable = false)
    private Integer likeCount = 0; // 点赞数
    
    @Column(name = "is_pinned", nullable = false)
    private Boolean isPinned = false; // 是否置顶
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "comment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("createdAt ASC")
    private List<ResourceCommentReply> replies = new ArrayList<>(); // 回复列表
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (likeCount == null) {
            likeCount = 0;
        }
        if (isPinned == null) {
            isPinned = false;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public ResourceComment() {}
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Resource getResource() {
        return resource;
    }
    
    public void setResource(Resource resource) {
        this.resource = resource;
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
    
    public Boolean getIsPinned() {
        return isPinned;
    }
    
    public void setIsPinned(Boolean isPinned) {
        this.isPinned = isPinned;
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
    
    public List<ResourceCommentReply> getReplies() {
        return replies;
    }
    
    public void setReplies(List<ResourceCommentReply> replies) {
        this.replies = replies;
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
        return "ResourceComment{" +
                "id=" + id +
                ", resourceId=" + (resource != null ? resource.getId() : null) +
                ", userId=" + (user != null ? user.getId() : null) +
                ", content='" + (content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content) + '\'' +
                ", likeCount=" + likeCount +
                ", isPinned=" + isPinned +
                ", createdAt=" + createdAt +
                '}';
    }
}

