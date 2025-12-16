package com.example.computerscience.controller;

import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.User;
import com.example.computerscience.service.QuestionService;
import com.example.computerscience.service.UserService;
import com.example.computerscience.log.LogUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import javax.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @Autowired
    private UserService userService;
    
    private static final Logger logger = LogUtils.getLogger(QuestionController.class);
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        if (request == null) return "unknown";
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private User getAuthenticatedUser(String userIdStr) {
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw new RuntimeException("User not logged in");
        }
        return userService.findById(Long.parseLong(userIdStr))
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void checkPermission(User user) {
        if (user.getRole() != com.example.computerscience.entity.UserRole.ADMIN &&
                user.getRole() != com.example.computerscience.entity.UserRole.TEACHER) {
            throw new RuntimeException("Unauthorized: Requires ADMIN or TEACHER role");
        }
    }

    @GetMapping
    public Map<String, Object> listQuestions(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {

        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            Page<Question> questionPage;
            if (keyword != null && !keyword.trim().isEmpty()) {
                questionPage = questionService.searchQuestions(keyword.trim(), PageRequest.of(page, size));
            } else {
                questionPage = questionService.getAllQuestions(PageRequest.of(page, size));
            }

            response.put("success", true);
            response.put("content", questionPage.getContent());
            response.put("totalPages", questionPage.getTotalPages());
            response.put("totalElements", questionPage.getTotalElements());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getQuestion(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            Question question = questionService.getQuestionById(id)
                    .orElseThrow(() -> new RuntimeException("Question not found"));
            response.put("success", true);
            response.put("data", question);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping
    public Map<String, Object> createQuestion(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestBody Question question,
            HttpServletRequest request) {
        String clientIp = getClientIpAddress(request);
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            LogUtils.info(logger, "创建题目: userId={}, questionType={}, ip={}", 
                user.getId(), question.getQuestionType(), clientIp);

            Question created = questionService.createQuestion(question, user);
            
            LogUtils.info(logger, "题目创建成功: questionId={}, userId={}, ip={}", 
                created.getId(), user.getId(), clientIp);
            
            response.put("success", true);
            response.put("data", created);
        } catch (Exception e) {
            LogUtils.error(logger, "创建题目失败: userId={}, ip={}", userIdStr, clientIp, e);
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateQuestion(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id,
            @RequestBody Question question) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            Question updated = questionService.updateQuestion(question, id);
            response.put("success", true);
            response.put("data", updated);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteQuestion(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            questionService.deleteQuestion(id);
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }
}
