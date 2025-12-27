package com.example.computerscience.controller;

import com.example.computerscience.entity.Resource;
import com.example.computerscience.entity.ResourceComment;
import com.example.computerscience.entity.ResourceCommentReply;
import com.example.computerscience.service.KeywordFilterService;
import com.example.computerscience.service.ResourceCommentService;
import com.example.computerscience.service.ResourceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 资源评论控制器
 */
@RestController
@RequestMapping("/api/resources")
public class ResourceCommentController {
    
    private static final Logger logger = LoggerFactory.getLogger(ResourceCommentController.class);
    
    @Autowired
    private ResourceCommentService commentService;
    
    @Autowired
    private ResourceService resourceService;
    
    @Autowired
    private KeywordFilterService keywordFilterService;
    
    /**
     * 获取资源评论列表
     * GET /api/resources/{resourceId}/comments
     */
    @GetMapping("/{resourceId}/comments")
    public ResponseEntity<Map<String, Object>> getComments(
            @PathVariable Long resourceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证资源是否存在
            Resource resource = resourceService.getResourceByIdForView(resourceId);
            if (resource == null) {
                response.put("success", false);
                response.put("message", "资源不存在");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 解析用户ID
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    // 忽略无效的用户ID
                }
            }
            
            // 构建分页参数
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"));
            
            // 获取评论列表
            Page<Map<String, Object>> commentPage = commentService.getCommentsByResourceId(resourceId, pageable, userId);
            
