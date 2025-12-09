package com.example.computerscience.repository;

import com.example.computerscience.entity.MistakeReview;
import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 错题复习数据访问层
 * 继承JpaRepository获得基本的CRUD操作
 */
@Repository
public interface MistakeReviewRepository extends JpaRepository<MistakeReview, Long> {

    /**
     * 根据用户查找错题
     */
    List<MistakeReview> findByUser(User user);

    /**
     * 根据用户和题目查找错题
     */
    Optional<MistakeReview> findByUserAndQuestion(User user, Question question);

    /**
     * 根据掌握程度查找错题
     */
    List<MistakeReview> findByUserAndMasteryLevel(User user, Integer masteryLevel);

    /**
     * 查找需要复习的错题
     */
    @Query("SELECT mr FROM MistakeReview mr WHERE mr.user = :user AND mr.nextReviewTime <= CURRENT_TIMESTAMP")
    List<MistakeReview> findDueReviews(@Param("user") User user);

    /**
     * 统计用户的错题数量
     */
    long countByUser(User user);

    /**
     * 统计用户不同掌握程度的错题数量
     */
    @Query("SELECT mr.masteryLevel, COUNT(mr) FROM MistakeReview mr WHERE mr.user = :user GROUP BY mr.masteryLevel")
    List<Object[]> countByUserGroupedByMasteryLevel(@Param("user") User user);

    /**
     * 根据知识点统计错题数量
     */
    @Query("SELECT q.knowledgePoint, COUNT(mr) FROM MistakeReview mr JOIN mr.question q WHERE mr.user = :user GROUP BY q.knowledgePoint")
    List<Object[]> countByUserGroupedByKnowledgePoint(@Param("user") User user);

    /**
     * 根据难度等级统计错题数量
     */
    @Query("SELECT q.difficultyLevel, COUNT(mr) FROM MistakeReview mr JOIN mr.question q WHERE mr.user = :user GROUP BY q.difficultyLevel")
    List<Object[]> countByUserGroupedByDifficultyLevel(@Param("user") User user);

    /**
     * 根据用户和过滤条件查找错题
     */
    @Query("SELECT mr FROM MistakeReview mr JOIN mr.question q WHERE mr.user = :user " +
            "AND (:knowledgePoint IS NULL OR q.knowledgePoint = :knowledgePoint) " +
            "AND (:difficultyLevel IS NULL OR q.difficultyLevel = :difficultyLevel)")
    List<MistakeReview> findByUserAndFilters(@Param("user") User user,
            @Param("knowledgePoint") String knowledgePoint,
            @Param("difficultyLevel") Integer difficultyLevel);

    /**
     * 删除用户的指定错题
     */
    void deleteByUserAndQuestion(User user, Question question);
}
