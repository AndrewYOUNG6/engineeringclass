package com.example.computerscience.controller;

import com.example.computerscience.entity.QaAnswer;
import com.example.computerscience.service.QaAnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/qa/answers")
@CrossOrigin(origins = "*")
public class QaAnswerController {
    
    @Autowired
    private QaAnswerService qaAnswerService;
    
    /**
     * 创建回答
     * @param questionId 问题ID
     * @param userId 用户ID
     * @param content 回答内容
     * @return 创建结果
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createAnswer(
            @RequestParam Long questionId,
            @RequestParam Long userId,
            @RequestBody Map<String, String> payload) {
        
        Map<String, Object> response = new HashMap<>();
        try {
            String content = payload.get("content");
            if (content == null || content.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "回答内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            QaAnswer answer = qaAnswerService.createAnswer(questionId, userId, content);
            response.put("success", true);
            response.put("message", "回答创建成功");
            response.put("data", answer);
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
            response.put("success", true);
            response.put("message", "获取回答列表成功");
            response.put("data", answers);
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