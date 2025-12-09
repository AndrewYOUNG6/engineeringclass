package com.example.computerscience.controller;

import com.example.computerscience.service.SelfCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 学生自主核对答案API
 */
@RestController
@RequestMapping("/api/self-check")
@CrossOrigin(origins = "*")
public class SelfCheckController {
    
    @Autowired
    private SelfCheckService selfCheckService;
    
    /**
     * 执行自主核对答案
     * POST /api/self-check/perform/{studyRecordId}
     */
    @PostMapping("/perform/{studyRecordId}")
    public ResponseEntity<?> performSelfCheck(@PathVariable Long studyRecordId) {
        try {
            SelfCheckService.SelfCheckResult result = selfCheckService.performSelfCheck(studyRecordId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("keywords", result.getKeywords());
            response.put("keywordHits", result.getKeywordHits());
            response.put("suggestedScore", result.getSuggestedScore());
            response.put("hitCount", result.getHitCount());
            response.put("totalKeywords", result.getTotalKeywords());
            response.put("hitRate", String.format("%.1f%%", result.getHitRate() * 100));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 更新学生自评分数
     * PUT /api/self-check/score/{studyRecordId}
     */
    @PutMapping("/score/{studyRecordId}")
    public ResponseEntity<?> updateSelfScore(
            @PathVariable Long studyRecordId,
            @RequestParam Integer selfScore) {
        try {
            selfCheckService.updateSelfScore(studyRecordId, selfScore);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "自评分数已更新");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取自主核对结果
     * GET /api/self-check/result/{studyRecordId}
     */
    @GetMapping("/result/{studyRecordId}")
    public ResponseEntity<?> getSelfCheckResult(@PathVariable Long studyRecordId) {
        try {
            SelfCheckService.SelfCheckResult result = selfCheckService.getSelfCheckResult(studyRecordId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("keywordHits", result.getKeywordHits());
            response.put("suggestedScore", result.getSuggestedScore());
            response.put("hitCount", result.getHitCount());
            response.put("totalKeywords", result.getTotalKeywords());
            response.put("hitRate", String.format("%.1f%%", result.getHitRate() * 100));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 添加指导者建议
     * POST /api/self-check/instructor-suggestion
     */
    @PostMapping("/instructor-suggestion")
    public ResponseEntity<?> addInstructorSuggestion(
            @RequestParam Long studyRecordId,
            @RequestParam Integer suggestedScore,
            @RequestParam(required = false) String comment) {
        try {
            selfCheckService.addInstructorSuggestion(studyRecordId, suggestedScore, comment);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "指导者建议已添加");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}