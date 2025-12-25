package com.example.computerscience.repository;

import com.example.computerscience.entity.Resource;
import com.example.computerscience.entity.ResourceComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 资源评论数据访问层
 */
@Repository
public interface ResourceCommentRepository extends JpaRepository<ResourceComment, Long> {
    
    /**
     * 根据资源ID获取所有评论（按创建时间排序）
     * @param resource 资源对象
     * @return 评论列表
     */
    List<ResourceComment> findByResourceOrderByIsPinnedDescCreatedAtAsc(Resource resource);
    
    /**
     * 根据资源ID获取所有评论（分页，按置顶和时间排序）
     * @param resourceId 资源ID
     * @param pageable 分页参数
     * @return 评论分页
     */
    @Query("SELECT c FROM ResourceComment c WHERE c.resource.id = :resourceId ORDER BY c.isPinned DESC, c.createdAt ASC")
    Page<ResourceComment> findByResourceIdOrderByPinnedAndTime(@Param("resourceId") Long resourceId, Pageable pageable);
    
    /**
     * 根据资源ID获取所有评论（不分页）
     * @param resourceId 资源ID
     * @return 评论列表
     */
    @Query("SELECT c FROM ResourceComment c WHERE c.resource.id = :resourceId ORDER BY c.isPinned DESC, c.createdAt ASC")
    List<ResourceComment> findByResourceIdOrderByPinnedAndTime(@Param("resourceId") Long resourceId);
    
    /**
     * 根据资源ID统计评论数量
     * @param resourceId 资源ID
     * @return 评论数量
     */
    int countByResourceId(Long resourceId);
    
    /**
     * 根据用户ID获取所有评论
     * @param userId 用户ID
     * @return 评论列表
     */
    List<ResourceComment> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 根据评论ID和用户ID查找评论（用于权限验证）
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 评论
     */
    Optional<ResourceComment> findByIdAndUserId(Long commentId, Long userId);
    
    /**
     * 增加评论点赞数
     * @param commentId 评论ID
     * @return 影响行数
     */
    @Modifying
    @Query("UPDATE ResourceComment c SET c.likeCount = c.likeCount + 1 WHERE c.id = :commentId")
    int incrementLikeCount(@Param("commentId") Long commentId);
    
    /**
     * 减少评论点赞数
     * @param commentId 评论ID
     * @return 影响行数
     */
    @Modifying
    @Query("UPDATE ResourceComment c SET c.likeCount = c.likeCount - 1 WHERE c.id = :commentId AND c.likeCount > 0")
    int decrementLikeCount(@Param("commentId") Long commentId);
    
    /**
     * 置顶评论
     * @param commentId 评论ID
     * @return 影响行数
     */
    @Modifying
    @Query("UPDATE ResourceComment c SET c.isPinned = true WHERE c.id = :commentId")
    int pinComment(@Param("commentId") Long commentId);
    
    /**
     * 取消置顶评论
     * @param commentId 评论ID
     * @return 影响行数
     */
    @Modifying
    @Query("UPDATE ResourceComment c SET c.isPinned = false WHERE c.id = :commentId")
    int unpinComment(@Param("commentId") Long commentId);
}

