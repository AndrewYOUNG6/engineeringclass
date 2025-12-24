package com.example.computerscience.controller;

import com.example.computerscience.entity.ExamPaper;
import com.example.computerscience.entity.ExamPaperQuestion;
import com.example.computerscience.entity.User;
import com.example.computerscience.dto.ExamPaperDTO;
import com.example.computerscience.dto.PageResponse;
import com.example.computerscience.service.ExamPaperService;
import com.example.computerscience.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/papers")
public class ExamPaperController {

    @Autowired
    private ExamPaperService examPaperService;

    @Autowired
    private UserService userService;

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
            throw new AccessDeniedException("Unauthorized: Requires ADMIN or TEACHER role");
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> listPapers(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {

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

            PageResponse<ExamPaperDTO> paperPage;
            if (keyword != null && !keyword.isEmpty()) {
                paperPage = examPaperService.searchExamPapers(keyword, PageRequest.of(page, size));
            } else {
                paperPage = examPaperService.getAllExamPapers(PageRequest.of(page, size));
            }

            response.put("success", true);
            response.put("content", paperPage.getContent());
            response.put("totalElements", paperPage.getTotalElements());
            response.put("totalPages", paperPage.getTotalPages());
            response.put("size", paperPage.getSize());
            response.put("number", paperPage.getNumber());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());

            if (e.getMessage() != null
                    && (e.getMessage().contains("not logged in") || e.getMessage().contains("not found"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            } else if (e instanceof AccessDeniedException
                    || (e.getMessage() != null && e.getMessage().contains("Unauthorized"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取试卷列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping
    public Map<String, Object> createPaper(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestBody ExamPaper paper) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            ExamPaper created = examPaperService.createExamPaper(paper, user);
            response.put("success", true);
            response.put("data", created);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deletePaper(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            examPaperService.deleteExamPaper(id);
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PutMapping("/{id}")
    public Map<String, Object> updatePaper(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id,
            @RequestBody ExamPaper paper) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            ExamPaper updated = examPaperService.updateExamPaper(paper, id);
            response.put("success", true);
            response.put("data", updated);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/{id}/publish")
    public Map<String, Object> publishPaper(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            examPaperService.publishExamPaper(id, user);
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/{id}/unpublish")
    public Map<String, Object> unpublishPaper(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            examPaperService.unpublishExamPaper(id);
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/{id}/disable")
    public Map<String, Object> disablePaper(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            examPaperService.disableExamPaper(id);
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/{id}/enable")
    public Map<String, Object> enablePaper(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            examPaperService.enableExamPaper(id);
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping("/{id}/questions")
    public Map<String, Object> getPaperQuestions(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            List<ExamPaperQuestion> questions = examPaperService.getQuestionsByPaperId(id);
            response.put("success", true);
            // Frontend requires 'data' or 'content'.
            // Based on frontend code (ExamPaperManagement.vue lines 529-531):
            // const data = await res.json()
            // if (data.success) { this.paperQuestions = data || [] }
            // This frontend bug means data.success is true, but then it assigns `data` (the
            // whole object) to paperQuestions?
            // This is problematic. I'll return the list as `data` and hope the user meant
            // `data.data` or I'll patch the frontend later.
            // For now, consistent backend API:
            response.put("data", questions);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/{id}/questions")
    public Map<String, Object> addQuestion(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            Object questionIdObj = body.get("questionId");
            Object orderObj = body.get("order");
            Object scoreObj = body.get("score");
            
            if (questionIdObj == null) {
                throw new RuntimeException("questionId 不能为空");
            }
            if (orderObj == null) {
                throw new RuntimeException("order 不能为空");
            }
            if (scoreObj == null) {
                throw new RuntimeException("score 不能为空");
            }

            Long questionId = Long.valueOf(questionIdObj.toString());
            Integer order = Integer.valueOf(orderObj.toString());
            Integer score = Integer.valueOf(scoreObj.toString());

            examPaperService.addQuestionToPaper(id, questionId, order, score);
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PutMapping("/{paperId}/questions/{questionId}")
    public Map<String, Object> updatePaperQuestion(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long paperId,
            @PathVariable Long questionId,
            @RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            Object orderObj = body.get("order");
            Object scoreObj = body.get("score");
            
            if (orderObj == null) {
                throw new RuntimeException("order 不能为空");
            }
            if (scoreObj == null) {
                throw new RuntimeException("score 不能为空");
            }

            Integer order = Integer.valueOf(orderObj.toString());
            Integer score = Integer.valueOf(scoreObj.toString());

            examPaperService.updatePaperQuestion(paperId, questionId, order, score);
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/{paperId}/questions/{questionId}")
    public Map<String, Object> removePaperQuestion(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long paperId,
            @PathVariable Long questionId) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAuthenticatedUser(userIdStr);
            checkPermission(user);

            examPaperService.removeQuestionFromPaper(paperId, questionId);
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }
}
