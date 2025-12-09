package com.example.computerscience.repository;

import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.QuestionType;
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
 * 题目数据访问层
 * 继承JpaRepository获得基本的CRUD操作
 */
@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

        /**
         * 根据题目类型查找
         */
        List<Question> findByQuestionType(QuestionType questionType);

        /**
         * 根据题目类型分页查找
         */
        Page<Question> findByQuestionType(QuestionType questionType, Pageable pageable);

        /**
         * 根据难度等级查找
         */
        List<Question> findByDifficultyLevel(Integer difficultyLevel);

        /**
         * 根据难度等级分页查找
         */
        Page<Question> findByDifficultyLevel(Integer difficultyLevel, Pageable pageable);

        /**
         * 根据知识点查找
         */
        List<Question> findByKnowledgePointContaining(String knowledgePoint);

        /**
         * 根据知识点分页查找（忽略大小写）
         */
        Page<Question> findByKnowledgePointContainingIgnoreCase(String knowledgePoint, Pageable pageable);

        /**
         * 根据创建人查找
         */
        List<Question> findByCreatedBy(User createdBy);

        /**
         * 查找启用的题目
         */
        List<Question> findByIsActiveTrue();

        /**
         * 查找指定类型和难度的题目
         */
        @Query("SELECT q FROM Question q WHERE q.questionType = :type AND q.difficultyLevel = :level AND q.isActive = true")
        List<Question> findByTypeAndDifficulty(@Param("type") QuestionType type, @Param("level") Integer level);

        /**
         * 随机获取指定数量的题目
         */
        @Query(value = "SELECT * FROM questions WHERE is_active = true ORDER BY RAND() LIMIT :limit", nativeQuery = true)
        List<Question> findRandomQuestions(@Param("limit") int limit);

        /**
         * 根据科目随机获取指定数量的题目
         */
        @Query(value = "SELECT * FROM questions WHERE is_active = true AND knowledge_point LIKE CONCAT('%', :subject, '%') ORDER BY RAND() LIMIT :limit", nativeQuery = true)
        List<Question> findRandomQuestionsBySubject(@Param("subject") String subject, @Param("limit") int limit);

        /**
         * 根据科目随机获取指定数量的题目（精确匹配）
         */
        @Query(value = "SELECT * FROM questions WHERE is_active = true AND knowledge_point = :subject ORDER BY RAND() LIMIT :limit", nativeQuery = true)
        List<Question> findRandomQuestionsBySubjectExact(@Param("subject") String subject, @Param("limit") int limit);

        /**
         * 统计指定科目的活跃题目数量（模糊匹配）
         */
        @Query(value = "SELECT COUNT(*) FROM questions WHERE is_active = true AND knowledge_point LIKE CONCAT('%', :subject, '%')", nativeQuery = true)
        long countBySubject(@Param("subject") String subject);

        /**
         * 统计指定科目的活跃题目数量（精确匹配）
         */
        @Query(value = "SELECT COUNT(*) FROM questions WHERE is_active = true AND knowledge_point = :subject", nativeQuery = true)
        long countBySubjectExact(@Param("subject") String subject);

        /**
         * 根据正确率范围查找题目
         */
        @Query("SELECT q FROM Question q WHERE q.correctCount * 1.0 / q.usageCount BETWEEN :minRate AND :maxRate")
        List<Question> findByCorrectRateRange(@Param("minRate") Double minRate, @Param("maxRate") Double maxRate);

        @Query("SELECT q FROM Question q WHERE q.isActive = true ORDER BY q.usageCount DESC")
        Page<Question> findMostUsedQuestions(Pageable pageable);

        /**
         * 查找正确率最低的题目
         */
        @Query("SELECT q FROM Question q WHERE q.isActive = true AND q.usageCount > 0 ORDER BY (q.correctCount * 1.0 / q.usageCount) ASC")
        Page<Question> findMostDifficultQuestions(Pageable pageable);

        /**
         * 统计题目数量
         */
        long count();

        /**
         * 统计指定类型的题目数量
         */
        long countByQuestionType(QuestionType questionType);

        /**
         * 统计指定难度等级的题目数量
         */
        long countByDifficultyLevel(Integer difficultyLevel);

        /**
         * 统计启用/禁用的题目数量
         */
        long countByIsActive(Boolean isActive);

        /**
         * 更新题目使用次数
         */
        @Modifying
        @Query("UPDATE Question q SET q.usageCount = q.usageCount + 1 WHERE q.id = :questionId")
        void incrementUsageCount(@Param("questionId") Long questionId);

        /**
         * 更新题目正确次数
         */
        @Modifying
        @Query("UPDATE Question q SET q.correctCount = q.correctCount + 1 WHERE q.id = :questionId")
        void incrementCorrectCount(@Param("questionId") Long questionId);

        /**
         * 根据创建时间范围查找题目
         */
        @Query("SELECT q FROM Question q WHERE q.createdAt BETWEEN :startDate AND :endDate")
        List<Question> findByCreatedDateRange(@Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        /**
         * 搜索题目内容
         */
        Page<Question> findByContentContainingOrKnowledgePointContainingOrExplanationContaining(String content,
                        String knowledgePoint, String explanation, Pageable pageable);

        /**
         * 根据内容或解释分页搜索（忽略大小写）
         */
        Page<Question> findByContentContainingIgnoreCaseOrExplanationContainingIgnoreCase(String content,
                        String explanation, Pageable pageable);

        /**
         * 获取题目统计信息
         */
        @Query("SELECT new map(q.questionType as type, COUNT(q) as count, AVG(q.difficultyLevel) as avgDifficulty) " +
                        "FROM Question q WHERE q.isActive = true GROUP BY q.questionType")
        List<Object[]> getQuestionStatistics();

        /**
         * 查找需要审核的题目
         */
        @Query("SELECT q FROM Question q WHERE q.isActive = false")
        List<Question> findPendingQuestions();

        /**
         * 批量更新题目状态
         */
        @Modifying
        @Query("UPDATE Question q SET q.isActive = :status WHERE q.id IN :questionIds")
        void updateQuestionStatus(@Param("questionIds") List<Long> questionIds, @Param("status") Boolean status);
}