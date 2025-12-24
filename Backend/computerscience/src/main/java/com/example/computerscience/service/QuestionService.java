package com.example.computerscience.service;

import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.QuestionType;
import com.example.computerscience.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * 题目服务接口
 */
public interface QuestionService {

    /**
     * 创建题目
     */
    Question createQuestion(Question question, User createdBy);

    /**
     * 更新题目
     */
    Question updateQuestion(Question question, Long questionId);

    /**
     * 删除题目
     */
    void deleteQuestion(Long questionId);

    /**
     * 根据ID查询题目
     */
    Optional<Question> getQuestionById(Long questionId);

    /**
     * 查询所有题目
     */
    Page<Question> getAllQuestions(Pageable pageable);

    /**
     * 根据类型查询题目
     */
    Page<Question> getQuestionsByType(QuestionType type, Pageable pageable);

    /**
     * 根据难度查询题目
     */
    Page<Question> getQuestionsByDifficulty(Integer difficulty, Pageable pageable);

    /**
     * 根据知识点查询题目
     */
    Page<Question> getQuestionsByKnowledgePoint(String knowledgePoint, Pageable pageable);

    /**
     * 根据关键词搜索题目
     */
    Page<Question> searchQuestions(String keyword, Pageable pageable);

    /**
     * 随机获取指定数量的题目
     */
    List<Question> getRandomQuestions(int count);

    /**
     * 批量获取题目
     */
    List<Question> getQuestionsByIds(List<Long> ids);

    /**
     * 获取题目的正确答案
     */
    String getCorrectAnswer(Long questionId);

    /**
     * 统计不同类型题目的数量
     */
    List<Object[]> countQuestionsByType();

    /**
     * 统计不同难度题目的数量
     */
    List<Object[]> countQuestionsByDifficulty();

    List<Object[]> countQuestionsByKnowledgePoint();

    /**
     * 复制题目（用于编辑而不影响历史记录）
     */
    Question duplicateQuestion(Long questionId, User createdBy);
}