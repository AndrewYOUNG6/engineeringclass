package com.example.computerscience.repository;

import com.example.computerscience.entity.ExamPaper;
import com.example.computerscience.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 试卷数据访问层
 */
@Repository
public interface ExamPaperRepository extends JpaRepository<ExamPaper, Long> {

    /**
     * 查询所有试卷
     */
    @Override
    @EntityGraph(attributePaths = { "createdBy" })
    Page<ExamPaper> findAll(Pageable pageable);

    /**
     * 根据创建者查询试卷
     */
    @EntityGraph(attributePaths = { "createdBy" })
    List<ExamPaper> findByCreatedBy(User user);

    /**
     * 根据状态查询试卷
     */
    @EntityGraph(attributePaths = { "createdBy" })
    List<ExamPaper> findByStatus(ExamPaper.PaperStatus status);

    /**
     * 根据创建者和状态查询试卷
     */
    @EntityGraph(attributePaths = { "createdBy" })
    List<ExamPaper> findByCreatedByAndStatus(User user, ExamPaper.PaperStatus status);

    /**
     * 查询已发布的试卷
     */
    @EntityGraph(attributePaths = { "createdBy" })
    List<ExamPaper> findByStatusOrderByCreatedAtDesc(ExamPaper.PaperStatus status);

    /**
     * 查询用户有权限访问的试卷
     */
    @Query("SELECT DISTINCT ep FROM ExamPaper ep LEFT JOIN FETCH ep.createdBy WHERE ep.status = com.example.computerscience.entity.ExamPaper$PaperStatus.PUBLISHED OR ep.createdBy = :user")
    List<ExamPaper> findAccessiblePapers(@Param("user") User user);

    /**
     * 查询最新的n个试卷
     */
    @EntityGraph(attributePaths = { "createdBy" })
    List<ExamPaper> findTop10ByOrderByCreatedAtDesc();

    /**
     * 根据标题模糊查询
     */
    @EntityGraph(attributePaths = { "createdBy" })
    List<ExamPaper> findByTitleContainingIgnoreCase(String title);

    /**
     * 根据标题模糊查询（分页）
     */
    @EntityGraph(attributePaths = { "createdBy" })
    Page<ExamPaper> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    /**
     * 获取带题目的试卷详情（优化查询）
     */
    @Query("SELECT ep FROM ExamPaper ep LEFT JOIN FETCH ep.paperQuestions pq LEFT JOIN FETCH pq.question WHERE ep.id = :id")
    Optional<ExamPaper> findByIdWithQuestions(@Param("id") Long id);
}
