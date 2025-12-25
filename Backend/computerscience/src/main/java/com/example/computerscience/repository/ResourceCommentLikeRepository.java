package com.example.computerscience.repository;

import com.example.computerscience.entity.ResourceComment;
import com.example.computerscience.entity.ResourceCommentLike;
import com.example.computerscience.entity.ResourceCommentReply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 资源评论点赞记录数据访问层
 */
@Repository
public interface ResourceCommentLikeRepository extends JpaRepository<ResourceCommentLike, Long> {
    
    /**
     * 根据评论和用户查找点赞记录
     * @param comment 评论对象
     * @param userId 用户ID
     * @return 点赞记录
     */
    Optional<ResourceCommentLike> findByCommentAndUserId(ResourceComment comment, Long userId);
    
    /**
     * 根据回复和用户查找点赞记录
     * @param reply 回复对象
     * @param userId 用户ID
     * @return 点赞记录
     */
    Optional<ResourceCommentLike> findByReplyAndUserId(ResourceCommentReply reply, Long userId);
    
    /**
     * 检查用户是否已点赞评论
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 是否存在
     */
    boolean existsByCommentIdAndUserId(Long commentId, Long userId);
    
    /**
     * 检查用户是否已点赞回复
     * @param replyId 回复ID
     * @param userId 用户ID
     * @return 是否存在
     */
    boolean existsByReplyIdAndUserId(Long replyId, Long userId);
    
    /**
     * 删除评论的点赞记录
     * @param comment 评论对象
     * @param userId 用户ID
     */
    void deleteByCommentAndUserId(ResourceComment comment, Long userId);
    
    /**
     * 删除回复的点赞记录
     * @param reply 回复对象
     * @param userId 用户ID
     */
    void deleteByReplyAndUserId(ResourceCommentReply reply, Long userId);
    
    /**
     * 删除评论的所有点赞记录
     * @param comment 评论对象
     */
    @Modifying
    void deleteByComment(ResourceComment comment);
    
    /**
     * 删除回复的所有点赞记录
     * @param reply 回复对象
     */
    @Modifying
    void deleteByReply(ResourceCommentReply reply);
    
    /**
     * 根据评论ID删除所有点赞记录
     * @param commentId 评论ID
     */
    @Modifying
    @Query("DELETE FROM ResourceCommentLike l WHERE l.comment.id = :commentId")
    void deleteByCommentId(@Param("commentId") Long commentId);
    
    /**
     * 根据回复ID删除所有点赞记录
     * @param replyId 回复ID
     */
    @Modifying
    @Query("DELETE FROM ResourceCommentLike l WHERE l.reply.id = :replyId")
    void deleteByReplyId(@Param("replyId") Long replyId);
}

