package com.example.computerscience.entity;

import javax.persistence.*;
import javax.persistence.Index;
import java.time.LocalDateTime;

/**
 * 学习记录实体类
 * 对应数据库中的study_records表
 */
@Entity
@Table(name = "study_records", indexes = {
        @Index(name = "idx_study_records_user", columnList = "user_id"),
        @Index(name = "idx_study_records_session", columnList = "exam_session_id"),
        @Index(name = "idx_study_records_question", columnList = "question_id")
})
public class StudyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(name = "exam_session_id")
    private Long examSessionId; // 关联到某次考试，为空则表示日常练习

    @Column(name = "user_answer", length = 1000)
    private String userAnswer;

    @Column(name = "is_correct")
    private Boolean isCorrect;

    @Column(name = "score")
    private Integer score;

    @Column(name = "answered_at")
    private LocalDateTime answeredAt;

    @Column(name = "time_spent")
    private Integer timeSpent; // 答题用时（秒）

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes; // 学习笔记

    // 关键词标注相关字段
    @Column(name = "keywords_hit", columnDefinition = "TEXT")
    private String keywordsHit; // 命中关键词JSON格式

    @Column(name = "self_score")
    private Integer selfScore; // 学生自评分数

    @Column(name = "self_check_completed")
    private Boolean selfCheckCompleted = false; // 是否完成自主核对

    @Column(name = "instructor_suggested_score")
    private Integer instructorSuggestedScore; // 指导者建议分数

    @Column(name = "instructor_comment", columnDefinition = "TEXT")
    private String instructorComment; // 指导者评语

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        // Don't auto-set answeredAt - let it be null until student answers
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // 构造函数
    public StudyRecord() {
    }

    public StudyRecord(User user, Question question, String userAnswer, Boolean isCorrect, Integer score) {
        this.user = user;
        this.question = question;
        this.userAnswer = userAnswer;
        this.isCorrect = isCorrect;
        this.score = score;
    }

    // Getter和Setter方法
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

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public String getUserAnswer() {
        return userAnswer;
    }

    public void setUserAnswer(String userAnswer) {
        this.userAnswer = userAnswer;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public LocalDateTime getAnsweredAt() {
        return answeredAt;
    }

    public void setAnsweredAt(LocalDateTime answeredAt) {
        this.answeredAt = answeredAt;
    }

    public Integer getTimeSpent() {
        return timeSpent;
    }

    public void setTimeSpent(Integer timeSpent) {
        this.timeSpent = timeSpent;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // 关键词标注相关Getter和Setter
    public String getKeywordsHit() {
        return keywordsHit;
    }

    public void setKeywordsHit(String keywordsHit) {
        this.keywordsHit = keywordsHit;
    }

    public Integer getSelfScore() {
        return selfScore;
    }

    public void setSelfScore(Integer selfScore) {
        this.selfScore = selfScore;
    }

    public Boolean getSelfCheckCompleted() {
        return selfCheckCompleted;
    }

    public void setSelfCheckCompleted(Boolean selfCheckCompleted) {
        this.selfCheckCompleted = selfCheckCompleted;
    }

    public Integer getInstructorSuggestedScore() {
        return instructorSuggestedScore;
    }

    public void setInstructorSuggestedScore(Integer instructorSuggestedScore) {
        this.instructorSuggestedScore = instructorSuggestedScore;
    }

    public String getInstructorComment() {
        return instructorComment;
    }

    public void setInstructorComment(String instructorComment) {
        this.instructorComment = instructorComment;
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

    public Long getExamSessionId() {
        return examSessionId;
    }

    public void setExamSessionId(Long examSessionId) {
        this.examSessionId = examSessionId;
    }

    @Override
    public String toString() {
        return "StudyRecord{" +
                "id=" + id +
                ", userId=" + (user != null ? user.getId() : null) +
                ", questionId=" + (question != null ? question.getId() : null) +
                ", isCorrect=" + isCorrect +
                ", score=" + score +
                ", answeredAt=" + answeredAt +
                ", timeSpent=" + timeSpent +
                '}';
    }
}