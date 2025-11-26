package com.example.computerscience.service;

import com.example.computerscience.entity.Feedback;

import java.util.List;
import java.util.Optional;

/**
 * 反馈服务接口
 */
public interface FeedbackService {
    
    /**
     * 提交新反馈
     */
    Feedback submitFeedback(Feedback feedback);
    
    /**
     * 根据ID查询反馈
     */
    Optional<Feedback> getFeedbackById(Long id);
    
    /**
     * 查询所有反馈
     */
    List<Feedback> getAllFeedbacks();
    
    /**
     * 根据类型查询反馈
     */
    List<Feedback> getFeedbacksByType(String type);
    
    /**
     * 根据状态查询反馈
     */
    List<Feedback> getFeedbacksByStatus(String status);
    
    /**
     * 更新反馈状态
     */
    Feedback updateFeedbackStatus(Long id, String status, String processingResult, String processedBy);
    
    /**
     * 删除反馈
     */
    void deleteFeedback(Long id);
    
    /**
     * 统计反馈数量
     */
    long countFeedbacks();
    
    /**
     * 统计不同类型的反馈数量
     */
    java.util.Map<String, Integer> countFeedbacksByType();

    /**
     * 搜索反馈
     */
    List<Feedback> searchFeedbacks(String search);
}