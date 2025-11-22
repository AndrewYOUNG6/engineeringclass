package com.example.computerscience.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Q&A问答实体类
 * 对应数据库中的qa_questions表
 */
@Entity
@Table(name = "qa_questions")
public class QaQuestion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "title", nullable = false, length = 200)
    private String title; // 问题标题
    
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content; // 问题详细内容
    
    @ElementCollection
    @CollectionTable(name = "qa_question_tags", joinColumns = @JoinColumn(name = "question_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>(); // 标签列表
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // 提问用户
    
    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0; // 浏览次数
    
    @Column(name = "answer_count", nullable = false)
    private Integer answerCount = 0; // 回答数量
    
    @Column(name = "is_solved", nullable = false)
    private Boolean isSolved = false; // 是否已解决
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (viewCount == null) {
            viewCount = 0;
        }
        if (answerCount == null) {
            answerCount = 0;
        }
        if (isSolved == null) {
            isSolved = false;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public QaQuestion() {}
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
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
    
    public List<String> getTags() {
        return tags;
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Integer getViewCount() {
        return viewCount;
    }
    
    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }
    
    public Integer getAnswerCount() {
        return answerCount;
    }
    
    public void setAnswerCount(Integer answerCount) {
        this.answerCount = answerCount;
    }
    
    public Boolean getIsSolved() {
        return isSolved;
    }
    
    public void setIsSolved(Boolean isSolved) {
        this.isSolved = isSolved;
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
        return "QaQuestion{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", content='" + (content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content) + '\'' +
                ", tags=" + tags +
                ", userId=" + (user != null ? user.getId() : null) +
                ", viewCount=" + viewCount +
                ", answerCount=" + answerCount +
                ", isSolved=" + isSolved +
                ", createdAt=" + createdAt +
                '}';
    }
}

