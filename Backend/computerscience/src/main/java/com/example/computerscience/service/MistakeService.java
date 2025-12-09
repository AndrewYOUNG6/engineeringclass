package com.example.computerscience.service;

import com.example.computerscience.entity.MistakeReview;
import com.example.computerscience.entity.User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 错题服务接口
 */
public interface MistakeService {

    /**
     * 添加错题
     */
    void addMistake(User user, Long questionId, String userAnswer, Long examSessionId);

    /**
     * 根据ID获取错题
     */
    Optional<MistakeReview> getMistakeById(Long id);

    /**
     * 获取用户的错题列表（支持过滤）
     */
    List<MistakeReview> getUserMistakes(User user, String knowledgePoint, Integer difficultyLevel);

    /**
     * 根据掌握程度获取错题
     */
    List<MistakeReview> getUserMistakesByMasteryLevel(User user, Integer masteryLevel);

    /**
     * 获取需要复习的错题
     */
    List<MistakeReview> getDueReviews(User user);

    /**
     * 更新错题掌握程度
     */
    MistakeReview updateMasteryLevel(Long mistakeId, Integer masteryLevel);

    /**
     * 删除错题
     */
    void deleteMistake(Long mistakeId);

    /**
     * 统计用户的错题数量
     */
    long countUserMistakes(User user);

    /**
     * 获取用户的错题统计信息
     */
    Map<String, Object> getMistakeStats(User user);

    /**
     * 按知识点统计错题
     */
    Map<String, Long> getMistakesByKnowledgePoint(User user);

    /**
     * 按难度等级统计错题
     */
    Map<String, Long> getMistakesByDifficultyLevel(User user);

    /**
     * 开始错题复习模式
     */
    com.example.computerscience.entity.ExamSession startReviewSession(User user);
}
