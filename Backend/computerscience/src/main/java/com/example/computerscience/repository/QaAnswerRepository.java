package com.example.computerscience.repository;

import com.example.computerscience.entity.QaAnswer;
import com.example.computerscience.entity.QaQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QaAnswerRepository extends JpaRepository<QaAnswer, Long> {
    
    /**
     * 根据问题ID获取所有回答
     * @param question 问题对象
     * @return 回答列表
     */
    List<QaAnswer> findByQuestionOrderByCreatedAtAsc(QaQuestion question);
    
    /**
     * 根据问题ID获取所有回答（使用问题ID）
     * @param questionId 问题ID
     * @return 回答列表
     */
    List<QaAnswer> findByQuestionIdOrderByCreatedAtAsc(Long questionId);
    
    /**
     * 统计某个问题的回答数量
     * @param question 问题对象
     * @return 回答数量
     */
    int countByQuestion(QaQuestion question);
    
    /**
     * 统计某个问题的回答数量（使用问题ID）
     * @param questionId 问题ID
     * @return 回答数量
     */
    int countByQuestionId(Long questionId);
    
    /**
     * 获取某个用户的所有回答
     * @param userId 用户ID
     * @return 回答列表
     */
    List<QaAnswer> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 获取被采纳为最佳答案的回答
     * @param question 问题对象
     * @return 被采纳的回答列表
     */
    List<QaAnswer> findByQuestionAndIsAcceptedTrue(QaQuestion question);
}