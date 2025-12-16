package com.example.computerscience.repository;

import com.example.computerscience.entity.ExamPaper;
import com.example.computerscience.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
     * 根据创建者查询试卷
     */
    List<ExamPaper> findByCreatedBy(User user);

    /**
     * 根据状态查询试卷
     */
    List<ExamPaper> findByStatus(ExamPaper.PaperStatus status);

    /**
     * 根据创建者和状态查询试卷
     */
    List<ExamPaper> findByCreatedByAndStatus(User user, ExamPaper.PaperStatus status);

    /**
     * 查询已发布的试卷
     */
    List<ExamPaper> findByStatusOrderByCreatedAtDesc(ExamPaper.PaperStatus status);

    /**
     * 查询用户有权限访问的试卷
     */
    @Query("SELECT DISTINCT ep FROM ExamPaper ep WHERE ep.status = com.example.computerscience.entity.ExamPaper$PaperStatus.PUBLISHED OR ep.createdBy = :user")
    List<ExamPaper> findAccessiblePapers(@Param("user") User user);

    /**
     * 查询最新的n个试卷
     */
    List<ExamPaper> findTop10ByOrderByCreatedAtDesc();

    /**
     * 根据标题模糊查询
     */
    List<ExamPaper> findByTitleContainingIgnoreCase(String title);

    /**
     * 根据标题模糊查询（分页）
     */
    Page<ExamPaper> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
