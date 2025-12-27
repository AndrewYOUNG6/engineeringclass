package com.example.computerscience.service;

import com.example.computerscience.entity.ResourceComment;
import com.example.computerscience.entity.ResourceCommentReply;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

/**
 * 资源评论服务接口
 */
public interface ResourceCommentService {
    
    /**
     * 获取资源的评论列表（分页）
     * @param resourceId 资源ID
     * @param pageable 分页参数
     * @param userId 当前用户ID（用于判断是否已点赞）
     * @return 评论分页数据
     */
    Page<Map<String, Object>> getCommentsByResourceId(Long resourceId, Pageable pageable, Long userId);
    
    /**
     * 获取资源的评论列表（不分页）
     * @param resourceId 资源ID
     * @param userId 当前用户ID（用于判断是否已点赞）
     * @return 评论列表
     */
    List<Map<String, Object>> getCommentsByResourceId(Long resourceId, Long userId);
    
    /**
     * 创建评论
     * @param resourceId 资源ID
     * @param userId 用户ID
     * @param content 评论内容
     * @return 创建的评论
     */
    ResourceComment createComment(Long resourceId, Long userId, String content);
    
    /**
     * 删除评论
     * @param commentId 评论ID
     * @param userId 用户ID（用于权限验证）
     * @param userRole 用户角色（用于权限验证）
     * @param resourceCreatorId 资源发布者ID（用于权限验证）
     * @return 是否删除成功
     */
    boolean deleteComment(Long commentId, Long userId, String userRole, Long resourceCreatorId);
    
    /**
     * 点赞/取消点赞评论
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 点赞状态和点赞数
     */
    Map<String, Object> toggleLikeComment(Long commentId, Long userId);
    
    /**
     * 创建回复
     * @param commentId 评论ID
     * @param userId 用户ID
     * @param content 回复内容
     * @return 创建的回复
     */
    ResourceCommentReply createReply(Long commentId, Long userId, String content);
    
    /**
     * 删除回复
     * @param replyId 回复ID
     * @param userId 用户ID（用于权限验证）
     * @param resourceCreatorId 资源发布者ID（用于权限验证）
     * @return 是否删除成功
     */
    boolean deleteReply(Long replyId, Long userId, Long resourceCreatorId);
    
    /**
     * 点赞/取消点赞回复
     * @param replyId 回复ID
     * @param userId 用户ID
     * @return 点赞状态和点赞数
     */
    Map<String, Object> toggleLikeReply(Long replyId, Long userId);
    
    /**
     * 置顶评论
     * @param commentId 评论ID
     * @param userId 用户ID（用于权限验证）
     * @param resourceCreatorId 资源发布者ID（用于权限验证）
     * @return 是否置顶成功
     */
    boolean pinComment(Long commentId, Long userId, Long resourceCreatorId);
    
    /**
     * 取消置顶评论
     * @param commentId 评论ID
     * @param userId 用户ID（用于权限验证）
     * @param resourceCreatorId 资源发布者ID（用于权限验证）
     * @return 是否取消置顶成功
     */
    boolean unpinComment(Long commentId, Long userId, Long resourceCreatorId);
}