            response.put("success", true);
            response.put("message", "获取评论列表成功");
            response.put("data", commentPage.getContent());
            response.put("totalElements", commentPage.getTotalElements());
            response.put("totalPages", commentPage.getTotalPages());
            response.put("currentPage", page);
            response.put("pageSize", size);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取评论列表失败: resourceId={}", resourceId, e);
            response.put("success", false);
            response.put("message", "获取评论列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 发布评论
     * POST /api/resources/{resourceId}/comments
     */
    @PostMapping("/{resourceId}/comments")
    public ResponseEntity<Map<String, Object>> createComment(
            @PathVariable Long resourceId,
            @RequestBody Map<String, Object> request,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证用户ID
            if (userIdStr == null || userIdStr.isEmpty()) {
                response.put("success", false);
                response.put("message", "请先登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            Long userId = Long.parseLong(userIdStr);
            String content = (String) request.get("content");
            
            if (content == null || content.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "评论内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 违禁词检查
            List<String> foundKeywords = keywordFilterService.findForbiddenKeywords(content);
            if (!foundKeywords.isEmpty()) {
                response.put("success", false);
                response.put("message", "评论内容包含敏感词，无法发布");
                response.put("forbiddenKeywords", foundKeywords);
                logger.warn("评论包含违禁词: userId={}, resourceId={}, keywords={}", userId, resourceId, foundKeywords);
                return ResponseEntity.badRequest().body(response);
            }
            
            // 创建评论
            ResourceComment comment = commentService.createComment(resourceId, userId, content);
            
            response.put("success", true);
            response.put("message", "发布评论成功");
            response.put("data", comment);
            
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "无效的用户ID");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("发布评论失败: resourceId={}", resourceId, e);
            response.put("success", false);
            response.put("message", "发布评论失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 点赞/取消点赞评论
     * POST /api/resources/comments/{commentId}/like
     */
    @PostMapping("/comments/{commentId}/like")
    public ResponseEntity<Map<String, Object>> toggleLikeComment(
            @PathVariable Long commentId,
            @RequestBody Map<String, Object> request,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证用户ID
            if (userIdStr == null || userIdStr.isEmpty()) {
                response.put("success", false);
                response.put("message", "请先登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            Long userId = Long.parseLong(userIdStr);
            
            // 切换点赞状态
            Map<String, Object> result = commentService.toggleLikeComment(commentId, userId);
            
            response.put("success", true);
            response.put("message", "操作成功");
            response.put("data", result);
            
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "无效的用户ID");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("点赞评论失败: commentId={}", commentId, e);
            response.put("success", false);
            response.put("message", "操作失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 回复评论
     * POST /api/resources/comments/{commentId}/replies
     */
    @PostMapping("/comments/{commentId}/replies")
    public ResponseEntity<Map<String, Object>> createReply(
            @PathVariable Long commentId,
            @RequestBody Map<String, Object> request,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证用户ID
            if (userIdStr == null || userIdStr.isEmpty()) {
                response.put("success", false);
                response.put("message", "请先登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            Long userId = Long.parseLong(userIdStr);
            String content = (String) request.get("content");
            
            if (content == null || content.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "回复内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 违禁词检查
            List<String> foundKeywords = keywordFilterService.findForbiddenKeywords(content);
            if (!foundKeywords.isEmpty()) {
                response.put("success", false);
                response.put("message", "回复内容包含敏感词，无法发布");
                response.put("forbiddenKeywords", foundKeywords);
                logger.warn("回复包含违禁词: userId={}, commentId={}, keywords={}", userId, commentId, foundKeywords);
                return ResponseEntity.badRequest().body(response);
            }
            
            // 创建回复
            ResourceCommentReply reply = commentService.createReply(commentId, userId, content);
            
            response.put("success", true);
            response.put("message", "回复成功");
            response.put("data", reply);
            
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "无效的用户ID");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("回复评论失败: commentId={}", commentId, e);
            response.put("success", false);
            response.put("message", "回复失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 点赞/取消点赞回复
     * POST /api/resources/replies/{replyId}/like
     */
    @PostMapping("/replies/{replyId}/like")
    public ResponseEntity<Map<String, Object>> toggleLikeReply(
            @PathVariable Long replyId,
            @RequestBody Map<String, Object> request,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证用户ID
            if (userIdStr == null || userIdStr.isEmpty()) {
                response.put("success", false);
                response.put("message", "请先登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            Long userId = Long.parseLong(userIdStr);
            
            // 切换点赞状态
            Map<String, Object> result = commentService.toggleLikeReply(replyId, userId);
            
            response.put("success", true);
            response.put("message", "操作成功");
            response.put("data", result);
            
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "无效的用户ID");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("点赞回复失败: replyId={}", replyId, e);
            response.put("success", false);
            response.put("message", "操作失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 删除评论
     * DELETE /api/resources/comments/{commentId}
     */
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Map<String, Object>> deleteComment(
            @PathVariable Long commentId,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证用户ID
            if (userIdStr == null || userIdStr.isEmpty()) {
                response.put("success", false);
                response.put("message", "请先登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            Long userId = Long.parseLong(userIdStr);
            
            // 删除评论（在Service中自动获取资源创建者ID）
            boolean deleted = commentService.deleteComment(commentId, userId, userRole, null);
            
            if (deleted) {
                response.put("success", true);
                response.put("message", "删除评论成功");
            } else {
                response.put("success", false);
                response.put("message", "评论不存在或删除失败");
            }
            
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "无效的用户ID");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("删除评论失败: commentId={}", commentId, e);
            response.put("success", false);
            response.put("message", "删除评论失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 删除回复
     * DELETE /api/resources/replies/{replyId}
     */
    @DeleteMapping("/replies/{replyId}")
    public ResponseEntity<Map<String, Object>> deleteReply(
            @PathVariable Long replyId,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证用户ID
            if (userIdStr == null || userIdStr.isEmpty()) {
                response.put("success", false);
                response.put("message", "请先登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            Long userId = Long.parseLong(userIdStr);
            
            // 删除回复（在Service中自动获取资源创建者ID）
            boolean deleted = commentService.deleteReply(replyId, userId, null);
            
            if (deleted) {
                response.put("success", true);
                response.put("message", "删除回复成功");
            } else {
                response.put("success", false);
                response.put("message", "回复不存在或删除失败");
            }
            
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "无效的用户ID");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("删除回复失败: replyId={}", replyId, e);
            response.put("success", false);
            response.put("message", "删除回复失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 置顶评论
     * POST /api/resources/comments/{commentId}/pin
     */
    @PostMapping("/comments/{commentId}/pin")
    public ResponseEntity<Map<String, Object>> pinComment(
            @PathVariable Long commentId,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证用户ID
            if (userIdStr == null || userIdStr.isEmpty()) {
                response.put("success", false);
                response.put("message", "请先登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            Long userId = Long.parseLong(userIdStr);
            
            // 置顶评论（在Service中自动获取资源创建者ID）
            boolean pinned = commentService.pinComment(commentId, userId, null);
            
            if (pinned) {
                response.put("success", true);
                response.put("message", "置顶成功");
            } else {
                response.put("success", false);
                response.put("message", "置顶失败");
            }
            
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "无效的用户ID");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("置顶评论失败: commentId={}", commentId, e);
            response.put("success", false);
            response.put("message", "置顶失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 取消置顶评论
     * POST /api/resources/comments/{commentId}/unpin
     */
    @PostMapping("/comments/{commentId}/unpin")
    public ResponseEntity<Map<String, Object>> unpinComment(
            @PathVariable Long commentId,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证用户ID
            if (userIdStr == null || userIdStr.isEmpty()) {
                response.put("success", false);
                response.put("message", "请先登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            Long userId = Long.parseLong(userIdStr);
            
            // 取消置顶（在Service中自动获取资源创建者ID）
            boolean unpinned = commentService.unpinComment(commentId, userId, null);
            
            if (unpinned) {
                response.put("success", true);
                response.put("message", "取消置顶成功");
            } else {
                response.put("success", false);
                response.put("message", "取消置顶失败");
            }
            
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "无效的用户ID");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("取消置顶评论失败: commentId={}", commentId, e);
            response.put("success", false);
            response.put("message", "取消置顶失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}

