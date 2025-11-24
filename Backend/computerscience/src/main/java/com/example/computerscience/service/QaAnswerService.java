package com.example.computerscience.service;

import com.example.computerscience.entity.QaAnswer;
import com.example.computerscience.entity.QaQuestion;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.QaAnswerRepository;
import com.example.computerscience.repository.QaQuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class QaAnswerService {
    
    @Autowired
    private QaAnswerRepository qaAnswerRepository;
    
    @Autowired
    private QaQuestionRepository qaQuestionRepository;
    
    /**
     * 创建回答
     * @param questionId 问题ID
     * @param userId 用户ID
     * @param content 回答内容
     * @return 创建的回答
     */
    public QaAnswer createAnswer(Long questionId, Long userId, String content) {
        // 查找问题
        Optional<QaQuestion> questionOpt = qaQuestionRepository.findById(questionId);
        if (!questionOpt.isPresent()) {
            throw new RuntimeException("问题不存在");
        }
        
        // 创建回答
        QaAnswer answer = new QaAnswer();
        answer.setContent(content);
        answer.setQuestion(questionOpt.get());
        
        // 这里应该从SecurityContext或其他方式获取当前用户
        // 为了简化，我们假设有一个根据ID获取用户的方法
        User user = new User(); // 实际应用中应该从数据库获取用户
        user.setId(userId);
        answer.setUser(user);
        
        answer.setCreatedAt(LocalDateTime.now());
        answer.setUpdatedAt(LocalDateTime.now());
        
        // 保存回答
        QaAnswer savedAnswer = qaAnswerRepository.save(answer);
        
        // 更新问题的回答数
        QaQuestion question = questionOpt.get();
        question.setAnswerCount(question.getAnswerCount() + 1);
        qaQuestionRepository.save(question);
        
        return savedAnswer;
    }
    
    /**
     * 根据问题ID获取所有回答
     * @param questionId 问题ID
     * @return 回答列表
     */
    public List<QaAnswer> getAnswersByQuestionId(Long questionId) {
        return qaAnswerRepository.findByQuestionIdOrderByCreatedAtAsc(questionId);
    }
    
    /**
     * 根据ID获取回答
     * @param id 回答ID
     * @return 回答对象
     */
    public Optional<QaAnswer> getAnswerById(Long id) {
        return qaAnswerRepository.findById(id);
    }
    
    /**
     * 删除回答
     * @param id 回答ID
     */
    public void deleteAnswer(Long id) {
        Optional<QaAnswer> answerOpt = qaAnswerRepository.findById(id);
        if (answerOpt.isPresent()) {
            QaAnswer answer = answerOpt.get();
            // 减少问题的回答数
            QaQuestion question = answer.getQuestion();
            if (question != null) {
                question.setAnswerCount(Math.max(0, question.getAnswerCount() - 1));
                qaQuestionRepository.save(question);
            }
            
            qaAnswerRepository.deleteById(id);
        }
    }
    
    /**
     * 更新回答内容
     * @param id 回答ID
     * @param content 新的回答内容
     * @return 更新后的回答
     */
    public QaAnswer updateAnswer(Long id, String content) {
        Optional<QaAnswer> answerOpt = qaAnswerRepository.findById(id);
        if (!answerOpt.isPresent()) {
            throw new RuntimeException("回答不存在");
        }
        
        QaAnswer answer = answerOpt.get();
        answer.setContent(content);
        answer.setUpdatedAt(LocalDateTime.now());
        
        return qaAnswerRepository.save(answer);
    }
    
    /**
     * 统计某个问题的回答数量
     * @param questionId 问题ID
     * @return 回答数量
     */
    public int countAnswersByQuestionId(Long questionId) {
        return qaAnswerRepository.countByQuestionId(questionId);
    }
    
    /**
     * 设置最佳答案
     * @param answerId 回答ID
     */
    public void acceptAnswer(Long answerId) {
        Optional<QaAnswer> answerOpt = qaAnswerRepository.findById(answerId);
        if (answerOpt.isPresent()) {
            QaAnswer answer = answerOpt.get();
            answer.setIsAccepted(true);
            qaAnswerRepository.save(answer);
        }
    }
}