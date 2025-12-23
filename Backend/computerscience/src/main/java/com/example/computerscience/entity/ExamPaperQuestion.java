package com.example.computerscience.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 试卷题目关联实体类
 * 对应数据库中的exam_paper_questions表
 */
@Entity
@Table(name = "exam_paper_questions")
@com.fasterxml.jackson.annotation.JsonIgnoreProperties({ "hibernateLazyInitializer", "handler",
        "$$_hibernate_interceptor" })
public class ExamPaperQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paper_id", nullable = false)
    private ExamPaper examPaper;

    @Column(name = "exam_paper_id")
    private Long legacyExamPaperId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(name = "question_order")
    private Integer questionOrder; // 题目在试卷中的顺序

    @Column(name = "score")
    private Integer score; // 题目在试卷中的分值

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 构造函数
    public ExamPaperQuestion() {
    }

    public ExamPaperQuestion(ExamPaper examPaper, Question question, Integer questionOrder, Integer score) {
        this.examPaper = examPaper;
        if (examPaper != null) {
            this.legacyExamPaperId = examPaper.getId();
        }
        this.question = question;
        this.questionOrder = questionOrder;
        this.score = score;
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

    public ExamPaper getExamPaper() {
        return examPaper;
    }

    public void setExamPaper(ExamPaper examPaper) {
        this.examPaper = examPaper;
        if (examPaper != null) {
            this.legacyExamPaperId = examPaper.getId();
        }
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public Integer getQuestionOrder() {
        return questionOrder;
    }

    public void setQuestionOrder(Integer questionOrder) {
        this.questionOrder = questionOrder;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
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
}