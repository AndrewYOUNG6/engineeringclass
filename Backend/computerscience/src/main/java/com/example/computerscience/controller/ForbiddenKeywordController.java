package com.example.computerscience.controller;

import com.example.computerscience.entity.ForbiddenKeyword;
import com.example.computerscience.repository.ForbiddenKeywordRepository;
import com.example.computerscience.service.KeywordFilterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 禁用关键词管理控制器
 * 用于管理禁用关键词列表
 */
@RestController
@RequestMapping("/api/keywords")
public class ForbiddenKeywordController {
    
    @Autowired
    private ForbiddenKeywordRepository forbiddenKeywordRepository;
    
    @Autowired
    private KeywordFilterService keywordFilterService;
    
    /**
     * 获取所有关键词（包括禁用的）
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllKeywords() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<ForbiddenKeyword> keywords = forbiddenKeywordRepository.findAll();
            response.put("success", true);
            response.put("data", keywords);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取关键词列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 获取所有启用的关键词（仅关键词字符串列表，用于前端验证）
     */
    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> getActiveKeywords() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<String> keywords = keywordFilterService.getAllActiveKeywords();
            response.put("success", true);
            response.put("data", keywords);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取关键词列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 添加关键词
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> addKeyword(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String keyword = (String) request.get("keyword");
            String description = (String) request.get("description");
            Boolean isActive = request.get("isActive") != null ? 
                Boolean.parseBoolean(request.get("isActive").toString()) : true;
            
            if (keyword == null || keyword.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "关键词不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 检查关键词是否已存在
            if (forbiddenKeywordRepository.existsByKeywordIgnoreCase(keyword.trim())) {
                response.put("success", false);
                response.put("message", "关键词已存在");
                return ResponseEntity.badRequest().body(response);
            }
            
            ForbiddenKeyword forbiddenKeyword = new ForbiddenKeyword();
            forbiddenKeyword.setKeyword(keyword.trim());
            forbiddenKeyword.setDescription(description);
            forbiddenKeyword.setIsActive(isActive);
            
            ForbiddenKeyword saved = forbiddenKeywordRepository.save(forbiddenKeyword);
            
            // 刷新缓存
            keywordFilterService.refreshKeywords();
            
            response.put("success", true);
            response.put("message", "关键词添加成功");
            response.put("data", saved);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "添加关键词失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 更新关键词
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateKeyword(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Optional<ForbiddenKeyword> keywordOpt = forbiddenKeywordRepository.findById(id);
            if (!keywordOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "关键词不存在");
                return ResponseEntity.notFound().build();
            }
            
            ForbiddenKeyword keyword = keywordOpt.get();
            
            if (request.containsKey("keyword")) {
                String newKeyword = (String) request.get("keyword");
                if (newKeyword != null && !newKeyword.trim().isEmpty()) {
                    // 检查新关键词是否与其他关键词重复
                    ForbiddenKeyword existing = forbiddenKeywordRepository.findByKeywordIgnoreCase(newKeyword.trim());
                    if (existing != null && !existing.getId().equals(id)) {
                        response.put("success", false);
                        response.put("message", "关键词已存在");
                        return ResponseEntity.badRequest().body(response);
                    }
                    keyword.setKeyword(newKeyword.trim());
                }
            }
            
            if (request.containsKey("description")) {
                keyword.setDescription((String) request.get("description"));
            }
            
            if (request.containsKey("isActive")) {
                keyword.setIsActive(Boolean.parseBoolean(request.get("isActive").toString()));
            }
            
            ForbiddenKeyword updated = forbiddenKeywordRepository.save(keyword);
            
            // 刷新缓存
            keywordFilterService.refreshKeywords();
            
            response.put("success", true);
            response.put("message", "关键词更新成功");
            response.put("data", updated);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新关键词失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 删除关键词
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteKeyword(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!forbiddenKeywordRepository.existsById(id)) {
                response.put("success", false);
                response.put("message", "关键词不存在");
                return ResponseEntity.notFound().build();
            }
            
            forbiddenKeywordRepository.deleteById(id);
            
            // 刷新缓存
            keywordFilterService.refreshKeywords();
            
            response.put("success", true);
            response.put("message", "关键词删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除关键词失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}

