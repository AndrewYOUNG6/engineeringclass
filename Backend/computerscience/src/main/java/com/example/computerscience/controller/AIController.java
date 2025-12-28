package com.example.computerscience.controller;

import com.example.computerscience.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    @Autowired
    private AIService aiService;

    @PostMapping("/analyze")
    public ResponseEntity<Map<String, Object>> analyze(@RequestBody Map<String, String> request) {
        String questionContent = request.get("questionContent");
        String options = request.get("options");
        String userAnswer = request.get("userAnswer");
        String correctAnswer = request.get("correctAnswer");

        if (questionContent == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Missing required parameters: questionContent");
            return ResponseEntity.badRequest().body(error);
        }

        String analysis = aiService.analyzeQuestion(questionContent, options, userAnswer, correctAnswer);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", analysis);

        return ResponseEntity.ok(response);
    }
}
