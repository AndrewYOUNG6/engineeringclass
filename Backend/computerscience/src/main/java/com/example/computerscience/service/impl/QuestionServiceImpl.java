package com.example.computerscience.service.impl;

import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.QuestionType;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.QuestionRepository;
import com.example.computerscience.service.CacheService;
import com.example.computerscience.service.QuestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 题目服务实现类
 */
@Service
@Transactional
public class QuestionServiceImpl implements QuestionService {

    private static final Logger logger = LoggerFactory.getLogger(QuestionServiceImpl.class);

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired(required = false)
    private CacheService cacheService;

    @Override
    public Question createQuestion(Question question, User createdBy) {
        question.setCreatedBy(createdBy);
        Question saved = questionRepository.save(question);
        // 清除相关缓存（题目列表等）
        if (cacheService != null) {
            // 可以清除题目列表缓存，这里暂时不实现
        }
        return saved;
    }

    @Override
    public Question updateQuestion(Question question, Long questionId) {
        Question existingQuestion = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + questionId));

        // 更新题目内容
        existingQuestion.setContent(question.getContent());
        existingQuestion.setQuestionType(question.getQuestionType());

        // 深拷贝options，避免共享集合引用
        if (question.getOptions() != null) {
            Map<String, String> newOptions = new HashMap<>(question.getOptions());
            existingQuestion.setOptions(newOptions);
        } else {
            existingQuestion.setOptions(null);
        }

        existingQuestion.setCorrectAnswer(question.getCorrectAnswer());
        existingQuestion.setExplanation(question.getExplanation());
        existingQuestion.setDifficultyLevel(question.getDifficultyLevel());
        existingQuestion.setKnowledgePoint(question.getKnowledgePoint());
        existingQuestion.setScore(question.getScore());
        existingQuestion.setIsActive(question.getIsActive());

        Question saved = questionRepository.save(existingQuestion);

        // 清除题目详情缓存
        if (cacheService != null) {
            cacheService.deleteQuestionDetailCache(questionId);
            logger.info("题目更新，已清除题目详情缓存: questionId={}", questionId);
        }

        return saved;
    }

    @Override
    public void deleteQuestion(Long questionId) {
        // 清除题目详情缓存
        if (cacheService != null) {
            cacheService.deleteQuestionDetailCache(questionId);
            logger.info("题目删除，已清除题目详情缓存: questionId={}", questionId);
        }
        questionRepository.deleteById(questionId);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Optional<Question> getQuestionById(Long questionId) {
        // 1. 先尝试从 Redis 缓存获取
        Question cachedQuestion = null;
        if (cacheService != null) {
            cachedQuestion = (Question) cacheService.getQuestionDetailCache(questionId);
            if (cachedQuestion != null) {
                logger.debug("从Redis缓存获取题目详情: questionId={}", questionId);
                return Optional.of(cachedQuestion);
            }
        }

        // 2. 缓存未命中，从数据库查询
        logger.debug("缓存未命中，从数据库查询题目详情: questionId={}", questionId);
        Optional<Question> question = questionRepository.findById(questionId);

        // 3. 存入 Redis 缓存（2小时过期，题目内容变化不频繁）
        if (question.isPresent() && cacheService != null) {
            cacheService.setQuestionDetailCache(questionId, question.get());
            logger.info("题目详情已存入Redis缓存: questionId={}", questionId);
        }

        return question;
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
        return questionRepository.findByContentContainingIgnoreCaseOrExplanationContainingIgnoreCase(keyword, keyword,
                pageable);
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

    @Override
    public Question duplicateQuestion(Long questionId, User createdBy) {
        // 获取原题目
        Question original = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + questionId));

        // 创建新题目（副本）
        Question duplicate = new Question();

        // 复制所有属性
        duplicate.setContent(original.getContent() + " (副本)"); // 添加(副本)标记
        duplicate.setQuestionType(original.getQuestionType());
        duplicate.setOptions(original.getOptions());
        duplicate.setCorrectAnswer(original.getCorrectAnswer());
        duplicate.setExplanation(original.getExplanation());
        duplicate.setDifficultyLevel(original.getDifficultyLevel());
        duplicate.setKnowledgePoint(original.getKnowledgePoint());
        duplicate.setScore(original.getScore());
        duplicate.setIsActive(true); // 新题目默认激活
        duplicate.setCreatedBy(createdBy);

        // 深拷贝options，避免共享集合引用
        if (original.getOptions() != null) {
            Map<String, String> newOptions = new HashMap<>(original.getOptions());
            duplicate.setOptions(newOptions);
        }

        // 保存新题目
        Question saved = questionRepository.save(duplicate);
        logger.info("题目复制成功: originalId={}, newId={}, createdBy={}",
                questionId, saved.getId(), createdBy.getUsername());

        return saved;
    }
}
