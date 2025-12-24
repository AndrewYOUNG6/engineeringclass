package com.example.computerscience.controller;

import com.example.computerscience.entity.MistakeReview;
import com.example.computerscience.entity.User;
import com.example.computerscience.service.MistakeService;
import com.example.computerscience.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mistakes")
public class MistakeController {

    @Autowired
    private MistakeService mistakeService;

    @Autowired
    private UserService userService;

    private User getUser(String userIdStr) {
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw new RuntimeException("User not logged in");
        }
        return userService.findById(Long.parseLong(userIdStr))
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("")
    public Map<String, Object> getMistakes(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestParam(required = false) String knowledgePoint,
            @RequestParam(required = false) Integer difficultyLevel) {

        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);
            List<MistakeReview> mistakes = mistakeService.getUserMistakes(user, knowledgePoint, difficultyLevel);
            response.put("success", true);
            response.put("data", mistakes);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("")
    public Map<String, Object> addMistake(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestBody Map<String, Object> request) {

        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);

            Object questionIdObj = request.get("questionId");
            if (questionIdObj == null) {
                throw new RuntimeException("questionId 不能为空");
            }
            
            Long questionId = Long.valueOf(questionIdObj.toString());
            String userAnswer = (String) request.get("userAnswer");
            Long examSessionId = request.get("examSessionId") != null
                    ? Long.valueOf(request.get("examSessionId").toString())
                    : null;

            mistakeService.addMistake(user, questionId, userAnswer, examSessionId);

            response.put("success", true);
            response.put("message", "错题添加成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping("/review-plan")
    public Map<String, Object> getReviewPlan(@RequestHeader("X-User-Id") String userIdStr) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);
            List<MistakeReview> plan = mistakeService.getDueReviews(user);
            response.put("success", true);
            response.put("data", plan);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    // Start review session (create an exam session comprising mistakes)
    @PostMapping("/review/start")
    public Map<String, Object> startReviewSession(@RequestHeader("X-User-Id") String userIdStr) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);

            // Note: startReviewSession in MistakeService returns ExamSession
            com.example.computerscience.entity.ExamSession session = mistakeService.startReviewSession(user);

            response.put("success", true);
            response.put("data", session);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PutMapping("/{id}/mastery")
    public Map<String, Object> updateMastery(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request) {

        Map<String, Object> response = new HashMap<>();
        try {
            Integer level = request.get("level");
            if (level == null)
                throw new RuntimeException("Level required");

            MistakeReview updated = mistakeService.updateMasteryLevel(id, level);
            response.put("success", true);
            response.put("data", updated);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats(@RequestHeader("X-User-Id") String userIdStr) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);
            Map<String, Object> stats = mistakeService.getMistakeStats(user);
            response.put("success", true);
            response.put("data", stats);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }
}
