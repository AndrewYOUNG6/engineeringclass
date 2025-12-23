package com.example.computerscience.dto;

import com.example.computerscience.entity.ExamPaper;
import com.example.computerscience.entity.ExamPaperQuestion;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 试卷精简数据传输对象
 */
public class ExamPaperDTO {
    private Long id;
    private String title;
    private String subject;
    private String description;
    private Integer totalScore;
    private Integer duration;
    private ExamPaper.PaperStatus status;
    private String creatorName;
    private LocalDateTime createdAt;
    private Boolean isPublic;

    // Statistics fields
    private Integer difficulty;
    private Integer questionCount;
    private Integer participants;
    private Double averageScore;

    private Map<String, String> createdBy;

    public ExamPaperDTO() {
    }

    public ExamPaperDTO(ExamPaper paper) {
        this.id = paper.getId();
        this.title = paper.getTitle();
        this.subject = paper.getSubject();
        this.description = paper.getDescription();
        this.totalScore = paper.getTotalScore();
        this.duration = paper.getDuration();
        this.status = paper.getStatus();
        this.createdAt = paper.getCreatedAt();
        this.isPublic = paper.getIsPublic();
        if (paper.getCreatedBy() != null) {
            this.creatorName = paper.getCreatedBy().getName();
            if (this.creatorName == null || this.creatorName.isEmpty()) {
                this.creatorName = paper.getCreatedBy().getUsername();
            }
            this.createdBy = new HashMap<>();
            this.createdBy.put("name", this.creatorName);
            this.createdBy.put("username", paper.getCreatedBy().getUsername());
        }

        this.difficulty = paper.getDifficulty();
        // Null check for paperQuestions to avoid LazyInitializationException if not
        // loaded
        if (paper.getPaperQuestions() != null) {
            try {
                this.questionCount = paper.getPaperQuestions().size();
            } catch (Exception e) {
                this.questionCount = 0; // Fallback if lazy loading fails
            }
        } else {
            this.questionCount = 0;
        }

        // Mock data for expensive stats (to be replaced by real aggregation later if
        // needed)
        this.participants = 0;
        this.averageScore = 0.0;
    }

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

    public ExamPaper.PaperStatus getStatus() {
        return status;
    }

    public void setStatus(ExamPaper.PaperStatus status) {
        this.status = status;
    }

    public String getCreatorName() {
        return creatorName;
    }

    public void setCreatorName(String creatorName) {
        this.creatorName = creatorName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Integer getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Integer difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(Integer questionCount) {
        this.questionCount = questionCount;
    }

    public Integer getParticipants() {
        return participants;
    }

    public void setParticipants(Integer participants) {
        this.participants = participants;
    }

    public Double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(Double averageScore) {
        this.averageScore = averageScore;
    }

    public Map<String, String> getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Map<String, String> createdBy) {
        this.createdBy = createdBy;
    }
}
