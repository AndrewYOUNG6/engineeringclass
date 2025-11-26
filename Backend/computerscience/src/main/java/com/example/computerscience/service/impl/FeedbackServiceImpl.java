package com.example.computerscience.service.impl;

import com.example.computerscience.entity.Feedback;
import com.example.computerscience.repository.FeedbackRepository;
import com.example.computerscience.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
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
            return feedbackRepository.save(feedback);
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
    public Map<String, Integer> countFeedbacksByType() {
        List<Feedback> allFeedbacks = feedbackRepository.findAll();
        return allFeedbacks.stream()
                .collect(Collectors.groupingBy(Feedback::getType, Collectors.summingInt(e -> 1)));
    }

    @Override
    public List<Feedback> searchFeedbacks(String search) {
        if (search == null || search.trim().isEmpty()) {
            return feedbackRepository.findAll();
        }
        return feedbackRepository.findByTitleContainingOrContentContaining(search, search);
    }
}