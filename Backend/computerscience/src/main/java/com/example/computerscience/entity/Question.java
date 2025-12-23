package com.example.computerscience.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 题目实体类
 * 对应数据库中的questions表
 */
@Entity
@Table(name = "questions")
@com.fasterxml.jackson.annotation.JsonIgnoreProperties({ "hibernateLazyInitializer", "handler",
        "$$_hibernate_interceptor" })
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content; // 题目内容

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false, length = 20)
    private QuestionType questionType; // 题目类型

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_options", joinColumns = @JoinColumn(name = "question_id"))
    @MapKeyColumn(name = "option_key", length = 10)
    @Column(name = "option_value", columnDefinition = "TEXT")
    private Map<String, String> options = new HashMap<>(); // 选项（JSON格式存储）

    @Column(name = "correct_answer", length = 1000)
    private String correctAnswer; // 正确答案

    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation; // 答案解析

    @Column(name = "difficulty_level", length = 50)
    private String difficultyLevel; // 难度等级（1-5 或 "EASY", "MEDIUM", "HARD"）

    @Column(name = "knowledge_point", length = 200)
    private String knowledgePoint; // 知识点

    @Column(name = "score")
    private Integer score; // 题目分值

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy; // 创建人

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true; // 是否启用

    @Column(name = "usage_count")
    private Integer usageCount = 0; // 使用次数

    @Column(name = "correct_count")
    private Integer correctCount = 0; // 正确次数

    // 关键词标注相关字段
    @Column(name = "keywords", columnDefinition = "TEXT")
    private String keywords; // 标准答案关键词，逗号分隔

    @Column(name = "keyword_explanation", columnDefinition = "TEXT")
    private String keywordExplanation; // 关键词解释说明

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isActive == null) {
            isActive = true;
        }
        if (usageCount == null) {
            usageCount = 0;
        }
        if (correctCount == null) {
            correctCount = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // 构造函数
    public Question() {
    }

    public Question(String content, QuestionType questionType, String correctAnswer, String explanation) {
        this.content = content;
        this.questionType = questionType;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
    }

    // 业务方法
    public Double getCorrectRate() {
        if (usageCount == null || usageCount == 0) {
            return 0.0;
        }
        return (double) correctCount / usageCount;
    }

    public void incrementUsage() {
        if (usageCount == null) {
            usageCount = 0;
        }
        usageCount++;
    }

    public void incrementCorrect() {
        if (correctCount == null) {
            correctCount = 0;
        }
        correctCount++;
    }

    // Getter和Setter方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public void setQuestionType(QuestionType questionType) {
        this.questionType = questionType;
    }

    public Map<String, String> getOptions() {
        return options;
    }

    public void setOptions(Map<String, String> options) {
        this.options = options;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(String difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public String getKnowledgePoint() {
        return knowledgePoint;
    }

    public void setKnowledgePoint(String knowledgePoint) {
        this.knowledgePoint = knowledgePoint;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }

    public Integer getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(Integer correctCount) {
        this.correctCount = correctCount;
    }

    // 关键词标注相关Getter和Setter
    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public String getKeywordExplanation() {
        return keywordExplanation;
    }

    public void setKeywordExplanation(String keywordExplanation) {
        this.keywordExplanation = keywordExplanation;
    }

    @Override
    public String toString() {
        return "Question{" +
                "id=" + id +
                ", questionType=" + questionType +
                ", difficultyLevel=" + difficultyLevel +
                ", score=" + score +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                '}';
    }
}