package com.example.computerscience.controller;

import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.User;
import com.example.computerscience.service.QuestionService;
import com.example.computerscience.service.UserService;
import com.example.computerscience.log.LogUtils;
import com.example.computerscience.util.XssSanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import javax.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.List;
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
        if (request == null)
            return "unknown";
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
    public ResponseEntity<Map<String, Object>> listQuestions(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {

        Map<String, Object> response = new HashMap<>();

        try {
            // 验证分页参数
            if (page < 0) {
                response.put("success", false);
                response.put("message", "页码不能为负数，页码必须大于等于0");
                return ResponseEntity.badRequest().body(response);
            }

            if (size <= 0) {
                response.put("success", false);
                response.put("message", "每页大小必须大于0");
                return ResponseEntity.badRequest().body(response);
            }

            if (size > 100) {
                response.put("success", false);
                response.put("message", "每页大小不能超过100");
                return ResponseEntity.badRequest().body(response);
            }

            // 验证用户认证和权限
            if (userIdStr == null || userIdStr.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "请先登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            // 执行查询
            Page<Question> questionPage;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String trimmedKeyword = keyword.trim();

                // 验证搜索关键词安全性
                try {
                    XssSanitizer.validateSearchKeyword(trimmedKeyword);
                } catch (IllegalArgumentException e) {
                    response.put("success", false);
                    response.put("message", e.getMessage());
                    return ResponseEntity.badRequest().body(response);
                }

                questionPage = questionService.searchQuestions(trimmedKeyword, PageRequest.of(page, size));
            } else {
                questionPage = questionService.getAllQuestions(PageRequest.of(page, size));
            }

            response.put("success", true);
            response.put("content", questionPage.getContent());
            response.put("totalPages", questionPage.getTotalPages());
            response.put("totalElements", questionPage.getTotalElements());
            response.put("currentPage", page);
            response.put("pageSize", size);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // 处理业务异常（用户未登录、权限不足等）
            logger.error("获取题目列表失败", e);
            response.put("success", false);
            response.put("message", e.getMessage());

            if (e.getMessage() != null
                    && (e.getMessage().contains("not logged in") || e.getMessage().contains("not found"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            } else if (e.getMessage() != null && e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            // 处理系统异常
            logger.error("获取题目列表异常", e);
            response.put("success", false);
            response.put("message", "获取题目列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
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
    public ResponseEntity<Map<String, Object>> createQuestion(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @RequestBody Question question,
            HttpServletRequest request) {
        String clientIp = getClientIpAddress(request);
        Map<String, Object> response = new HashMap<>();

        // 检查认证
        if (userIdStr == null || userIdStr.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "请先登录");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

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
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            LogUtils.error(logger, "创建题目失败: userId={}, ip={}", userIdStr, clientIp, e);
            response.put("success", false);
            response.put("message", e.getMessage());

            if (e.getMessage() != null
                    && (e.getMessage().contains("not logged in") || e.getMessage().contains("not found"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            } else if (e.getMessage() != null && e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (Exception e) {
            LogUtils.error(logger, "创建题目异常: userId={}, ip={}", userIdStr, clientIp, e);
            response.put("success", false);
            response.put("message", "创建题目失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateQuestion(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @PathVariable Long id,
            @RequestBody Question question) {
        Map<String, Object> response = new HashMap<>();

        // 检查认证
        if (userIdStr == null || userIdStr.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "请先登录");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            Question updated = questionService.updateQuestion(question, id);
            response.put("success", true);
            response.put("data", updated);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());

            if (e.getMessage() != null
                    && (e.getMessage().contains("not logged in") || e.getMessage().contains("not found"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            } else if (e.getMessage() != null && e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新题目失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteQuestion(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        // 检查认证
        if (userIdStr == null || userIdStr.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "请先登录");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            questionService.deleteQuestion(id);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());

            if (e.getMessage() != null
                    && (e.getMessage().contains("not logged in") || e.getMessage().contains("not found"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            } else if (e.getMessage() != null && e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除题目失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取随机题目 (用于首页每日挑战)
     */
    @GetMapping("/random")
    public ResponseEntity<Map<String, Object>> getRandomQuestion() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Question> questions = questionService.getRandomQuestions(1);
            if (questions != null && !questions.isEmpty()) {
                response.put("success", true);
                response.put("data", questions.get(0));
            } else {
                response.put("success", false);
                response.put("message", "暂无题目");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取随机题目失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 复制题目（用于编辑而不影响历史记录）
     */
    @PostMapping("/{id}/duplicate")
    public ResponseEntity<Map<String, Object>> duplicateQuestion(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @PathVariable Long id,
            HttpServletRequest request) {
        String clientIp = getClientIpAddress(request);
        Map<String, Object> response = new HashMap<>();

        // 检查认证
        if (userIdStr == null || userIdStr.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "请先登录");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            LogUtils.info(logger, "复制题目: questionId={}, userId={}, ip={}",
                    id, user.getId(), clientIp);

            Question duplicated = questionService.duplicateQuestion(id, user);

            LogUtils.info(logger, "题目复制成功: originalId={}, newId={}, userId={}, ip={}",
                    id, duplicated.getId(), user.getId(), clientIp);

            response.put("success", true);
            response.put("data", duplicated);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            LogUtils.error(logger, "复制题目失败: questionId={}, userId={}, ip={}", id, userIdStr, clientIp, e);
            response.put("success", false);
            response.put("message", e.getMessage());

            if (e.getMessage() != null
                    && (e.getMessage().contains("not logged in") || e.getMessage().contains("not found"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            } else if (e.getMessage() != null && e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (Exception e) {
            LogUtils.error(logger, "复制题目异常: questionId={}, userId={}, ip={}", id, userIdStr, clientIp, e);
            response.put("success", false);
            response.put("message", "复制题目失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
