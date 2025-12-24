package com.example.computerscience.repository;

import com.example.computerscience.entity.StudyRecord;
import com.example.computerscience.entity.User;
import com.example.computerscience.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 学习记录数据访问层
 * 继承JpaRepository获得基本的CRUD操作
 */
@Repository
public interface StudyRecordRepository extends JpaRepository<StudyRecord, Long> {

       /**
        * 根据用户查找学习记录
        */
       List<StudyRecord> findByUser(User user);

       /**
        * 根据题目查找学习记录
        */
       List<StudyRecord> findByQuestion(Question question);

       /**
        * 根据考试会话ID查找学习记录
        */
       List<StudyRecord> findByExamSessionId(Long examSessionId);

       /**
        * 根据用户和题目查找学习记录
        */
       Optional<StudyRecord> findByUserAndQuestion(User user, Question question);

       /**
        * 根据考试会话ID和题目ID查找学习记录
        */
       Optional<StudyRecord> findByExamSessionIdAndQuestionId(Long examSessionId, Long questionId);

       /**
        * 查找用户的答题记录（按时间降序）
        */
       List<StudyRecord> findByUserOrderByAnsweredAtDesc(User user);

       /**
        * 查找指定题目的答题记录
        */
       List<StudyRecord> findByQuestionOrderByAnsweredAtDesc(Question question);

       /**
        * 查找答对的记录
        */
       List<StudyRecord> findByUserAndIsCorrectTrue(User user);

       /**
        * 查找答错的记录
        */
       List<StudyRecord> findByUserAndIsCorrectFalse(User user);

       /**
        * 根据答题时间范围查找记录
        */
       @Query("SELECT sr FROM StudyRecord sr WHERE sr.answeredAt BETWEEN :startDate AND :endDate")
       List<StudyRecord> findByAnsweredDateRange(@Param("startDate") LocalDateTime startDate,
                     @Param("endDate") LocalDateTime endDate);

       /**
        * 查找用户在指定时间范围内的答题记录
        */
       @Query("SELECT sr FROM StudyRecord sr WHERE sr.user = :user AND sr.answeredAt BETWEEN :startDate AND :endDate ORDER BY sr.answeredAt DESC")
       List<StudyRecord> findByUserAndDateRange(@Param("user") User user,
                     @Param("startDate") LocalDateTime startDate,
                     @Param("endDate") LocalDateTime endDate);

       /**
        * 统计用户的答题总数
        */
       long countByUser(User user);

       /**
        * 统计用户的正确答题数
        */
       long countByUserAndIsCorrectTrue(User user);

       /**
        * 统计用户的错误答题数
        */
       long countByUserAndIsCorrectFalse(User user);

       /**
        * 统计指定题目的答题总数
        */
       long countByQuestion(Question question);

       /**
        * 统计指定题目的正确答题数
        */
       long countByQuestionAndIsCorrectTrue(Question question);

       /**
        * 获取用户的正确率
        */
       @Query("SELECT CAST(SUM(CASE WHEN sr.isCorrect = true THEN 1 ELSE 0 END) AS float) * 100 / COUNT(sr) " +
                     "FROM StudyRecord sr WHERE sr.user = :user")
       Double getUserCorrectRate(@Param("user") User user);

       /**
        * 获取题目的正确率
        */
       @Query("SELECT CAST(SUM(CASE WHEN sr.isCorrect = true THEN 1 ELSE 0 END) AS float) * 100 / COUNT(sr) " +
                     "FROM StudyRecord sr WHERE sr.question = :question")
       Double getQuestionCorrectRate(@Param("question") Question question);

       /**
        * 获取用户的知识点掌握情况
        */
       @Query("SELECT new map(q.knowledgePoint as knowledgePoint, " +
                     "COUNT(sr) as totalCount, " +
                     "SUM(CASE WHEN sr.isCorrect = true THEN 1 ELSE 0 END) as correctCount, " +
                     "CAST(SUM(CASE WHEN sr.isCorrect = true THEN 1 ELSE 0 END) AS float) * 100 / COUNT(sr) as correctRate) "
                     +
                     "FROM StudyRecord sr JOIN sr.question q " +
                     "WHERE sr.user = :user AND q.knowledgePoint IS NOT NULL " +
                     "GROUP BY q.knowledgePoint")
       List<Object[]> getUserKnowledgePointStats(@Param("user") User user);

       /**
        * 分页获取用户的学习记录
        */
       Page<StudyRecord> findByUserOrderByAnsweredAtDesc(User user, Pageable pageable);

       /**
        * 获取用户最近的学习记录
        */
       @Query("SELECT sr FROM StudyRecord sr WHERE sr.user = :user ORDER BY sr.answeredAt DESC")
       List<StudyRecord> findRecentStudyRecords(@Param("user") User user, Pageable pageable);

       /**
        * 获取用户的学习进度统计
        */
       @Query("SELECT new map(" +
                     "COUNT(sr) as totalAnswers, " +
                     "SUM(CASE WHEN sr.isCorrect = true THEN 1 ELSE 0 END) as correctAnswers, " +
                     "CAST(SUM(CASE WHEN sr.isCorrect = true THEN 1 ELSE 0 END) AS float) * 100 / COUNT(sr) as correctRate, "
                     +
                     "COUNT(DISTINCT sr.question) as uniqueQuestions, " +
                     "COUNT(DISTINCT q.knowledgePoint) as knowledgePoints) " +
                     "FROM StudyRecord sr JOIN sr.question q " +
                     "WHERE sr.user = :user")
       Object getUserStudyStats(@Param("user") User user);

       /**
        * 查找用户未答过的题目
        */
       @Query("SELECT q FROM Question q WHERE q.isActive = true AND q NOT IN (SELECT sr.question FROM StudyRecord sr WHERE sr.user = :user)")
       List<Question> findUnansweredQuestions(@Param("user") User user);

       /**
        * 查找用户答错的题目
        */
       @Query("SELECT DISTINCT q FROM Question q JOIN StudyRecord sr ON q = sr.question " +
                     "WHERE sr.user = :user AND sr.isCorrect = false")
       List<Question> findIncorrectlyAnsweredQuestions(@Param("user") User user);

       /**
        * 获取用户的学习趋势（按天统计）
        */
       @Query("SELECT new map(CAST(sr.answeredAt AS date) as date, " +
                     "COUNT(sr) as answerCount, " +
                     "SUM(CASE WHEN sr.isCorrect = true THEN 1 ELSE 0 END) as correctCount) " +
                     "FROM StudyRecord sr " +
                     "WHERE sr.user = :user AND sr.answeredAt >= :startDate " +
                     "GROUP BY CAST(sr.answeredAt AS date) " +
                     "ORDER BY CAST(sr.answeredAt AS date) DESC")
       List<Object[]> getUserStudyTrend(@Param("user") User user, @Param("startDate") LocalDateTime startDate);

       /**
        * 统计某次考试的正确题数和总题数
        */
       @Query("SELECT COUNT(sr) as totalQuestions, " +
                     "SUM(CASE WHEN sr.isCorrect = true THEN 1 ELSE 0 END) as correctQuestions " +
                     "FROM StudyRecord sr WHERE sr.examSessionId = :examSessionId")
       Object getExamSessionStats(@Param("examSessionId") Long examSessionId);
}