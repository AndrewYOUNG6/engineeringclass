package com.example.computerscience.service.impl;

import com.example.computerscience.entity.Feedback;
import com.example.computerscience.repository.FeedbackRepository;
import com.example.computerscience.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 反馈服务实现类
 */
@Service
@Transactional
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private com.example.computerscience.service.NotificationService notificationService;

    @Override
    public Feedback submitFeedback(Feedback feedback) {
        return feedbackRepository.save(feedback);
    }

    @Override
    public Optional<Feedback> getFeedbackById(Long id) {
        return feedbackRepository.findById(id);
    }

    @Override
    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }

    @Override
    public List<Feedback> getFeedbacksByType(String type) {
        return feedbackRepository.findByType(type);
    }

    @Override
    public List<Feedback> getFeedbacksByStatus(String status) {
        return feedbackRepository.findByStatus(status);
    }

    @Override
    public Feedback updateFeedbackStatus(Long id, String status, String processingResult, String processedBy) {
        Optional<Feedback> optionalFeedback = feedbackRepository.findById(id);
        if (optionalFeedback.isPresent()) {
            Feedback feedback = optionalFeedback.get();
            feedback.setStatus(status);
            feedback.setProcessingResult(processingResult);
            feedback.setProcessedBy(processedBy);
            feedback.setProcessedAt(new Date());
            Feedback savedFeedback = feedbackRepository.save(feedback);

            // 如果反馈关联了用户，则发送通知
            if (savedFeedback.getUserId() != null && "RESOLVED".equals(status)) {
                String title = "您的反馈已有回复";
                String content = "您提交的反馈【" + savedFeedback.getTitle() + "】已被处理。\n\n管理员回复：" + processingResult;

                try {
                    notificationService.createNotification(
                            savedFeedback.getUserId(),
                            com.example.computerscience.entity.NotificationType.FEEDBACK_REPLY,
                            title,
                            content,
                            savedFeedback.getId(),
                            "FEEDBACK");
                } catch (Exception e) {
                    // 通知发送失败不应影响反馈状态更新，仅记录日志
                    org.slf4j.LoggerFactory.getLogger(FeedbackServiceImpl.class).error("发送反馈回复通知失败: " + e.getMessage());
                }
            }

            return savedFeedback;
        }
        throw new RuntimeException("Feedback not found with id: " + id);
    }

    @Override
    public void deleteFeedback(Long id) {
        feedbackRepository.deleteById(id);
    }

    @Override
    public long countFeedbacks() {
        return feedbackRepository.count();
    }

    @Override
    public List<Map<String, Object>> countFeedbacksByType() {
        List<Feedback> allFeedbacks = feedbackRepository.findAll();
        Map<String, Long> countMap = allFeedbacks.stream()
                .collect(Collectors.groupingBy(Feedback::getType, Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        countMap.forEach((type, count) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("type", type);
            item.put("count", count);
            result.add(item);
        });
        return result;
    }

    @Override
    public Map<String, Long> countFeedbacksByDay(int days) {
        long now = System.currentTimeMillis();
        long startTime = now - (long) days * 24 * 60 * 60 * 1000;
        List<Feedback> feedbacks = feedbackRepository.findByCreatedAtBetween(new Date(startTime), new Date(now));

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        return feedbacks.stream()
                .collect(Collectors.groupingBy(f -> sdf.format(f.getCreatedAt()), Collectors.counting()));
    }

    @Override
    public List<Feedback> searchFeedbacks(String search) {
        if (search == null || search.trim().isEmpty()) {
            return feedbackRepository.findAll();
        }
        return feedbackRepository.findByTitleContainingOrContentContaining(search, search);
    }
}