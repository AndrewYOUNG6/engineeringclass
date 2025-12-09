package com.example.computerscience.service.impl;

import com.example.computerscience.entity.MistakeReview;
import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.MistakeReviewRepository;
import com.example.computerscience.repository.QuestionRepository;
import com.example.computerscience.repository.StudyRecordRepository;
import com.example.computerscience.service.MistakeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 错题服务实现类
 */
@Service
@Transactional
public class MistakeServiceImpl implements MistakeService {

    @Autowired
    private MistakeReviewRepository mistakeReviewRepository;

    @Autowired
    private StudyRecordRepository studyRecordRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Override
    public void addMistake(User user, Long questionId, String userAnswer, Long examSessionId) {
        // 获取题目
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + questionId));

        // 检查错题是否已存在
        Optional<MistakeReview> existingMistake = mistakeReviewRepository.findByUserAndQuestion(user, question);
        if (existingMistake.isPresent()) {
            // 如果已存在，更新复习次数
            MistakeReview mistake = existingMistake.get();
            mistake.setReviewCount(mistake.getReviewCount() + 1);
            mistake.setNextReviewTime(LocalDateTime.now());
            mistakeReviewRepository.save(mistake);
        } else {
            // 如果不存在，创建新的错题记录
            MistakeReview mistake = new MistakeReview();
            mistake.setUser(user);
            mistake.setQuestion(question);
            mistake.setReviewCount(0);
            mistake.setNextReviewTime(LocalDateTime.now());
            mistake.setMasteryLevel(0);
            mistakeReviewRepository.save(mistake);
        }
    }

    @Override
    public Optional<MistakeReview> getMistakeById(Long id) {
        return mistakeReviewRepository.findById(id);
    }

    @Override
    public List<MistakeReview> getUserMistakes(User user, String knowledgePoint, Integer difficultyLevel) {
        if (knowledgePoint == null && difficultyLevel == null) {
            return mistakeReviewRepository.findByUser(user);
        }
        return mistakeReviewRepository.findByUserAndFilters(user, knowledgePoint, difficultyLevel);
    }

    @Override
    public List<MistakeReview> getUserMistakesByMasteryLevel(User user, Integer masteryLevel) {
        return mistakeReviewRepository.findByUserAndMasteryLevel(user, masteryLevel);
    }

    @Override
    public List<MistakeReview> getDueReviews(User user) {
        return mistakeReviewRepository.findDueReviews(user);
    }

    @Override
    public MistakeReview updateMasteryLevel(Long mistakeId, Integer masteryLevel) {
        // 获取错题
        MistakeReview mistake = mistakeReviewRepository.findById(mistakeId)
                .orElseThrow(() -> new RuntimeException("Mistake not found with id: " + mistakeId));

        // 更新掌握程度
        mistake.setMasteryLevel(masteryLevel);
        mistake.setReviewCount(mistake.getReviewCount() + 1);

        // 根据掌握程度设置下一次复习时间
        // 实现艾宾浩斯复习策略
        LocalDateTime nextReviewTime = calculateNextReviewTime(masteryLevel);
        mistake.setNextReviewTime(nextReviewTime);

        return mistakeReviewRepository.save(mistake);
    }

    @Override
    public void deleteMistake(Long mistakeId) {
        mistakeReviewRepository.deleteById(mistakeId);
    }

    @Override
    public long countUserMistakes(User user) {
        return mistakeReviewRepository.countByUser(user);
    }

    @Override
    public Map<String, Object> getMistakeStats(User user) {
        // 获取用户的所有错题
        List<MistakeReview> mistakes = mistakeReviewRepository.findByUser(user);

        // 计算统计信息
        long totalMistakes = mistakes.size();
        long dueReviews = mistakes.stream()
                .filter(mistake -> mistake.getNextReviewTime().isBefore(LocalDateTime.now()))
                .count();

        // 计算不同掌握程度的错题数量
        Map<Integer, Long> masteryLevelStats = mistakes.stream()
                .collect(Collectors.groupingBy(MistakeReview::getMasteryLevel, Collectors.counting()));

        // 构建统计结果
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalMistakes", totalMistakes);
        stats.put("dueReviews", dueReviews);
        stats.put("masteryLevelStats", masteryLevelStats);

        return stats;
    }

    @Override
    public Map<String, Long> getMistakesByKnowledgePoint(User user) {
        // 获取用户的所有错题
        List<MistakeReview> mistakes = mistakeReviewRepository.findByUser(user);

        // 按知识点统计错题数量
        return mistakes.stream()
                .collect(Collectors.groupingBy(
                        mistake -> mistake.getQuestion().getKnowledgePoint(),
                        Collectors.counting()));
    }

    @Autowired
    private com.example.computerscience.service.ExamService examService;

    @Override
    public com.example.computerscience.entity.ExamSession startReviewSession(User user) {
        // 获取需要复习的错题
        List<MistakeReview> dueReviews = getDueReviews(user);

        // 提取题目ID
        List<Long> questionIds = dueReviews.stream()
                .map(mistake -> mistake.getQuestion().getId())
                .collect(Collectors.toList());

        if (questionIds.isEmpty()) {
            throw new RuntimeException("No mistakes due for review");
        }

        // 创建复习会话
        return examService.createReviewSession(user, questionIds);
    }

    @Override
    public Map<String, Long> getMistakesByDifficultyLevel(User user) {
        // 获取用户的所有错题
        List<MistakeReview> mistakes = mistakeReviewRepository.findByUser(user);

        // 按难度等级统计错题数量
        return mistakes.stream()
                .collect(Collectors.groupingBy(
                        mistake -> mistake.getQuestion().getDifficultyLevel(),
                        Collectors.counting()));
    }

    /**
     * 计算下一次复习时间（基于艾宾浩斯遗忘曲线）
     * Level 0: 5 mins (Immediate review)
     * Level 1: 30 mins
     * Level 2: 12 hours
     * Level 3: 1 day
     * Level 4: 2 days
     * Level 5: 4 days
     * Level 6: 7 days
     * Level 7: 15 days
     */
    private LocalDateTime calculateNextReviewTime(Integer masteryLevel) {
        LocalDateTime now = LocalDateTime.now();
        switch (masteryLevel) {
            case 0:
                return now.plusMinutes(5);
            case 1:
                return now.plusMinutes(30);
            case 2:
                return now.plusHours(12);
            case 3:
                return now.plusDays(1);
            case 4:
                return now.plusDays(2);
            case 5:
                return now.plusDays(4);
            case 6:
                return now.plusDays(7);
            case 7:
                return now.plusDays(15);
            default:
                return now.plusDays(30); // 熟练掌握后，每月复习一次
        }
    }
}
