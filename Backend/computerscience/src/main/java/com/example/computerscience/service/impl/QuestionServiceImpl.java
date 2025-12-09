package com.example.computerscience.service.impl;

import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.QuestionType;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.QuestionRepository;
import com.example.computerscience.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 题目服务实现类
 */
@Service
@Transactional
public class QuestionServiceImpl implements QuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    @Override
    public Question createQuestion(Question question, User createdBy) {
        question.setCreatedBy(createdBy);
        return questionRepository.save(question);
    }

    @Override
    public Question updateQuestion(Question question, Long questionId) {
        Question existingQuestion = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + questionId));

        // 更新题目内容
        existingQuestion.setContent(question.getContent());
        existingQuestion.setQuestionType(question.getQuestionType());
        existingQuestion.setOptions(question.getOptions());
        existingQuestion.setCorrectAnswer(question.getCorrectAnswer());
        existingQuestion.setExplanation(question.getExplanation());
        existingQuestion.setDifficultyLevel(question.getDifficultyLevel());
        existingQuestion.setKnowledgePoint(question.getKnowledgePoint());
        existingQuestion.setScore(question.getScore());
        existingQuestion.setIsActive(question.getIsActive());

        return questionRepository.save(existingQuestion);
    }

    @Override
    public void deleteQuestion(Long questionId) {
        questionRepository.deleteById(questionId);
    }

    @Override
    public Optional<Question> getQuestionById(Long questionId) {
        return questionRepository.findById(questionId);
    }

    @Override
    public Page<Question> getAllQuestions(Pageable pageable) {
        return questionRepository.findAll(pageable);
    }

    @Override
    public Page<Question> getQuestionsByType(QuestionType type, Pageable pageable) {
        return questionRepository.findByQuestionType(type, pageable);
    }

    @Override
    public Page<Question> getQuestionsByDifficulty(Integer difficulty, Pageable pageable) {
        return questionRepository.findByDifficultyLevel(difficulty, pageable);
    }

    @Override
    public Page<Question> getQuestionsByKnowledgePoint(String knowledgePoint, Pageable pageable) {
        return questionRepository.findByKnowledgePointContainingIgnoreCase(knowledgePoint, pageable);
    }

    @Override
    public Page<Question> searchQuestions(String keyword, Pageable pageable) {
        return questionRepository.findByContentContainingIgnoreCaseOrExplanationContainingIgnoreCase(keyword, keyword, pageable);
    }

    @Override
    public List<Question> getRandomQuestions(int count) {
        return questionRepository.findRandomQuestions(count);
    }

    @Override
    public List<Question> getQuestionsByIds(List<Long> ids) {
        return questionRepository.findAllById(ids);
    }

    @Override
    public String getCorrectAnswer(Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + questionId));
        return question.getCorrectAnswer();
    }

    @Override
    public List<Object[]> countQuestionsByType() {
        return questionRepository.getQuestionStatistics();
    }

    @Override
    public List<Object[]> countQuestionsByDifficulty() {
        // 使用QuestionRepository中已有的统计方法
        return questionRepository.getQuestionStatistics();
    }

    @Override
    public List<Object[]> countQuestionsByKnowledgePoint() {
        // 使用QuestionRepository中已有的统计方法
        return questionRepository.getQuestionStatistics();
    }
}
