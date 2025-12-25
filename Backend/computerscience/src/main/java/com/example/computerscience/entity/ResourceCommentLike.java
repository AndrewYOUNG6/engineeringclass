package com.example.computerscience.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 资源评论点赞记录实体类
 * 对应数据库中的resource_comment_likes表
 */
@Entity
@Table(name = "resource_comment_likes", 
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_comment_user", columnNames = {"comment_id", "user_id"}),
           @UniqueConstraint(name = "uk_reply_user", columnNames = {"reply_id", "user_id"})
       })
public class ResourceCommentLike {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id", nullable = true)
    @JsonIgnore
    private ResourceComment comment; // 关联的评论（可为空）
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reply_id", nullable = true)
    @JsonIgnore
    private ResourceCommentReply reply; // 关联的回复（可为空）
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user; // 点赞用户
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        // 验证：comment和reply必须有一个不为空，且不能同时不为空
        if ((comment == null && reply == null) || (comment != null && reply != null)) {
            throw new IllegalStateException("ResourceCommentLike must have exactly one of comment or reply");
        }
    }
    
    public ResourceCommentLike() {}
    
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
        // 如果设置了comment，确保reply为null
        if (comment != null) {
            this.reply = null;
        }
    }
    
    public ResourceCommentReply getReply() {
        return reply;
    }
    
    public void setReply(ResourceCommentReply reply) {
        this.reply = reply;
        // 如果设置了reply，确保comment为null
        if (reply != null) {
            this.comment = null;
        }
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return "ResourceCommentLike{" +
                "id=" + id +
                ", commentId=" + (comment != null ? comment.getId() : null) +
                ", replyId=" + (reply != null ? reply.getId() : null) +
                ", userId=" + (user != null ? user.getId() : null) +
                ", createdAt=" + createdAt +
                '}';
    }
}

