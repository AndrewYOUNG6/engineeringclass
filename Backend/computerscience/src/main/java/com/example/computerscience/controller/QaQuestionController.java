package com.example.computerscience.controller;

import com.example.computerscience.entity.QaQuestion;
import com.example.computerscience.entity.User;
import com.example.computerscience.service.KeywordFilterService;
import com.example.computerscience.service.QaQuestionService;
import com.example.computerscience.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Q&A问答控制器
 */
@RestController
@RequestMapping("/api/qa")
public class QaQuestionController {
    
    @Autowired
    private QaQuestionService qaQuestionService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private KeywordFilterService keywordFilterService;
    
    /**
     * 创建问题
     */
    @PostMapping("/questions")
    public ResponseEntity<Map<String, Object>> createQuestion(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String title = (String) request.get("title");
            String content = (String) request.get("content");
            @SuppressWarnings("unchecked")
            List<String> tags = (List<String>) request.get("tags");
            Long userId = Long.parseLong(request.get("userId").toString());
            
            // 验证必填字段
            if (title == null || title.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "问题标题不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (content == null || content.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "问题内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 关键词过滤验证：检查标题和内容
            String textToCheck = title + " " + content;
            List<String> foundKeywords = keywordFilterService.findForbiddenKeywords(textToCheck);
            
            if (!foundKeywords.isEmpty()) {
                response.put("success", false);
                response.put("message", "内容包含敏感词，无法发布");
                response.put("forbiddenKeywords", foundKeywords);
                return ResponseEntity.badRequest().body(response);
            }
            
            // 查找用户
            Optional<User> userOpt = userService.findById(userId);
            if (!userOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 创建问题
            QaQuestion question = new QaQuestion();
            question.setTitle(title.trim());
            question.setContent(content.trim());
            // 设置标签，如果为 null 则使用空列表
            if (tags != null && !tags.isEmpty()) {
                question.setTags(tags);
            } else {
                question.setTags(new ArrayList<>());
            }
            question.setUser(userOpt.get());
            
            QaQuestion savedQuestion = qaQuestionService.createQuestion(question);
            
            response.put("success", true);
            response.put("message", "问题发布成功");
            response.put("data", convertToMap(savedQuestion));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "发布问题失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 获取问题列表
     */
    @GetMapping("/questions")
    public ResponseEntity<Map<String, Object>> getQuestions(
            @RequestParam(defaultValue = "latest") String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Page<QaQuestion> questionPage;
            
            switch (type) {
                case "hot":
                    questionPage = qaQuestionService.findHotQuestions(page, size);
                    break;
                case "unsolved":
                    questionPage = qaQuestionService.findUnsolvedQuestions(page, size);
                    break;
                case "solved":
                    questionPage = qaQuestionService.findSolvedQuestions(page, size);
                    break;
                case "latest":
                default:
                    questionPage = qaQuestionService.findLatestQuestions(page, size);
                    break;
            }
            
            List<Map<String, Object>> questions = questionPage.getContent().stream()
                    .map(this::convertToMap)
                    .collect(Collectors.toList());
            
            response.put("success", true);
            response.put("message", "获取问题列表成功");
            response.put("data", questions);
            response.put("total", questionPage.getTotalElements());
            response.put("page", questionPage.getNumber());
            response.put("size", questionPage.getSize());
            response.put("totalPages", questionPage.getTotalPages());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取问题列表失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 根据用户ID获取问题列表
     */
    @GetMapping("/questions/user/{userId}")
    public ResponseEntity<Map<String, Object>> getQuestionsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<User> userOpt = userService.findById(userId);
            if (!userOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.badRequest().body(response);
            }
            
            Page<QaQuestion> questionPage = qaQuestionService.findByUser(userOpt.get(), page, size);
            
            List<Map<String, Object>> questions = questionPage.getContent().stream()
                    .map(this::convertToMap)
                    .collect(Collectors.toList());
            
            response.put("success", true);
            response.put("message", "获取用户问题列表成功");
            response.put("data", questions);
            response.put("total", questionPage.getTotalElements());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户问题列表失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 根据ID获取问题详情
     */
    @GetMapping("/questions/{id}")
    public ResponseEntity<Map<String, Object>> getQuestionById(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            javax.servlet.http.HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<QaQuestion> questionOpt = qaQuestionService.findById(id);
            if (!questionOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "问题不存在");
                return ResponseEntity.notFound().build();
            }
            
            QaQuestion question = questionOpt.get();
            
            // 解析用户ID
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    // 忽略无效的用户ID
                }
            }
            
            // 获取用户IP
            String userIp = getClientIpAddress(request);
            
            // 增加浏览次数（Redis防重复 + 异步更新）
            qaQuestionService.incrementViewCount(id, userId, userIp);
            
            response.put("success", true);
            response.put("message", "获取问题详情成功");
            response.put("data", convertToMap(question));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取问题详情失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 获取客户端真实IP地址
     */
    private String getClientIpAddress(javax.servlet.http.HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 处理多个IP的情况，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
    
    /**
     * 搜索问题
     */
    @GetMapping("/questions/search")
    public ResponseEntity<Map<String, Object>> searchQuestions(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Page<QaQuestion> questionPage = qaQuestionService.searchQuestions(keyword, page, size);
            
            List<Map<String, Object>> questions = questionPage.getContent().stream()
                    .map(this::convertToMap)
                    .collect(Collectors.toList());
            
            response.put("success", true);
            response.put("message", "搜索问题成功");
            response.put("data", questions);
            response.put("total", questionPage.getTotalElements());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "搜索问题失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
     /**
     * 删除问题（管理员使用）
     */
    @DeleteMapping("/questions/{id}")
    public ResponseEntity<Map<String, Object>> deleteQuestion(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            Optional<QaQuestion> questionOpt = qaQuestionService.findById(id);
            if (!questionOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "问题不存在");
                return ResponseEntity.badRequest().body(response);
            }

            qaQuestionService.deleteQuestion(id);

            response.put("success", true);
            response.put("message", "问题删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除问题失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }



    
    /**
     * 获取问题统计数据
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, Object> statistics = qaQuestionService.getStatistics();
            response.put("success", true);
            response.put("message", "获取统计数据成功");
            response.put("data", statistics);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取统计数据失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 获取标签统计数据（按点击量排序，返回前5名）
     */
    @GetMapping("/tag-statistics")
    public ResponseEntity<Map<String, Object>> getTagStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 获取按点击量排序的标签统计（前5名）
            List<Object[]> tagStatistics = qaQuestionService.getTagViewCountStatistics();
            
            // 转换为Map格式
            Map<String, Long> tagStatsMap = new HashMap<>();
            for (Object[] row : tagStatistics) {
                String tag = (String) row[0];
                Long viewCount = ((Number) row[1]).longValue(); // 点击量总和
                tagStatsMap.put(tag, viewCount);
            }
            
            response.put("success", true);
            response.put("message", "获取标签统计数据成功");
            response.put("data", tagStatsMap);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取标签统计数据失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 将QaQuestion转换为Map（不包含敏感信息）
     */
    private Map<String, Object> convertToMap(QaQuestion question) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", question.getId());
        map.put("title", question.getTitle());
        map.put("content", question.getContent());
        // 确保 tags 始终是一个列表，即使为 null 也返回空列表
        map.put("tags", question.getTags() != null ? question.getTags() : new ArrayList<>());
        map.put("viewCount", question.getViewCount());
        map.put("answerCount", question.getAnswerCount());
        map.put("isSolved", question.getIsSolved());
        map.put("createdAt", question.getCreatedAt());
        map.put("updatedAt", question.getUpdatedAt());
        
        // 用户信息（不包含密码）
        if (question.getUser() != null) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", question.getUser().getId());
            userMap.put("username", question.getUser().getUsername());
            userMap.put("name", question.getUser().getName());
            userMap.put("email", question.getUser().getEmail());
            map.put("user", userMap);
        }
        
        return map;
    }
}

