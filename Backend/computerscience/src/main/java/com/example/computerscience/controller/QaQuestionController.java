package com.example.computerscience.controller;

import com.example.computerscience.annotation.LogOperation;
import com.example.computerscience.entity.QaQuestion;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.QaQuestionRepository;
import com.example.computerscience.service.KeywordFilterService;
import com.example.computerscience.service.QaQuestionService;
import com.example.computerscience.service.UserService;
import com.example.computerscience.util.XssSanitizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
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
    
    private static final Logger logger = LoggerFactory.getLogger(QaQuestionController.class);
    
    @Autowired
    private QaQuestionService qaQuestionService;
    
    @Autowired
    private QaQuestionRepository qaQuestionRepository;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private KeywordFilterService keywordFilterService;
    
    @Autowired(required = false)
    private com.example.computerscience.service.CacheService cacheService;
    
    /**
     * 创建问题
     */
    @PostMapping("/questions")
    @LogOperation(operationType = "CREATE", module = "QA", description = "创建问题")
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
    @GetMapping("/questions/{id:\\d+}")
    @Transactional  // 确保事务提交
    @LogOperation(operationType = "QUERY", module = "QA", description = "查看问题详情")
    public ResponseEntity<Map<String, Object>> getQuestionById(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            javax.servlet.http.HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 记录请求日志
            logger.error("========== 收到获取问题请求 ========== questionId={}, userId={}, URI={}", 
                    id, userIdStr, request.getRequestURI());
            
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
            logger.info("解析后的用户信息: userId={}, userIp={}", userId, userIp);
            
            // 先获取问题（不统计点击量）
            Optional<QaQuestion> questionOpt = qaQuestionService.findById(id);
            if (!questionOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "问题不存在");
                return ResponseEntity.notFound().build();
            }
            
            QaQuestion question = questionOpt.get();
            logger.info("问题获取结果: questionId={}, questionExists={}", id, question != null);
            
            // 直接更新浏览量（在Controller层直接调用，确保事务提交）
            try {
                logger.error("========== 开始更新问题 {} 的浏览量 ==========", id);
                int updated = qaQuestionRepository.incrementViewCount(id);
                logger.error("========== 问题 {} 浏览量更新结果: 影响行数={} ==========", id, updated);
                
                if (updated > 0) {
                    // 清除相关缓存，确保数据一致性
                    if (cacheService != null) {
                        cacheService.deletePopularTagsCache(); // 清除热门标签缓存（浏览量变化可能影响热门问题排序）
                    }
                    // 重新获取问题以获取最新的浏览量
                    question = qaQuestionService.findById(id).orElse(question);
                    logger.error("========== 问题 {} 浏览量已更新，当前浏览量: {} ==========", id, question.getViewCount());
                } else {
                    logger.error("========== 问题 {} 浏览量更新失败，影响行数为0，可能问题不存在 ==========", id);
                }
            } catch (Exception e) {
                logger.error("========== 更新问题浏览量失败: questionId={}, error={} ==========", id, e.getMessage(), e);
                e.printStackTrace(); // 打印完整堆栈
                // 即使更新失败，也返回问题信息
            }
            
            response.put("success", true);
            response.put("message", "获取问题详情成功");
            response.put("data", convertToMap(question));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("获取问题详情失败: questionId={}, error={}", id, e.getMessage(), e);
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
            // 验证搜索关键词安全性
            String trimmedKeyword = keyword != null ? keyword.trim() : "";
            if (!trimmedKeyword.isEmpty()) {
                try {
                    XssSanitizer.validateSearchKeyword(trimmedKeyword);
                } catch (IllegalArgumentException e) {
                    response.put("success", false);
                    response.put("message", e.getMessage());
                    return ResponseEntity.badRequest().body(response);
                }
            }
            
            Page<QaQuestion> questionPage = qaQuestionService.searchQuestions(trimmedKeyword, page, size);
            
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
    @LogOperation(operationType = "DELETE", module = "QA", description = "删除问题")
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
     * 获取热门标签统计数据（按标签出现次数排序，返回前5名）
     * 统计的是发布时选择该标签的问题数量，而不是点击量
     */
    @GetMapping("/tag-statistics")
    public ResponseEntity<Map<String, Object>> getTagStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 获取按标签出现次数排序的标签统计（前5名）
            List<Object[]> tagStatistics = qaQuestionService.getPopularTagStatistics();
            
            // 转换为Map格式
            Map<String, Long> tagStatsMap = new HashMap<>();
            for (Object[] row : tagStatistics) {
                String tag = (String) row[0];
                Long count = ((Number) row[1]).longValue(); // 标签出现次数（问题数量）
                tagStatsMap.put(tag, count);
            }
            
            response.put("success", true);
            response.put("message", "获取热门标签统计数据成功");
            response.put("data", tagStatsMap);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取热门标签统计数据失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 获取热门标签统计数据（按标签出现次数排序，返回前5名）
     */
    @GetMapping("/popular-tags")
    public ResponseEntity<Map<String, Object>> getPopularTags() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 获取按标签出现次数排序的统计（前5名）
            List<Object[]> tagStatistics = qaQuestionService.getPopularTagStatistics();
            
            // 转换为Map格式
            Map<String, Long> tagStatsMap = new HashMap<>();
            for (Object[] row : tagStatistics) {
                String tag = (String) row[0];
                Long count = ((Number) row[1]).longValue(); // 标签出现次数（问题数量）
                tagStatsMap.put(tag, count);
            }
            
            response.put("success", true);
            response.put("message", "获取热门标签统计数据成功");
            response.put("data", tagStatsMap);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取热门标签统计数据失败: " + e.getMessage());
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

