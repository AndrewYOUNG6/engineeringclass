package com.example.computerscience.service.impl;

import com.example.computerscience.entity.ExamSession;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.ExamSessionRepository;
import com.example.computerscience.repository.UserRepository;
import com.example.computerscience.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 成绩服务实现类
 */
@Service
@Transactional
public class ScoreServiceImpl implements ScoreService {

    @Autowired
    private ExamSessionRepository examSessionRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<ExamSession> getStudentScores(User student) {
        return examSessionRepository.findByUser(student);
    }

    @Override
    public List<ExamSession> getStudentScoresByPaper(User student, Long paperId) {
        return examSessionRepository.findByUserAndPaperId(student, paperId);
    }

    @Override
    public List<ExamSession> getPaperScores(Long paperId) {
        return examSessionRepository.findByPaperId(paperId);
    }

    @Override
    public Map<String, Object> getPaperScoreStats(Long paperId) {
        List<ExamSession> scores = getPaperScores(paperId);
        return calculateScoreStats(scores);
    }

    @Override
    public Map<String, Object> getStudentScoreStats(User student) {
        List<ExamSession> scores = getStudentScores(student);
        return calculateScoreStats(scores);
    }

    @Override
    public Page<ExamSession> getAllScores(Pageable pageable) {
        return examSessionRepository.findAll(pageable);
    }

    @Override
    public Page<ExamSession> searchScores(String keyword, Pageable pageable) {
        // 根据学生姓名或学号搜索
        List<User> students = userRepository.findByUsernameContainingOrNameContainingOrEmailContaining(keyword, keyword, keyword);
        if (students.isEmpty()) {
            return Page.empty(pageable);
        }

        // 目前ExamSessionRepository没有直接的方法根据多个用户查询，后续可以考虑添加
        // 暂时返回所有考试成绩
        return examSessionRepository.findAll(pageable);
    }

    @Override
    public Page<ExamSession> searchScoresByScoreRange(Integer minScore, Integer maxScore, Pageable pageable) {
        // 目前ExamSessionRepository没有直接的方法根据分数范围查询，后续可以考虑添加
        // 暂时返回所有考试成绩
        return examSessionRepository.findAll(pageable);
    }

    @Override
    public List<Map<String, Object>> getScoreRanking(Long paperId, int limit) {
        List<ExamSession> scores = getPaperScores(paperId);
        
        // 按分数降序排序
        List<ExamSession> sortedScores = scores.stream()
                .filter(session -> session.getTotalScore() != null)
                .sorted((s1, s2) -> s2.getTotalScore().compareTo(s1.getTotalScore()))
                .limit(limit)
                .collect(Collectors.toList());

        // 构建排名结果
        List<Map<String, Object>> ranking = new ArrayList<>();
        for (int i = 0; i < sortedScores.size(); i++) {
            ExamSession session = sortedScores.get(i);
            Map<String, Object> rankItem = new HashMap<>();
            rankItem.put("rank", i + 1);
            rankItem.put("student", session.getUser());
            rankItem.put("score", session.getTotalScore());
            rankItem.put("examSession", session);
            ranking.add(rankItem);
        }

        return ranking;
    }

    @Override
    public Map<String, Object> getStudentRanking(Long paperId, User student) {
        List<ExamSession> scores = getPaperScores(paperId);
        
        // 按分数降序排序
        List<ExamSession> sortedScores = scores.stream()
                .filter(session -> session.getTotalScore() != null)
                .sorted((s1, s2) -> s2.getTotalScore().compareTo(s1.getTotalScore()))
                .collect(Collectors.toList());

        // 查找学生排名
        int rank = -1;
        for (int i = 0; i < sortedScores.size(); i++) {
            if (sortedScores.get(i).getUser().getId().equals(student.getId())) {
                rank = i + 1;
                break;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("student", student);
        result.put("rank", rank);
        result.put("totalStudents", sortedScores.size());

        // 如果找到学生，添加成绩信息
        if (rank > 0) {
            ExamSession studentSession = sortedScores.get(rank - 1);
            result.put("score", studentSession.getTotalScore());
            result.put("examSession", studentSession);
        }

        return result;
    }

    /**
     * 计算成绩统计信息
     */
    private Map<String, Object> calculateScoreStats(List<ExamSession> scores) {
        Map<String, Object> stats = new HashMap<>();
        
        // 筛选出有分数的考试
        List<ExamSession> scoredSessions = scores.stream()
                .filter(session -> session.getTotalScore() != null)
                .collect(Collectors.toList());

        if (scoredSessions.isEmpty()) {
            stats.put("totalExams", 0);
            stats.put("averageScore", 0.0);
            stats.put("highestScore", 0);
            stats.put("lowestScore", 0);
            stats.put("scoreDistribution", new HashMap<>());
            return stats;
        }

        // 计算总分
        int totalScore = scoredSessions.stream()
                .mapToInt(ExamSession::getTotalScore)
                .sum();

        // 计算平均分
        double averageScore = (double) totalScore / scoredSessions.size();

        // 计算最高分
        int highestScore = scoredSessions.stream()
                .mapToInt(ExamSession::getTotalScore)
                .max()
                .orElse(0);

        // 计算最低分
        int lowestScore = scoredSessions.stream()
                .mapToInt(ExamSession::getTotalScore)
                .min()
                .orElse(0);

        // 计算分数分布
        Map<String, Long> scoreDistribution = scoredSessions.stream()
                .collect(Collectors.groupingBy(
                        session -> {
                            int score = session.getTotalScore();
                            // 按10分区间分组
                            return String.format("%d-%d", score / 10 * 10, score / 10 * 10 + 9);
                        },
                        Collectors.counting()
                ));

        stats.put("totalExams", scoredSessions.size());
        stats.put("averageScore", Math.round(averageScore * 100.0) / 100.0);
        stats.put("highestScore", highestScore);
        stats.put("lowestScore", lowestScore);
        stats.put("scoreDistribution", scoreDistribution);

        return stats;
    }
}