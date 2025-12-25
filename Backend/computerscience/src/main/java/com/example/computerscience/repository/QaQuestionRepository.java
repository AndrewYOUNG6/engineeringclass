package com.example.computerscience.repository;

import com.example.computerscience.entity.QaQuestion;
import com.example.computerscience.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Q&A问答Repository
 */
@Repository
public interface QaQuestionRepository extends JpaRepository<QaQuestion, Long> {
    
    /**
     * 根据用户查找问题
     */
    List<QaQuestion> findByUser(User user);
    
    /**
     * 根据用户查找问题（分页）
     */
    Page<QaQuestion> findByUser(User user, Pageable pageable);
    
    /**
     * 根据是否已解决查找问题
     */
    Page<QaQuestion> findByIsSolved(Boolean isSolved, Pageable pageable);
    
    /**
     * 根据标题或内容搜索问题
     */
    @Query("SELECT q FROM QaQuestion q WHERE q.title LIKE %:keyword% OR q.content LIKE %:keyword%")
    Page<QaQuestion> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据标签查找问题
     */
    @Query("SELECT DISTINCT q FROM QaQuestion q JOIN q.tags t WHERE t = :tag")
    Page<QaQuestion> findByTag(@Param("tag") String tag, Pageable pageable);
    
    /**
     * 查找热门问题（按浏览次数排序）
     */
    @Query("SELECT q FROM QaQuestion q ORDER BY COALESCE(q.viewCount, 0) DESC")
    Page<QaQuestion> findHotQuestions(Pageable pageable);
    
    /**
     * 查找最新问题
     */
    Page<QaQuestion> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    /**
     * 统计用户的问题数量
     */
    long countByUser(User user);
    
    /**
     * 统计总问题数
     */
    long count();
    
    /**
     * 统计已解决问题数
     */
    long countByIsSolvedTrue();
    
    /**
     * 统计今日新增问题数
     */
    @Query("SELECT COUNT(q) FROM QaQuestion q WHERE q.createdAt >= :startOfDay")
    long countByCreatedAtAfter(@Param("startOfDay") LocalDateTime startOfDay);
    
    /**
     * 统计未解决问题数
     */
    long countByIsSolvedFalse();
    
    /**
     * 根据标签统计问题数量
     */
    @Query("SELECT t, COUNT(q) FROM QaQuestion q JOIN q.tags t GROUP BY t")
    List<Object[]> countQuestionsByTag();
    
    /**
     * 根据标签统计总点击量，按点击量降序排序
     */
    @Query("SELECT t, SUM(q.viewCount) FROM QaQuestion q JOIN q.tags t GROUP BY t ORDER BY SUM(q.viewCount) DESC")
    List<Object[]> countViewCountByTag();
    
    /**
     * 根据标签统计问题数量，按出现次数降序排序（用于热门标签）
     */
    @Query("SELECT t, COUNT(q) as tagCount FROM QaQuestion q JOIN q.tags t GROUP BY t ORDER BY tagCount DESC")
    List<Object[]> countQuestionsByTagOrderByCount();
    
    /**
     * 增加浏览次数
     * 注意：此方法必须在事务中调用
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE QaQuestion q SET q.viewCount = COALESCE(q.viewCount, 0) + 1, q.updatedAt = CURRENT_TIMESTAMP WHERE q.id = :id")
    int incrementViewCount(@Param("id") Long id);
    
    /**
     * 根据ID查找问题（包含用户信息）
     * 使用 JOIN FETCH 立即加载用户信息，避免懒加载问题
     */
    @Query("SELECT q FROM QaQuestion q LEFT JOIN FETCH q.user WHERE q.id = :id")
    Optional<QaQuestion> findByIdWithUser(@Param("id") Long id);
}

