package com.example.computerscience.repository;

import com.example.computerscience.entity.ResourceComment;
import com.example.computerscience.entity.ResourceCommentReply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 资源评论回复数据访问层
 */
@Repository
public interface ResourceCommentReplyRepository extends JpaRepository<ResourceCommentReply, Long> {
    
    /**
     * 根据评论ID获取所有回复（按创建时间排序）
     * @param comment 评论对象
     * @return 回复列表
     */
    List<ResourceCommentReply> findByCommentOrderByCreatedAtAsc(ResourceComment comment);
    
    /**
     * 根据评论ID获取所有回复（使用评论ID）
     * @param commentId 评论ID
     * @return 回复列表
     */
    List<ResourceCommentReply> findByCommentIdOrderByCreatedAtAsc(Long commentId);
    
    /**
     * 根据用户ID获取所有回复
     * @param userId 用户ID
     * @return 回复列表
     */
    List<ResourceCommentReply> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 根据回复ID和用户ID查找回复（用于权限验证）
     * @param replyId 回复ID
     * @param userId 用户ID
     * @return 回复
     */
    Optional<ResourceCommentReply> findByIdAndUserId(Long replyId, Long userId);
    
    /**
     * 增加回复点赞数
     * @param replyId 回复ID
     * @return 影响行数
     */
    @Modifying
    @Query("UPDATE ResourceCommentReply r SET r.likeCount = r.likeCount + 1 WHERE r.id = :replyId")
    int incrementLikeCount(@Param("replyId") Long replyId);
    
    /**
     * 减少回复点赞数
     * @param replyId 回复ID
     * @return 影响行数
     */
    @Modifying
    @Query("UPDATE ResourceCommentReply r SET r.likeCount = r.likeCount - 1 WHERE r.id = :replyId AND r.likeCount > 0")
    int decrementLikeCount(@Param("replyId") Long replyId);
}

