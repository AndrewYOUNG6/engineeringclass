package com.example.computerscience.entity;

import javax.persistence.*;
import java.util.Date;

/**
 * 反馈实体类
 */
@Entity
@Table(name = "feedback")
public class Feedback {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 反馈类型
     */
    @Column(name = "feedback_type")
    private String type;

    /**
     * 反馈标题
     */
    @Column(name = "feedback_title")
    private String title;

    /**
     * 反馈内容
     */
    @Column(name = "feedback_content", columnDefinition = "TEXT")
    private String content;

    /**
     * 联系方式
     */
    @Column(name = "contact_info")
    private String contact;

    /**
     * 提交时间
     */
    @Column(name = "created_at", updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    /**
     * 处理状态
     */
    @Column(name = "status")
    private String status;

    /**
     * 处理人
     */
    @Column(name = "processed_by")
    private String processedBy;

    /**
     * 处理时间
     */
    @Column(name = "processed_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date processedAt;

    /**
     * 处理结果
     */
    @Column(name = "processing_result", columnDefinition = "TEXT")
    private String processingResult;

    /**
     * 用户ID
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 用户姓名
     */
    @Column(name = "user_name")
    private String userName;

    // 构造函数
    public Feedback() {
    }

    public Feedback(String type, String title, String content, String contact) {
        this.type = type;
        this.title = title;
        this.content = content;
        this.contact = contact;
        this.status = "pending";
        this.createdAt = new Date();
    }

    // getter和setter方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getProcessedBy() {
        return processedBy;
    }

    public void setProcessedBy(String processedBy) {
        this.processedBy = processedBy;
    }

    public Date getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(Date processedAt) {
        this.processedAt = processedAt;
    }

    public String getProcessingResult() {
        return processingResult;
    }

    public void setProcessingResult(String processingResult) {
        this.processingResult = processingResult;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = new Date();
        if (status == null) {
            status = "pending";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if ("resolved".equals(status) && processedAt == null) {
            processedAt = new Date();
        }
    }

    @Override
    public String toString() {
        return "Feedback{" +
                "id=" + id +
                ", type='" + type + '\'' +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", contact='" + contact + '\'' +
                ", createdAt=" + createdAt +
                ", status='" + status + '\'' +
                '}';
    }
}