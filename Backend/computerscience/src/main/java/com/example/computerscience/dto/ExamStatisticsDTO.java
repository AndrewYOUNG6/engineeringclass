package com.example.computerscience.dto;

import java.util.List;

/**
 * 模拟考试统计数据传输对象
 */
public class ExamStatisticsDTO {

    // 基础统计
    private Long totalExamCount; // 总考试次数
    private Long completedExamCount; // 已完成考试次数
    private Long ongoingExamCount; // 进行中考试次数

    // 正确率统计
    private Long totalQuestions; // 总题数
    private Long correctQuestions; // 正确题数
    private Double accuracyRate; // 正确率（百分比）

    // 分数统计
    private Double averageScore; // 平均分
    private Integer highestScore; // 最高分
    private Integer lowestScore; // 最低分

    // 科目统计
    private List<SubjectStatistics> subjectStatistics;

    public ExamStatisticsDTO() {
    }

    // Getters and Setters
    public Long getTotalExamCount() {
        return totalExamCount;
    }

    public void setTotalExamCount(Long totalExamCount) {
        this.totalExamCount = totalExamCount;
    }

    public Long getCompletedExamCount() {
        return completedExamCount;
    }

    public void setCompletedExamCount(Long completedExamCount) {
        this.completedExamCount = completedExamCount;
    }

    public Long getOngoingExamCount() {
        return ongoingExamCount;
    }

    public void setOngoingExamCount(Long ongoingExamCount) {
        this.ongoingExamCount = ongoingExamCount;
    }

    public Long getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Long totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public Long getCorrectQuestions() {
        return correctQuestions;
    }

    public void setCorrectQuestions(Long correctQuestions) {
        this.correctQuestions = correctQuestions;
    }

    public Double getAccuracyRate() {
        return accuracyRate;
    }

    public void setAccuracyRate(Double accuracyRate) {
        this.accuracyRate = accuracyRate;
    }

    public Double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(Double averageScore) {
        this.averageScore = averageScore;
    }

    public Integer getHighestScore() {
        return highestScore;
    }

    public void setHighestScore(Integer highestScore) {
        this.highestScore = highestScore;
    }

    public Integer getLowestScore() {
        return lowestScore;
    }

    public void setLowestScore(Integer lowestScore) {
        this.lowestScore = lowestScore;
    }

    public List<SubjectStatistics> getSubjectStatistics() {
        return subjectStatistics;
    }

    public void setSubjectStatistics(List<SubjectStatistics> subjectStatistics) {
        this.subjectStatistics = subjectStatistics;
    }

    /**
     * 科目统计内部类
     */
    public static class SubjectStatistics {
        private String subject; // 科目名称
        private Long examCount; // 考试次数
        private Double averageScore; // 平均分

        public SubjectStatistics() {
        }

        public SubjectStatistics(String subject, Long examCount, Double averageScore) {
            this.subject = subject;
            this.examCount = examCount;
            this.averageScore = averageScore;
        }

        public String getSubject() {
            return subject;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }

        public Long getExamCount() {
            return examCount;
        }

        public void setExamCount(Long examCount) {
            this.examCount = examCount;
        }

        public Double getAverageScore() {
            return averageScore;
        }

        public void setAverageScore(Double averageScore) {
            this.averageScore = averageScore;
        }
    }
}
