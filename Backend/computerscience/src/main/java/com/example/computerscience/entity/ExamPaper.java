package com.example.computerscience.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 试卷实体类
 * 对应数据库中的exam_papers表
 */
@Entity
@Table(name = "exam_papers")
@com.fasterxml.jackson.annotation.JsonIgnoreProperties({ "hibernateLazyInitializer", "handler",
        "$$_hibernate_interceptor" })
public class ExamPaper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 100)
    private String subject; // 科目

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "total_score")
    private Integer totalScore;

    @Column(name = "duration")
    private Integer duration; // 考试时长（分钟）

    @Column(name = "difficulty")
    private Integer difficulty; // 难度等级(1-5)

    @Column(name = "pass_score")
    private Integer passScore; // 及格分数

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PaperStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "published_by")
    private User publishedBy;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "is_public")
    private Boolean isPublic = true;

    @Column(name = "scheduled_publish_time")
    private LocalDateTime scheduledPublishTime;

    @OneToMany(mappedBy = "examPaper", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private List<ExamPaperQuestion> paperQuestions = new ArrayList<>();

    /**
     * 试卷状态枚举
     */
    public enum PaperStatus {
        DRAFT("草稿"),
        PUBLISHED("已发布"),
        ARCHIVED("已归档"),
        DISABLED("已禁用");

        private final String description;

        PaperStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // 构造函数
    public ExamPaper() {
    }

    public ExamPaper(String title, String description, Integer totalScore, Integer duration) {
        this.title = title;
        this.description = description;
        this.totalScore = totalScore;
        this.duration = duration;
        this.status = PaperStatus.DRAFT;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public ExamPaper(String title, String subject, String description, Integer totalScore, Integer duration) {
        this.title = title;
        this.subject = subject;
        this.description = description;
        this.totalScore = totalScore;
        this.duration = duration;
        this.status = PaperStatus.DRAFT;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getter和Setter方法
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

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Integer totalScore) {
        this.totalScore = totalScore;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Integer difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getPassScore() {
        return passScore;
    }

    public void setPassScore(Integer passScore) {
        this.passScore = passScore;
    }

    public PaperStatus getStatus() {
        return status;
    }

    public void setStatus(PaperStatus status) {
        this.status = status;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public User getPublishedBy() {
        return publishedBy;
    }

    public void setPublishedBy(User publishedBy) {
        this.publishedBy = publishedBy;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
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

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean publicStatus) {
        isPublic = publicStatus;
    }

    public LocalDateTime getScheduledPublishTime() {
        return scheduledPublishTime;
    }

    public void setScheduledPublishTime(LocalDateTime scheduledPublishTime) {
        this.scheduledPublishTime = scheduledPublishTime;
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public List<ExamPaperQuestion> getPaperQuestions() {
        return paperQuestions;
    }

    public void setPaperQuestions(List<ExamPaperQuestion> paperQuestions) {
        this.paperQuestions = paperQuestions;
    }

    /**
     * 添加题目到试卷
     */
    public void addQuestion(ExamPaperQuestion paperQuestion) {
        paperQuestions.add(paperQuestion);
        paperQuestion.setExamPaper(this);
    }

    /**
     * 从试卷中移除题目
     */
    public void removeQuestion(ExamPaperQuestion paperQuestion) {
        paperQuestions.remove(paperQuestion);
        paperQuestion.setExamPaper(null);
    }
}