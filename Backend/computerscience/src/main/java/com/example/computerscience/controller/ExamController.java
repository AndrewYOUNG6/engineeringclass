package com.example.computerscience.controller;

import com.example.computerscience.annotation.LogOperation;
import com.example.computerscience.entity.ExamSession;
import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.User;
import com.example.computerscience.dto.ExamPaperDTO;
import com.example.computerscience.service.ExamPaperService;
import com.example.computerscience.service.ExamService;
import com.example.computerscience.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/exam")
public class ExamController {

    @Autowired
    private ExamService examService;

    @Autowired
    private ExamPaperService examPaperService; // For listing papers if needed

    @Autowired
    private UserService userService;

    // Helper to get user
    private User getUser(String userIdStr) {
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw new RuntimeException("User not logged in");
        }
        return userService.findById(Long.parseLong(userIdStr))
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /**
     * Get available exam papers
     */
    @GetMapping("/papers")
    public Map<String, Object> getAvailablePapers(
            @RequestHeader("X-User-Id") String userIdStr) {

        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);
            List<ExamPaperDTO> dtos = examPaperService.getAccessiblePapers(user);

            response.put("success", true);
            response.put("data", dtos);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * Start a new exam session
     */
    @PostMapping("/sessions")
    @LogOperation(operationType = "CREATE", module = "EXAM", description = "开始考试")
    public Map<String, Object> createExamSession(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestBody Map<String, Long> request) {

        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);
            Long paperId = request.get("paperId");

            if (paperId == null) {
                throw new RuntimeException("Paper ID is required");
            }

            ExamSession session = examService.createExamSession(user, paperId);

            // Manually build response to include examPaper data (avoid LAZY loading issue)
            Map<String, Object> sessionData = new HashMap<>();
            sessionData.put("id", session.getId());
            sessionData.put("startTime", session.getStartTime());
            sessionData.put("status", session.getStatus());

            // Include examPaper data
            if (session.getPaper() != null) {
                Map<String, Object> paperData = new HashMap<>();
                paperData.put("id", session.getPaper().getId());
                paperData.put("title", session.getPaper().getTitle());
                paperData.put("duration", session.getPaper().getDuration());
                paperData.put("totalScore", session.getPaper().getTotalScore());
                sessionData.put("examPaper", paperData);
            }

