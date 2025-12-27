package com.example.computerscience.service.impl;

import com.example.computerscience.entity.Resource;
import com.example.computerscience.entity.ResourceComment;
import com.example.computerscience.entity.ResourceCommentLike;
import com.example.computerscience.entity.ResourceCommentReply;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.ResourceCommentLikeRepository;
import com.example.computerscience.repository.ResourceCommentReplyRepository;
import com.example.computerscience.repository.ResourceCommentRepository;
import com.example.computerscience.repository.ResourceRepository;
import com.example.computerscience.repository.UserRepository;
import com.example.computerscience.service.KeywordFilterService;
import com.example.computerscience.service.ResourceCommentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 资源评论服务实现类
 */
@Service
@Transactional
public class ResourceCommentServiceImpl implements ResourceCommentService {
    
    private static final Logger logger = LoggerFactory.getLogger(ResourceCommentServiceImpl.class);
    
    @Autowired
    private ResourceCommentRepository commentRepository;
    
    @Autowired
    private ResourceCommentReplyRepository replyRepository;
    
    @Autowired
    private ResourceCommentLikeRepository likeRepository;
    
    @Autowired
    private ResourceRepository resourceRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private KeywordFilterService keywordFilterService;
    
    @Autowired
    private com.example.computerscience.service.NotificationTriggerService notificationTriggerService;
    
    @Override
    public Page<Map<String, Object>> getCommentsByResourceId(Long resourceId, Pageable pageable, Long userId) {
        Page<ResourceComment> commentPage = commentRepository.findByResourceIdOrderByPinnedAndTime(resourceId, pageable);
        
        List<Map<String, Object>> commentMaps = commentPage.getContent().stream()
                .map(comment -> convertCommentToMap(comment, userId))
                .collect(Collectors.toList());
        
        return new PageImpl<>(commentMaps, pageable, commentPage.getTotalElements());
    }
    
    @Override
    public List<Map<String, Object>> getCommentsByResourceId(Long resourceId, Long userId) {
        List<ResourceComment> comments = commentRepository.findByResourceIdOrderByPinnedAndTime(resourceId);
        return comments.stream()
                .map(comment -> convertCommentToMap(comment, userId))
                .collect(Collectors.toList());
    }
    
    @Override
    public ResourceComment createComment(Long resourceId, Long userId, String content) {
        // 验证资源是否存在
        Optional<Resource> resourceOpt = resourceRepository.findById(resourceId);
        if (!resourceOpt.isPresent()) {
            throw new RuntimeException("资源不存在");
        }
        
        // 验证用户是否存在
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            throw new RuntimeException("用户不存在");
        }
        
        // 违禁词检查
        List<String> foundKeywords = keywordFilterService.findForbiddenKeywords(content);
        if (!foundKeywords.isEmpty()) {
            logger.warn("评论包含违禁词: userId={}, resourceId={}, keywords={}", userId, resourceId, foundKeywords);
            throw new RuntimeException("评论内容包含敏感词，无法发布。违禁词: " + String.join(", ", foundKeywords));
        }
        
        // XSS过滤：移除危险脚本但保留安全的HTML标签
        String sanitizedContent = sanitizeHtmlContent(content);
        if (sanitizedContent == null || sanitizedContent.trim().isEmpty()) {
            throw new RuntimeException("评论内容不能为空");
        }
        
        // 创建评论
        ResourceComment comment = new ResourceComment();
        comment.setResource(resourceOpt.get());
        comment.setUser(userOpt.get());
        comment.setContent(sanitizedContent);
        
        ResourceComment savedComment = commentRepository.save(comment);
        
