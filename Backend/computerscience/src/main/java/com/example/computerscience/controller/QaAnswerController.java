package com.example.computerscience.controller;

import com.example.computerscience.annotation.LogOperation;
import com.example.computerscience.entity.QaAnswer;
import com.example.computerscience.service.QaAnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/qa/answers")
@CrossOrigin(origins = "*")
public class QaAnswerController {
    
    @Autowired
    private QaAnswerService qaAnswerService;
    
    public static class CreateAnswerRequest {
        private Long questionId;
        private Long userId;
        private String content;
        
        public CreateAnswerRequest() {}
        
        public Long getQuestionId() { return questionId; }
        public void setQuestionId(Long questionId) { this.questionId = questionId; }
        
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }
    
    // 内部类，用于返回给前端的DTO
    public static class AnswerDTO {
        private Long id;
        private String content;
        private Long questionId;
        private Long userId;
        private String userName;
        private String userEmail;
        private Boolean isAccepted;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        
        public AnswerDTO() {}
        
        // 构造函数
        public AnswerDTO(QaAnswer answer) {
            this.id = answer.getId();
            this.content = answer.getContent();
            this.isAccepted = answer.getIsAccepted();
            this.createdAt = answer.getCreatedAt();
            this.updatedAt = answer.getUpdatedAt();
            
            // 设置问题ID
            if (answer.getQuestion() != null) {
                this.questionId = answer.getQuestion().getId();
            }
            
            // 设置用户信息
            if (answer.getUser() != null) {
                this.userId = answer.getUser().getId();
                this.userName = answer.getUser().getName();
                this.userEmail = answer.getUser().getEmail();
            }
        }
        
        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        
        public Long getQuestionId() { return questionId; }
        public void setQuestionId(Long questionId) { this.questionId = questionId; }
        
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }
        
        public String getUserEmail() { return userEmail; }
        public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
        
        public Boolean getIsAccepted() { return isAccepted; }
        public void setIsAccepted(Boolean isAccepted) { this.isAccepted = isAccepted; }
        
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        
        public LocalDateTime getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    }
    
    /**
     * 创建回答
     * @param request 包含问题ID、用户ID和回答内容的请求对象
     * @return 创建结果
     */
    @PostMapping
    @LogOperation(operationType = "CREATE", module = "QA", description = "回答问题/留言")
    public ResponseEntity<Map<String, Object>> createAnswer(
            @RequestBody CreateAnswerRequest request) {
        
        Map<String, Object> response = new HashMap<>();
        try {
            // 验证参数
            if (request.getQuestionId() == null) {
                response.put("success", false);
                response.put("message", "问题ID不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (request.getUserId() == null) {
                response.put("success", false);
                response.put("message", "用户ID不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (request.getContent() == null || request.getContent().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "回答内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            QaAnswer answer = qaAnswerService.createAnswer(request.getQuestionId(), request.getUserId(), request.getContent());
            AnswerDTO answerDTO = new AnswerDTO(answer);
            response.put("success", true);
            response.put("message", "回答创建成功");
            response.put("data", answerDTO);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建回答失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 获取问题的所有回答
     * @param questionId 问题ID
     * @return 回答列表
     */
    @GetMapping("/question/{questionId}")
    public ResponseEntity<Map<String, Object>> getAnswersByQuestionId(@PathVariable Long questionId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<QaAnswer> answers = qaAnswerService.getAnswersByQuestionId(questionId);
            List<AnswerDTO> answerDTOs = answers.stream()
                    .map(AnswerDTO::new)
                    .collect(Collectors.toList());
            response.put("success", true);
            response.put("message", "获取回答列表成功");
            response.put("data", answerDTOs);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取回答列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 获取回答详情
     * @param id 回答ID
     * @return 回答详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getAnswerById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Optional<QaAnswer> answerOpt = qaAnswerService.getAnswerById(id);
            if (answerOpt.isPresent()) {
                response.put("success", true);
                response.put("message", "获取回答成功");
                response.put("data", answerOpt.get());
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "回答不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取回答失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 更新回答
     * @param id 回答ID
     * @param payload 包含新内容的请求体
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateAnswer(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload) {
        
        Map<String, Object> response = new HashMap<>();
        try {
            String content = payload.get("content");
            if (content == null || content.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "回答内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            QaAnswer updatedAnswer = qaAnswerService.updateAnswer(id, content);
            response.put("success", true);
            response.put("message", "回答更新成功");
            response.put("data", updatedAnswer);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新回答失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 删除回答
     * @param id 回答ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteAnswer(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            qaAnswerService.deleteAnswer(id);
            response.put("success", true);
            response.put("message", "回答删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除回答失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 设置最佳答案
     * @param id 回答ID
     * @return 设置结果
     */
    @PostMapping("/{id}/accept")
    public ResponseEntity<Map<String, Object>> acceptAnswer(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            qaAnswerService.acceptAnswer(id);
            response.put("success", true);
            response.put("message", "已设置为最佳答案");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "设置最佳答案失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}