package com.example.computerscience.repository;

import com.example.computerscience.entity.ExamPaper;
import com.example.computerscience.entity.ExamPaperQuestion;
import com.example.computerscience.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 试卷题目关联数据访问层
 */
@Repository
public interface ExamPaperQuestionRepository extends JpaRepository<ExamPaperQuestion, Long> {

    /**
     * 根据试卷查询题目关联
     */
    List<ExamPaperQuestion> findByExamPaper(ExamPaper examPaper);

    /**
     * 根据试卷ID查询题目关联
     */
    List<ExamPaperQuestion> findByExamPaperId(Long paperId);

    /**
     * 根据题目查询试卷关联
     */
    List<ExamPaperQuestion> findByQuestion(Question question);

    /**
     * 删除试卷中的所有题目关联
     */
    void deleteByExamPaper(ExamPaper examPaper);

    /**
     * 统计试卷中的题目数量
     */
    long countByExamPaper(ExamPaper examPaper);

    /**
     * 根据试卷ID统计题目数量（优化查询性能）
     */
    int countByExamPaperId(Long paperId);
}