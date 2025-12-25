package com.example.computerscience.repository;

import com.example.computerscience.entity.ExamSession;
import com.example.computerscience.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 考试场次数据访问层
 * 继承JpaRepository获得基本的CRUD操作
 */
@Repository
public interface ExamSessionRepository extends JpaRepository<ExamSession, Long> {

    /**
     * 根据用户查找考试会话
     */
    List<ExamSession> findByUser(User user);

    /**
     * 根据用户和状态查找考试会话
     */
    List<ExamSession> findByUserAndStatus(User user, ExamSession.ExamStatus status);

    /**
     * 查找用户的最新考试会话
     */
    Optional<ExamSession> findFirstByUserOrderByStartTimeDesc(User user);

    /**
     * 统计用户的考试次数
     */
    long countByUser(User user);

    /**
     * 统计用户的完成考试次数
     */
    long countByUserAndStatus(User user, ExamSession.ExamStatus status);

    /**
     * 查找用户在指定时间段内的考试记录
     */
    @Query("SELECT es FROM ExamSession es WHERE es.user = :user AND es.startTime BETWEEN :startDate AND :endDate ORDER BY es.startTime DESC")
    List<ExamSession> findByUserAndDateRange(@Param("user") User user,
            @Param("startDate") java.time.LocalDateTime startDate,
            @Param("endDate") java.time.LocalDateTime endDate);

    /**
     * 获取用户的平均分数
     */
    @Query("SELECT AVG(es.totalScore) FROM ExamSession es WHERE es.user = :user AND es.status = 'FINISHED'")
    Double getUserAverageScore(@Param("user") User user);

    /**
     * 获取用户的最高分
     */
    @Query("SELECT MAX(es.totalScore) FROM ExamSession es WHERE es.user = :user AND es.status = 'FINISHED'")
    Integer getUserHighestScore(@Param("user") User user);

    /**
     * 获取用户的最低分
     */
    @Query("SELECT MIN(es.totalScore) FROM ExamSession es WHERE es.user = :user AND es.status = 'FINISHED'")
    Integer getUserLowestScore(@Param("user") User user);

    /**
     * 根据试卷ID查找考试会话
     */
    List<ExamSession> findByPaperId(Long paperId);

    /**
     * 根据用户和试卷ID查找考试会话
     */
    List<ExamSession> findByUserAndPaperId(User user, Long paperId);

    /**
     * 根据试卷ID和状态查找考试会话
     */
    List<ExamSession> findByPaperIdAndStatus(Long paperId, ExamSession.ExamStatus status);

    /**
     * 统计用户参与的所有考试记录（包括进行中和已完成）
     */
    @Query("SELECT es FROM ExamSession es WHERE es.user = :user ORDER BY es.startTime DESC")
    List<ExamSession> findAllByUser(@Param("user") User user);

    /**
     * 获取试卷的平均分数
     */
    @Query("SELECT AVG(es.totalScore) FROM ExamSession es WHERE es.paper.id = :paperId AND es.status = 'FINISHED'")
    Double getPaperAverageScore(@Param("paperId") Long paperId);

    /**
     * 获取试卷的最高分
     */
    @Query("SELECT MAX(es.totalScore) FROM ExamSession es WHERE es.paper.id = :paperId AND es.status = 'FINISHED'")
    Integer getPaperHighestScore(@Param("paperId") Long paperId);

    /**
     * 获取试卷的最低分
     */
    @Query("SELECT MIN(es.totalScore) FROM ExamSession es WHERE es.paper.id = :paperId AND es.status = 'FINISHED'")
    Integer getPaperLowestScore(@Param("paperId") Long paperId);

    /**
     * 统计试卷的完成人数
     */
    @Query("SELECT COUNT(es) FROM ExamSession es WHERE es.paper.id = :paperId AND es.status = 'FINISHED'")
    Long countFinishedByPaperId(@Param("paperId") Long paperId);

    /**
     * 统计用户按科目分组的考试数据
     */
    @Query("SELECT ep.subject as subject, " +
            "COUNT(es) as examCount, " +
            "AVG(es.totalScore) as avgScore " +
            "FROM ExamSession es JOIN es.paper ep " +
            "WHERE es.user = :user AND es.status = 'FINISHED' " +
            "GROUP BY ep.subject")
    List<Object[]> getUserExamStatsBySubject(@Param("user") User user);
}