        return savedComment;
    }
    
    @Override
    public boolean deleteComment(Long commentId, Long userId, String userRole, Long resourceCreatorId) {
        Optional<ResourceComment> commentOpt = commentRepository.findById(commentId);
        if (!commentOpt.isPresent()) {
            return false;
        }
        
        ResourceComment comment = commentOpt.get();
        
        // 如果未提供资源创建者ID，从评论中获取
        if (resourceCreatorId == null && comment.getResource() != null) {
            Resource resource = comment.getResource();
            if (resource.getCreatedBy() != null) {
                resourceCreatorId = resource.getCreatedBy().getId();
            } else {
                // 使用getCreatedById方法获取
                resourceCreatorId = resource.getCreatedById();
            }
        }
        
        // 权限验证：评论作者可以删除自己的评论，或资源发布者可以删除任意评论
        boolean canDelete = comment.getUser().getId().equals(userId) ||
                           (resourceCreatorId != null && resourceCreatorId.equals(userId));
        
        if (!canDelete) {
            throw new RuntimeException("没有权限删除此评论");
        }
        
        // 先删除该评论的所有点赞记录
        likeRepository.deleteByCommentId(commentId);
        
        // 获取该评论的所有回复，删除每个回复的点赞记录
        List<ResourceCommentReply> replies = replyRepository.findByCommentIdOrderByCreatedAtAsc(commentId);
        for (ResourceCommentReply reply : replies) {
            likeRepository.deleteByReplyId(reply.getId());
        }
        
        // 获取评论用户ID、评论ID和资源ID（用于发送删除通知，必须在删除前获取）
        Long commentUserId = comment.getUser().getId();
        Long savedCommentId = comment.getId(); // 在删除前保存评论ID
        Long resourceId = comment.getResource().getId(); // 获取资源ID
        
        // 删除评论（级联删除会自动删除所有回复）
        commentRepository.deleteById(commentId);
        
        // 如果是管理员或资源发布者删除的（不是评论作者自己删除），发送删除通知
        if (!commentUserId.equals(userId)) {
            notificationTriggerService.triggerCommentDeleteNotification(savedCommentId, commentUserId, resourceId);
        }
        
        logger.info("删除评论成功: commentId={}, userId={}, 同时删除了 {} 条回复", commentId, userId, replies.size());
        return true;
    }
    
    @Override
    public Map<String, Object> toggleLikeComment(Long commentId, Long userId) {
        Optional<ResourceComment> commentOpt = commentRepository.findById(commentId);
        if (!commentOpt.isPresent()) {
            throw new RuntimeException("评论不存在");
        }
        
        ResourceComment comment = commentOpt.get();
        Optional<ResourceCommentLike> likeOpt = likeRepository.findByCommentAndUserId(comment, userId);
        
        Map<String, Object> result = new HashMap<>();
        
        if (likeOpt.isPresent()) {
            // 取消点赞
            likeRepository.delete(likeOpt.get());
            commentRepository.decrementLikeCount(commentId);
            comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
            result.put("isLiked", false);
        } else {
            // 点赞
            Optional<User> userOpt = userRepository.findById(userId);
            if (!userOpt.isPresent()) {
                throw new RuntimeException("用户不存在");
            }
            
            ResourceCommentLike like = new ResourceCommentLike();
            like.setComment(comment);
            like.setUser(userOpt.get());
            likeRepository.save(like);
            commentRepository.incrementLikeCount(commentId);
            comment.setLikeCount(comment.getLikeCount() + 1);
            result.put("isLiked", true);
            
            // 触发评论点赞通知
            notificationTriggerService.triggerCommentLikeNotification(commentId, userId);
        }
        
        result.put("likeCount", comment.getLikeCount());
        return result;
    }
    
    @Override
    public ResourceCommentReply createReply(Long commentId, Long userId, String content) {
        // 验证评论是否存在
        Optional<ResourceComment> commentOpt = commentRepository.findById(commentId);
        if (!commentOpt.isPresent()) {
            throw new RuntimeException("评论不存在");
        }
        
        // 验证用户是否存在
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            throw new RuntimeException("用户不存在");
        }
        
        // 违禁词检查
        List<String> foundKeywords = keywordFilterService.findForbiddenKeywords(content);
        if (!foundKeywords.isEmpty()) {
            logger.warn("回复包含违禁词: userId={}, commentId={}, keywords={}", userId, commentId, foundKeywords);
            throw new RuntimeException("回复内容包含敏感词，无法发布。违禁词: " + String.join(", ", foundKeywords));
        }
        
        // XSS过滤：移除危险脚本但保留安全的HTML标签
        String sanitizedContent = sanitizeHtmlContent(content);
        if (sanitizedContent == null || sanitizedContent.trim().isEmpty()) {
            throw new RuntimeException("回复内容不能为空");
        }
        
        // 创建回复
        ResourceCommentReply reply = new ResourceCommentReply();
        reply.setComment(commentOpt.get());
        reply.setUser(userOpt.get());
        reply.setContent(sanitizedContent);
        
        ResourceCommentReply savedReply = replyRepository.save(reply);
        
        // 触发评论回复通知
        notificationTriggerService.triggerCommentReplyNotification(commentId, savedReply.getId(), userId);
        
        return savedReply;
    }
    
    @Override
    public boolean deleteReply(Long replyId, Long userId, Long resourceCreatorId) {
        Optional<ResourceCommentReply> replyOpt = replyRepository.findById(replyId);
        if (!replyOpt.isPresent()) {
            return false;
        }
        
        ResourceCommentReply reply = replyOpt.get();
        
        // 如果未提供资源创建者ID，从回复关联的评论中获取资源信息
        if (resourceCreatorId == null && reply.getComment() != null) {
            ResourceComment comment = reply.getComment();
            if (comment.getResource() != null) {
                Resource resource = comment.getResource();
                if (resource.getCreatedBy() != null) {
                    resourceCreatorId = resource.getCreatedBy().getId();
                } else {
                    // 使用getCreatedById方法获取
                    resourceCreatorId = resource.getCreatedById();
                }
            }
        }
        
        // 权限验证：回复作者可以删除自己的回复，或资源发布者可以删除任意回复
        boolean canDelete = reply.getUser().getId().equals(userId) ||
                           (resourceCreatorId != null && resourceCreatorId.equals(userId));
        
        if (!canDelete) {
            throw new RuntimeException("没有权限删除此回复");
        }
        
        // 获取回复用户ID、回复ID和资源ID（用于发送删除通知，必须在删除前获取）
        Long replyUserId = reply.getUser().getId();
        Long savedReplyId = reply.getId(); // 在删除前保存回复ID
        Long resourceId = null;
        if (reply.getComment() != null && reply.getComment().getResource() != null) {
            resourceId = reply.getComment().getResource().getId(); // 获取资源ID
        }
        
        // 先删除该回复的所有点赞记录
        likeRepository.deleteByReplyId(replyId);
        
        // 删除回复
        replyRepository.deleteById(replyId);
        
        // 如果是资源发布者删除的（不是回复作者自己删除），发送删除通知
        if (!replyUserId.equals(userId) && resourceId != null) {
            try {
                notificationTriggerService.triggerReplyDeleteNotification(savedReplyId, replyUserId, resourceId);
            } catch (Exception e) {
                logger.error("触发回复删除通知失败: replyId={}, userId={}", savedReplyId, replyUserId, e);
                // 通知失败不影响删除操作，继续执行
            }
        }
        
        logger.info("删除回复成功: replyId={}, userId={}", replyId, userId);
        return true;
    }
    
    @Override
    public Map<String, Object> toggleLikeReply(Long replyId, Long userId) {
        Optional<ResourceCommentReply> replyOpt = replyRepository.findById(replyId);
        if (!replyOpt.isPresent()) {
            throw new RuntimeException("回复不存在");
        }
        
        ResourceCommentReply reply = replyOpt.get();
        Optional<ResourceCommentLike> likeOpt = likeRepository.findByReplyAndUserId(reply, userId);
        
        Map<String, Object> result = new HashMap<>();
        
        if (likeOpt.isPresent()) {
            // 取消点赞
            likeRepository.delete(likeOpt.get());
            replyRepository.decrementLikeCount(replyId);
            reply.setLikeCount(Math.max(0, reply.getLikeCount() - 1));
            result.put("isLiked", false);
        } else {
            // 点赞
            Optional<User> userOpt = userRepository.findById(userId);
            if (!userOpt.isPresent()) {
                throw new RuntimeException("用户不存在");
            }
            
            ResourceCommentLike like = new ResourceCommentLike();
            like.setReply(reply);
            like.setUser(userOpt.get());
            likeRepository.save(like);
            replyRepository.incrementLikeCount(replyId);
            reply.setLikeCount(reply.getLikeCount() + 1);
            result.put("isLiked", true);
            
            // 触发回复点赞通知
            try {
                notificationTriggerService.triggerReplyLikeNotification(replyId, userId);
            } catch (Exception e) {
                logger.error("触发回复点赞通知失败: replyId={}, userId={}", replyId, userId, e);
                // 通知失败不影响点赞操作，继续执行
            }
        }
        
        result.put("likeCount", reply.getLikeCount());
        return result;
    }
    
    @Override
    public boolean pinComment(Long commentId, Long userId, Long resourceCreatorId) {
        // 获取评论以获取资源信息
        Optional<ResourceComment> commentOpt = commentRepository.findById(commentId);
        if (!commentOpt.isPresent()) {
            throw new RuntimeException("评论不存在");
        }
        
        ResourceComment comment = commentOpt.get();
        
        // 如果未提供资源创建者ID，从评论中获取
        if (resourceCreatorId == null && comment.getResource() != null) {
            Resource resource = comment.getResource();
            if (resource.getCreatedBy() != null) {
                resourceCreatorId = resource.getCreatedBy().getId();
            } else {
                // 使用getCreatedById方法获取
                resourceCreatorId = resource.getCreatedById();
            }
        }
        
        // 权限验证：只有资源发布者可以置顶
        if (resourceCreatorId == null || !resourceCreatorId.equals(userId)) {
            throw new RuntimeException("只有资源发布者可以置顶评论");
        }
        
        int updated = commentRepository.pinComment(commentId);
        return updated > 0;
    }
    
    @Override
    public boolean unpinComment(Long commentId, Long userId, Long resourceCreatorId) {
        // 获取评论以获取资源信息
        Optional<ResourceComment> commentOpt = commentRepository.findById(commentId);
        if (!commentOpt.isPresent()) {
            throw new RuntimeException("评论不存在");
        }
        
        ResourceComment comment = commentOpt.get();
        
        // 如果未提供资源创建者ID，从评论中获取
        if (resourceCreatorId == null && comment.getResource() != null) {
            Resource resource = comment.getResource();
            if (resource.getCreatedBy() != null) {
                resourceCreatorId = resource.getCreatedBy().getId();
            } else {
                // 使用getCreatedById方法获取
                resourceCreatorId = resource.getCreatedById();
            }
        }
        
        // 权限验证：只有资源发布者可以取消置顶
        if (resourceCreatorId == null || !resourceCreatorId.equals(userId)) {
            throw new RuntimeException("只有资源发布者可以取消置顶评论");
        }
        
        int updated = commentRepository.unpinComment(commentId);
        return updated > 0;
    }
    
    /**
     * 将评论实体转换为Map（包含回复和点赞状态）
     */
    private Map<String, Object> convertCommentToMap(ResourceComment comment, Long userId) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", comment.getId());
        map.put("content", comment.getContent());
        map.put("likeCount", comment.getLikeCount() != null ? comment.getLikeCount() : 0);
        map.put("isPinned", comment.getIsPinned() != null ? comment.getIsPinned() : false);
        map.put("createdAt", comment.getCreatedAt());
        
        // 用户信息
        if (comment.getUser() != null) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", comment.getUser().getId());
            userMap.put("name", comment.getUser().getName());
            userMap.put("username", comment.getUser().getUsername());
            userMap.put("avatar", comment.getUser().getAvatar());
            map.put("user", userMap);
        }
        
        // 点赞状态
        boolean isLiked = false;
        if (userId != null && comment.getUser() != null) {
            isLiked = likeRepository.existsByCommentIdAndUserId(comment.getId(), userId);
        }
        map.put("isLiked", isLiked);
        
        // 回复列表（重新加载以确保懒加载数据正确获取）
        List<ResourceCommentReply> replies = replyRepository.findByCommentIdOrderByCreatedAtAsc(comment.getId());
        List<Map<String, Object>> replyMaps = replies.stream()
                .map(reply -> convertReplyToMap(reply, userId))
                .collect(Collectors.toList());
        map.put("replies", replyMaps);
        
        return map;
    }
    
    /**
     * 清理HTML内容：移除危险脚本但保留安全的HTML标签
     * 允许的标签：p, br, strong, em, u, h1-h6, ul, ol, li, blockquote, code, pre, img, a
     * 移除：script, iframe, object, embed, on*事件处理器等
     */
    private String sanitizeHtmlContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            return content;
        }
        
        String sanitized = content;
        
        // 移除script标签及其内容
        sanitized = Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL)
                .matcher(sanitized).replaceAll("");
        
        // 移除iframe标签
        sanitized = Pattern.compile("<iframe[^>]*>.*?</iframe>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL)
                .matcher(sanitized).replaceAll("");
        
        // 移除object和embed标签
        sanitized = Pattern.compile("<(object|embed)[^>]*>.*?</\\1>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL)
                .matcher(sanitized).replaceAll("");
        
        // 移除所有on*事件处理器
        sanitized = Pattern.compile("on\\w+\\s*=\\s*[\"'][^\"']*[\"']", Pattern.CASE_INSENSITIVE)
                .matcher(sanitized).replaceAll("");
        sanitized = Pattern.compile("on\\w+\\s*=\\s*[^\\s>]+", Pattern.CASE_INSENSITIVE)
                .matcher(sanitized).replaceAll("");
        
        // 移除javascript:协议
        sanitized = Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE)
                .matcher(sanitized).replaceAll("");
        
        // 移除data:协议（可能包含恶意脚本）
        sanitized = Pattern.compile("data:text/html", Pattern.CASE_INSENSITIVE)
                .matcher(sanitized).replaceAll("");
        
        // 移除style标签中的expression
        sanitized = Pattern.compile("expression\\s*\\(", Pattern.CASE_INSENSITIVE)
                .matcher(sanitized).replaceAll("");
        
        return sanitized.trim();
    }
    
    /**
     * 将回复实体转换为Map（包含点赞状态）
     */
    private Map<String, Object> convertReplyToMap(ResourceCommentReply reply, Long userId) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", reply.getId());
        map.put("content", reply.getContent());
        map.put("likeCount", reply.getLikeCount() != null ? reply.getLikeCount() : 0);
        map.put("createdAt", reply.getCreatedAt());
        
        // 用户信息
        if (reply.getUser() != null) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", reply.getUser().getId());
            userMap.put("name", reply.getUser().getName());
            userMap.put("username", reply.getUser().getUsername());
            userMap.put("avatar", reply.getUser().getAvatar());
            map.put("user", userMap);
        }
        
        // 点赞状态
        boolean isLiked = false;
        if (userId != null) {
            isLiked = likeRepository.existsByReplyIdAndUserId(reply.getId(), userId);
        }
        map.put("isLiked", isLiked);
        
        return map;
    }
}

