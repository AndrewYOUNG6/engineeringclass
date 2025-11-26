package com.example.computerscience.controller;

import com.example.computerscience.entity.Feedback;
import com.example.computerscience.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 反馈API控制器
 */
@RestController
@RequestMapping("/api/feedback")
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
    public ResponseEntity<Map<String, Object>> getAllFeedbacks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        
        Map<String, Object> response = new HashMap<>();
        try {
            List<Feedback> feedbacks;
            
            // 根据筛选条件查询
            if (search != null && !search.isEmpty()) {
                feedbacks = feedbackService.searchFeedbacks(search);
            } else if (type != null && !type.isEmpty()) {
                feedbacks = feedbackService.getFeedbacksByType(type);
            } else if (status != null && !status.isEmpty()) {
                feedbacks = feedbackService.getFeedbacksByStatus(status);
            } else {
                feedbacks = feedbackService.getAllFeedbacks();
            }
            
            // 分页处理
            int totalElements = feedbacks.size();
            int totalPages = (int) Math.ceil((double) totalElements / size);
            int start = page * size;
            int end = Math.min(start + size, totalElements);
            
            List<Feedback> pageContent = start < totalElements ? 
                feedbacks.subList(start, end) : new ArrayList<>();
            
            // 构建分页响应数据
            Map<String, Object> pageData = new HashMap<>();
            pageData.put("content", pageContent);
            pageData.put("totalElements", totalElements);
            pageData.put("totalPages", totalPages);
            pageData.put("size", size);
            pageData.put("number", page);
            pageData.put("numberOfElements", pageContent.size());
            pageData.put("first", page == 0);
            pageData.put("last", page >= totalPages - 1);
            
            response.put("success", true);
            response.put("data", pageData);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取反馈列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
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
    public ResponseEntity<Map<String, Object>> updateFeedbackStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String processingResult,
            @RequestParam(required = false) String processedBy) {
        Map<String, Object> response = new HashMap<>();
        try {
            Feedback updatedFeedback = feedbackService.updateFeedbackStatus(id, status, processingResult, processedBy);
            response.put("success", true);
            response.put("data", updatedFeedback);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", "反馈状态更新失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * 回复反馈（管理员）
     */
    @PutMapping("/{id}/reply")
    public ResponseEntity<Map<String, Object>> replyFeedback(
            @PathVariable Long id,
            @RequestBody Map<String, String> replyData) {
        Map<String, Object> response = new HashMap<>();
        try {
            String reply = replyData.get("reply");
            String status = replyData.get("status");
            
            if (reply == null || reply.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "回复内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            Feedback updatedFeedback = feedbackService.updateFeedbackStatus(id, 
                status != null ? status : "RESOLVED", reply, "管理员");
            response.put("success", true);
            response.put("data", updatedFeedback);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", "回复反馈失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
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
     * 获取反馈总数统计
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getFeedbackStats() {
        Map<String, Object> response = new HashMap<>();
        try {
            long totalCount = feedbackService.countFeedbacks();
            int pendingCount = feedbackService.getFeedbacksByStatus("PENDING").size();
            int processedCount = feedbackService.getFeedbacksByStatus("RESOLVED").size() + 
                                 feedbackService.getFeedbacksByStatus("CLOSED").size();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalFeedback", (int)totalCount);
            stats.put("pendingFeedback", pendingCount);
            stats.put("processedFeedback", processedCount);
            stats.put("satisfactionRate", 0); // 暂时设置为0，后续可以添加满意度统计
            
            response.put("success", true);
            response.put("data", stats);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取反馈统计失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 按类型统计反馈数量
     */
    @GetMapping("/count/by-type")
    public ResponseEntity<Map<String, Object>> countFeedbacksByType() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Integer> countByType = feedbackService.countFeedbacksByType();
            
            response.put("success", true);
            response.put("message", "获取类型统计成功");
            response.put("data", countByType);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取类型统计失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}