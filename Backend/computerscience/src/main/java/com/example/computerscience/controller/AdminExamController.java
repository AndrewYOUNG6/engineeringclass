package com.example.computerscience.controller;

import com.example.computerscience.entity.ExamPaper;
import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.User;
import com.example.computerscience.dto.ExamPaperDTO;
import com.example.computerscience.service.ExamPaperService;
import com.example.computerscience.service.QuestionService;
import com.example.computerscience.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.computerscience.dto.PageResponse;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import org.springframework.data.domain.Pageable; // Re-add for usage
import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/admin")
public class AdminExamController {

    @Autowired
    private ExamPaperService examPaperService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private UserService userService;

    private User getAdminUser(String userIdStr) {
        if (userIdStr == null)
            throw new RuntimeException("User ID required");
        User user = userService.findById(Long.parseLong(userIdStr))
                .orElseThrow(() -> new RuntimeException("User not found"));
        // Assuming role check is done via Security or here
        return user;
    }

    // Exam Paper CRUD
    @GetMapping("/exams")
    public Map<String, Object> listExams(@RequestHeader(value = "X-User-Id", required = false) String userId,
            Pageable pageable) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (userId == null || userId.isEmpty()) {
                response.put("success", false);
                response.put("message", "用户未登录，请先登录");
                return response;
            }
            getAdminUser(userId);
            // Return all papers
            PageResponse<ExamPaperDTO> paperPage = examPaperService.getAllExamPapers(pageable);
            response.put("success", true);
            response.put("data", paperPage);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/exams")
    public Map<String, Object> createExam(@RequestHeader("X-User-Id") String userId, @RequestBody ExamPaper paper) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAdminUser(userId);
            ExamPaper created = examPaperService.createExamPaper(paper, user);
            response.put("success", true);
            response.put("data", created);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/exams/{id}/publish")
    public Map<String, Object> publishExam(@RequestHeader("X-User-Id") String userId, @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAdminUser(userId);
            ExamPaper published = examPaperService.publishExamPaper(id, user);
            response.put("success", true);
            response.put("data", published);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    // Question CRUD
    @PostMapping("/questions")
    public Map<String, Object> createQuestion(@RequestHeader("X-User-Id") String userId,
            @RequestBody Question question) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getAdminUser(userId);
            Question created = questionService.createQuestion(question, user);
            response.put("success", true);
            response.put("data", created);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    // Add question to exam
    @PostMapping("/exams/{paperId}/questions/{questionId}")
    public Map<String, Object> addQuestionToExam(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable Long paperId,
            @PathVariable Long questionId,
            @RequestBody Map<String, Integer> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            getAdminUser(userId);
            // Verify ownership/permission if needed
            Integer score = body.getOrDefault("score", 5);
            Integer order = body.getOrDefault("order", 1);
            examPaperService.addQuestionToPaper(paperId, questionId, order, score);
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }
}
