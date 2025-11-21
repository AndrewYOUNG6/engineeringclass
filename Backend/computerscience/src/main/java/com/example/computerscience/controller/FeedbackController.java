package com.example.computerscience.controller;

import com.example.computerscience.entity.Feedback;
import com.example.computerscience.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 反馈API控制器
 */
@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class FeedbackController {
    
    @Autowired
    private FeedbackService feedbackService;
    
    /**
     * 提交新反馈
     */
    @PostMapping
    public ResponseEntity<Feedback> submitFeedback(@RequestBody Feedback feedback) {
        Feedback savedFeedback = feedbackService.submitFeedback(feedback);
        return new ResponseEntity<>(savedFeedback, HttpStatus.CREATED);
    }
    
    /**
     * 获取所有反馈（管理员）
     */
    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedbacks() {
        List<Feedback> feedbacks = feedbackService.getAllFeedbacks();
        return new ResponseEntity<>(feedbacks, HttpStatus.OK);
    }
    
    /**
     * 根据ID获取反馈（管理员）
     */
    @GetMapping("/{id}")
    public ResponseEntity<Feedback> getFeedbackById(@PathVariable Long id) {
        Optional<Feedback> feedback = feedbackService.getFeedbackById(id);
        return feedback.map(ResponseEntity::ok)
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    /**
     * 更新反馈状态（管理员）
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Feedback> updateFeedbackStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String processingResult,
            @RequestParam(required = false) String processedBy) {
        try {
            Feedback updatedFeedback = feedbackService.updateFeedbackStatus(id, status, processingResult, processedBy);
            return new ResponseEntity<>(updatedFeedback, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    
    /**
     * 根据类型获取反馈
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Feedback>> getFeedbacksByType(@PathVariable String type) {
        List<Feedback> feedbacks = feedbackService.getFeedbacksByType(type);
        return new ResponseEntity<>(feedbacks, HttpStatus.OK);
    }
    
    /**
     * 根据状态获取反馈
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Feedback>> getFeedbacksByStatus(@PathVariable String status) {
        List<Feedback> feedbacks = feedbackService.getFeedbacksByStatus(status);
        return new ResponseEntity<>(feedbacks, HttpStatus.OK);
    }
    
    /**
     * 删除反馈（管理员）
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(@PathVariable Long id) {
        feedbackService.deleteFeedback(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    
    /**
     * 统计反馈数量
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countFeedbacks() {
        long count = feedbackService.countFeedbacks();
        return new ResponseEntity<>(count, HttpStatus.OK);
    }
    
    /**
     * 按类型统计反馈数量
     */
    @GetMapping("/count/by-type")
    public ResponseEntity<java.util.Map<String, Long>> countFeedbacksByType() {
        java.util.Map<String, Long> countMap = feedbackService.countFeedbacksByType();
        return new ResponseEntity<>(countMap, HttpStatus.OK);
    }
}