            response.put("success", true);
            response.put("data", sessionData);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * Get exam session details
     */
    @GetMapping("/sessions/{id}")
    public Map<String, Object> getExamSession(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {

        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);
            Optional<ExamSession> sessionOpt = examService.getExamSessionById(id);

            if (sessionOpt.isPresent()) {
                ExamSession session = sessionOpt.get();
                // Security check
                if (!session.getUser().getId().equals(user.getId())) {
                    throw new RuntimeException("Unauthorized access to exam session");
                }

                // Match the structure of createExamSession to avoid serialization issues
                Map<String, Object> sessionData = new HashMap<>();
                sessionData.put("id", session.getId());
                sessionData.put("startTime", session.getStartTime());
                sessionData.put("endTime", session.getEndTime());
                sessionData.put("status", session.getStatus());
                sessionData.put("totalScore", session.getTotalScore());

                // Handle ExamPaper safely
                if (session.getPaper() != null) {
                    Map<String, Object> paperData = new HashMap<>();
                    paperData.put("id", session.getPaper().getId());
                    paperData.put("title", session.getPaper().getTitle());
                    paperData.put("duration", session.getPaper().getDuration());
                    paperData.put("totalScore", session.getPaper().getTotalScore());
                    // Add other needed paper fields
                    sessionData.put("examPaper", paperData);
                    sessionData.put("paper", paperData); // Redundant but safe for frontend compatibility
                }

                // Handle User safely (if needed by frontend, though usually not for 'get my
                // session')
                Map<String, Object> userData = new HashMap<>();
                userData.put("id", session.getUser().getId());
                userData.put("username", session.getUser().getUsername());
                userData.put("name", session.getUser().getName());
                sessionData.put("user", userData);

                response.put("success", true);
                response.put("data", sessionData);
            } else {
                response.put("success", false);
                response.put("message", "Session not found");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * Get questions for an exam session
     */
    @GetMapping("/sessions/{id}/questions")
    public Map<String, Object> getExamQuestions(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {

        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);
            // Verify session ownership
            Optional<ExamSession> sessionOpt = examService.getExamSessionById(id);
            if (!sessionOpt.isPresent() || !sessionOpt.get().getUser().getId().equals(user.getId())) {
                throw new RuntimeException("Session not found or unauthorized");
            }

            List<Question> questions = examService.getExamSessionQuestions(id);

            // Transform to map to hide sensitive info like correct answer
            List<Map<String, Object>> safeQuestions = new ArrayList<>();
            for (Question q : questions) {
                Map<String, Object> qMap = new HashMap<>();
                qMap.put("id", q.getId());
                qMap.put("content", q.getContent());
                qMap.put("questionType", q.getQuestionType());
                qMap.put("options", q.getOptions());
                qMap.put("difficultyLevel", q.getDifficultyLevel());
                qMap.put("score", q.getScore());
                // Do NOT include correctAnswer or explanation
                safeQuestions.add(qMap);
            }

            response.put("success", true);
            response.put("data", safeQuestions);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * Submit an answer
     */
    @PostMapping("/sessions/{id}/answer")
    public Map<String, Object> submitAnswer(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        Map<String, Object> response = new HashMap<>();
        try {
            getUser(userIdStr);

            Object qIdObj = request.get("questionId");
            if (qIdObj == null)
                throw new RuntimeException("questionId required");
            Long questionId = Long.valueOf(qIdObj.toString());

            // Support both "answer" (from frontend) and "userAnswer" field names
            String userAnswer = (String) request.get("answer");
            if (userAnswer == null) {
                userAnswer = (String) request.get("userAnswer");
            }
            Integer timeSpent = request.get("timeSpent") != null ? Integer.valueOf(request.get("timeSpent").toString())
                    : 0;

            examService.submitAnswer(id, questionId, userAnswer, timeSpent, null);

            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * Finish exam and return complete result
     */
    @PostMapping("/sessions/{id}/submit")
    @LogOperation(operationType = "UPDATE", module = "EXAM", description = "提交试卷")
    public Map<String, Object> finishExam(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {

        Map<String, Object> response = new HashMap<>();
        try {
            getUser(userIdStr);
            // Finish the exam (updates status and calculates scores)
            examService.finishExam(id);

            // Get complete result with statistics
            Map<String, Object> result = examService.getExamResult(id);
            // Note: getExamResult already includes totalScore, objectiveScore,
            // subjectiveScore

            response.put("success", true);
            response.put("data", result);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * Get exam result
     */
    @GetMapping("/sessions/{id}/result")
    public Map<String, Object> getExamResult(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {

        Map<String, Object> response = new HashMap<>();
        try {
            getUser(userIdStr);

            Map<String, Object> result = examService.getExamResult(id);
            response.put("success", true);
            response.put("data", result);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * Get exam history for current user
     */
    @GetMapping("/history")
    public Map<String, Object> getExamHistory(@RequestHeader("X-User-Id") String userIdStr) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);
            List<ExamSession> history = examService.getExamHistory(user);

            response.put("success", true);
            response.put("data", history);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * Get user exam stats
     */
    @GetMapping("/stats")
    public Map<String, Object> getUserExamStats(
            @RequestHeader("X-User-Id") String userIdStr) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);
            Map<String, Object> stats = examService.getUserExamStats(user);
            response.put("success", true);
            response.put("data", stats);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * Create random exam session
     */
    @PostMapping("/random")
    public Map<String, Object> createRandomExamSession(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestBody Map<String, String> request) {

        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);
            String subject = request.get("subject");

            if (subject == null || subject.isEmpty()) {
                throw new RuntimeException("Subject is required");
            }

            ExamSession session = examService.createRandomExamSession(user, subject);
            response.put("success", true);
            response.put("data", session);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * Score subjective question (Self-grading)
     */
    @PostMapping("/sessions/{id}/score-subjective")
    public Map<String, Object> scoreSubjectiveQuestion(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        Map<String, Object> response = new HashMap<>();
        try {
            getUser(userIdStr);
            
            Object questionIdObj = request.get("questionId");
            Object scoreObj = request.get("score");
            
            if (questionIdObj == null) {
                throw new RuntimeException("questionId 不能为空");
            }
            if (scoreObj == null) {
                throw new RuntimeException("score 不能为空");
            }
            
            Long questionId = Long.valueOf(questionIdObj.toString());
            Integer score = Integer.valueOf(scoreObj.toString());

            examService.scoreSubjectiveQuestion(id, questionId, score);
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * Get exam paper stats (for Teacher)
     */
    @GetMapping("/papers/{paperId}/stats")
    public Map<String, Object> getPaperStats(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long paperId) {

        Map<String, Object> response = new HashMap<>();
        try {
            // Permission check: Admin or Teacher
            User user = getUser(userIdStr);
            if (user.getRole() != com.example.computerscience.entity.UserRole.ADMIN &&
                    user.getRole() != com.example.computerscience.entity.UserRole.TEACHER) {
                throw new RuntimeException("Unauthorized");
            }

            Map<String, Object> stats = examService.getPaperStats(paperId);
            response.put("success", true);
            response.put("data", stats);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * Get study time statistics for current user
     */
    @GetMapping("/study-time-stats")
    public Map<String, Object> getStudyTimeStats(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestParam(required = false, defaultValue = "7") Integer days) {

        Map<String, Object> response = new HashMap<>();
        try {
            User user = getUser(userIdStr);
            Map<String, Object> stats = examService.getStudyTimeStats(user, days);
            response.put("success", true);
            response.put("data", stats);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }
}
