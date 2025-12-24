package com.example.computerscience.service;

import com.example.computerscience.dto.ExamStatisticsDTO;
import com.example.computerscience.entity.User;
import com.example.computerscience.entity.ExamSession;
import com.example.computerscience.repository.ExamSessionRepository;
import com.example.computerscience.repository.StudyRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 模拟考试统计服务
 */
@Service
public class ExamStatisticsService {

    @Autowired
    private ExamSessionRepository examSessionRepository;

    @Autowired
    private StudyRecordRepository studyRecordRepository;

    /**
     * 获取用户的模拟考试统计数据
     */
    public ExamStatisticsDTO getUserExamStatistics(User user) {
        ExamStatisticsDTO statistics = new ExamStatisticsDTO();

        // 1. 获取所有考试记录
        List<ExamSession> allExams = examSessionRepository.findAllByUser(user);
        statistics.setTotalExamCount((long) allExams.size());

        // 2. 统计完成和进行中的考试
        long completedCount = allExams.stream()
                .filter(exam -> exam.getStatus() == ExamSession.ExamStatus.FINISHED)
                .count();
        long ongoingCount = allExams.stream()
                .filter(exam -> exam.getStatus() == ExamSession.ExamStatus.DOING)
                .count();

        statistics.setCompletedExamCount(completedCount);
        statistics.setOngoingExamCount(ongoingCount);

        // 3. 统计分数相关数据
        Double averageScore = examSessionRepository.getUserAverageScore(user);
        Integer highestScore = examSessionRepository.getUserHighestScore(user);
        Integer lowestScore = examSessionRepository.getUserLowestScore(user);

        System.out.println("=== 考试统计数据调试 ===");
        System.out.println("用户ID: " + user.getId());
        System.out.println("平均分(原始): " + averageScore);
        System.out.println("最高分(原始): " + highestScore);
        System.out.println("最低分(原始): " + lowestScore);

        statistics.setAverageScore(averageScore != null ? averageScore : 0.0);
        statistics.setHighestScore(highestScore != null ? highestScore : 0);
        statistics.setLowestScore(lowestScore != null ? lowestScore : 0);

        System.out.println("平均分(设置后): " + statistics.getAverageScore());
        System.out.println("最高分(设置后): " + statistics.getHighestScore());
        System.out.println("最低分(设置后): " + statistics.getLowestScore());
        System.out.println("========================");

        // 4. 统计总题数和正确题数
        long totalQuestions = 0;
        long correctQuestions = 0;

        List<ExamSession> completedExams = examSessionRepository.findByUserAndStatus(user,
                ExamSession.ExamStatus.FINISHED);
        for (ExamSession exam : completedExams) {
            Object statsObj = studyRecordRepository.getExamSessionStats(exam.getId());
            if (statsObj != null && statsObj instanceof Object[]) {
                Object[] stats = (Object[]) statsObj;
                if (stats.length >= 2) {
                    Long total = stats[0] != null ? ((Number) stats[0]).longValue() : 0L;
                    Long correct = stats[1] != null ? ((Number) stats[1]).longValue() : 0L;
                    totalQuestions += total;
                    correctQuestions += correct;
                }
            }
        }

        statistics.setTotalQuestions(totalQuestions);
        statistics.setCorrectQuestions(correctQuestions);

        // 5. 计算正确率
        if (totalQuestions > 0) {
            double accuracyRate = (correctQuestions * 100.0) / totalQuestions;
            statistics.setAccuracyRate(Math.round(accuracyRate * 100.0) / 100.0); // 保留两位小数
        } else {
            statistics.setAccuracyRate(0.0);
        }

        // 6. 获取按科目统计的数据
        List<Object[]> subjectStats = examSessionRepository.getUserExamStatsBySubject(user);
        List<ExamStatisticsDTO.SubjectStatistics> subjectStatistics = new ArrayList<>();

        for (Object[] stat : subjectStats) {
            String subject = stat[0] != null ? stat[0].toString() : "未知科目";
            Long examCount = stat[1] != null ? ((Number) stat[1]).longValue() : 0L;
            Double avgScore = stat[2] != null ? ((Number) stat[2]).doubleValue() : 0.0;

            ExamStatisticsDTO.SubjectStatistics subjectStat = new ExamStatisticsDTO.SubjectStatistics(subject,
                    examCount, avgScore);
            subjectStatistics.add(subjectStat);
        }

        statistics.setSubjectStatistics(subjectStatistics);

        return statistics;
    }
}
