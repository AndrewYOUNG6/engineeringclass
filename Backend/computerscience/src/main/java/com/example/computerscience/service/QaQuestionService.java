package com.example.computerscience.service;

import com.example.computerscience.entity.QaQuestion;
import com.example.computerscience.entity.QaAnswer;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.QaQuestionRepository;
import com.example.computerscience.repository.QaAnswerRepository;
import com.example.computerscience.log.LogUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Q&A问答服务层
 */
@Service
public class QaQuestionService {
    
    @Autowired
    private QaQuestionRepository qaQuestionRepository;
    
    @Autowired
    private QaAnswerRepository qaAnswerRepository;
    
    @Autowired
    private ViewCountService viewCountService;
    
    @Autowired(required = false)
    private CacheService cacheService;
    
    private static final Logger logger = LogUtils.getLogger(QaQuestionService.class);
    
    /**
     * 创建问题
     */
    @Transactional
    public QaQuestion createQuestion(QaQuestion question) {
        LogUtils.methodStart(logger, "createQuestion");
        long startTime = System.currentTimeMillis();
        
        try {
            LogUtils.info(logger, "创建问题: title={}, userId={}", 
                question.getTitle(), question.getUser() != null ? question.getUser().getId() : null);
            
            question.setCreatedAt(LocalDateTime.now());
            question.setUpdatedAt(LocalDateTime.now());
            QaQuestion saved = qaQuestionRepository.save(question);
            
            // 清除相关缓存
            if (cacheService != null) {
                cacheService.deleteLatestQuestionsCache();
                cacheService.deleteHotQuestionsCache();
            }
            
            LogUtils.info(logger, "问题创建成功: questionId={}, title={}", 
                saved.getId(), saved.getTitle());
            
            return saved;
        } catch (Exception e) {
            LogUtils.error(logger, "创建问题失败: title={}", question.getTitle(), e);
            throw e;
        } finally {
            LogUtils.methodTime(logger, "createQuestion", startTime);
            LogUtils.methodEnd(logger, "createQuestion");
        }
    }
    
    /**
     * 根据ID查找问题
     * 使用 Redis 缓存提升性能
     */
    @SuppressWarnings("unchecked")
    public Optional<QaQuestion> findById(Long id) {
        // 1. 先尝试从 Redis 缓存获取
        QaQuestion cachedQuestion = null;
        if (cacheService != null) {
            cachedQuestion = (QaQuestion) cacheService.getQaQuestionDetailCache(id);
            if (cachedQuestion != null) {
                LogUtils.debug(logger, "从Redis缓存获取问题详情: questionId={}", id);
                return Optional.of(cachedQuestion);
            }
        }
        //1111
        // 2. 缓存未命中，从数据库查询（使用 JOIN FETCH 加载用户信息）
        LogUtils.debug(logger, "缓存未命中，从数据库查询问题详情: questionId={}", id);
        Optional<QaQuestion> question = qaQuestionRepository.findByIdWithUser(id);
        
        // 3. 存入 Redis 缓存（1小时过期）
        if (question.isPresent() && cacheService != null) {
            cacheService.setQaQuestionDetailCache(id, question.get());
            LogUtils.info(logger, "问题详情已存入Redis缓存: questionId={}", id);
        }
        
        return question;
    }
    
    /**
     * 获取所有问题（分页）
     */
    public Page<QaQuestion> findAll(Pageable pageable) {
        return qaQuestionRepository.findAll(pageable);
    }
    
    /**
     * 获取最新问题
     * 使用 Redis 缓存提升性能
     */
    @SuppressWarnings("unchecked")
    public Page<QaQuestion> findLatestQuestions(int page, int size) {
        // 1. 先尝试从 Redis 缓存获取
        Page<QaQuestion> cachedQuestions = null;
        if (cacheService != null) {
            cachedQuestions = (Page<QaQuestion>) cacheService.getLatestQuestionsCache(page, size);
            if (cachedQuestions != null) {
                LogUtils.debug(logger, "从Redis缓存获取最新问题: page={}, size={}", page, size);
                return cachedQuestions;
            }
        }
        
        // 2. 缓存未命中，从数据库查询
        LogUtils.debug(logger, "缓存未命中，从数据库查询最新问题: page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<QaQuestion> questions = qaQuestionRepository.findAllByOrderByCreatedAtDesc(pageable);
        
        // 3. 存入 Redis 缓存（10分钟过期，最新问题需要相对实时）
        if (cacheService != null) {
            cacheService.setLatestQuestionsCache(page, size, questions);
            LogUtils.info(logger, "最新问题已存入Redis缓存: page={}, size={}, 数量={}", 
                page, size, questions.getContent().size());
        }
        
        return questions;
    }
    
    /**
     * 获取热门问题
     * 使用 Redis 缓存提升性能
     */
    @SuppressWarnings("unchecked")
    public Page<QaQuestion> findHotQuestions(int page, int size) {
        // 1. 先尝试从 Redis 缓存获取
        Page<QaQuestion> cachedQuestions = null;
        if (cacheService != null) {
            cachedQuestions = (Page<QaQuestion>) cacheService.getHotQuestionsCache(page, size);
            if (cachedQuestions != null) {
                LogUtils.debug(logger, "从Redis缓存获取热门问题: page={}, size={}", page, size);
                return cachedQuestions;
            }
        }
        
        // 2. 缓存未命中，从数据库查询
        LogUtils.debug(logger, "缓存未命中，从数据库查询热门问题: page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<QaQuestion> questions = qaQuestionRepository.findHotQuestions(pageable);
        
        // 3. 存入 Redis 缓存（15分钟过期，热门问题需要相对实时）
        if (cacheService != null) {
            cacheService.setHotQuestionsCache(page, size, questions);
            LogUtils.info(logger, "热门问题已存入Redis缓存: page={}, size={}, 数量={}", 
                page, size, questions.getContent().size());
        }
        
        return questions;
    }
    
    /**
     * 获取未解决的问题
     */
    public Page<QaQuestion> findUnsolvedQuestions(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return qaQuestionRepository.findByIsSolved(false, pageable);
    }
    
    /**
     * 获取已解决的问题
     */
    public Page<QaQuestion> findSolvedQuestions(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return qaQuestionRepository.findByIsSolved(true, pageable);
    }
    
    /**
     * 根据用户查找问题
     */
    public Page<QaQuestion> findByUser(User user, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return qaQuestionRepository.findByUser(user, pageable);
    }
    
    /**
     * 搜索问题
     */
    public Page<QaQuestion> searchQuestions(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return qaQuestionRepository.searchByKeyword(keyword, pageable);
    }
    
    /**
     * 根据标签查找问题
     */
    public Page<QaQuestion> findByTag(String tag, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return qaQuestionRepository.findByTag(tag, pageable);
    }
    
    /**
     * 增加浏览次数（使用 ViewCountService，异步更新）
     * @param questionId 问题ID
     * @param userId 用户ID（可为null）
     * @param userIp 用户IP（保留参数，兼容性）
     */
    public void incrementViewCount(Long questionId, Long userId, String userIp) {
        viewCountService.incrementQuestionViewCount(questionId, userId, userIp);
    }
    
    /**
     * 增加回答数
     */
    @Transactional
    public void incrementAnswerCount(Long questionId) {
        Optional<QaQuestion> questionOpt = qaQuestionRepository.findById(questionId);
        if (questionOpt.isPresent()) {
            QaQuestion question = questionOpt.get();
            question.setAnswerCount(question.getAnswerCount() + 1);
            qaQuestionRepository.save(question);
        }
    }
    
    /**
     * 标记问题为已解决
     */
    @Transactional
    public void markAsSolved(Long questionId) {
        Optional<QaQuestion> questionOpt = qaQuestionRepository.findById(questionId);
        if (questionOpt.isPresent()) {
            QaQuestion question = questionOpt.get();
            question.setIsSolved(true);
            question.setUpdatedAt(LocalDateTime.now());
            qaQuestionRepository.save(question);
        }
    }
    
    /**
     * 更新问题
     */
    @Transactional
    public QaQuestion updateQuestion(QaQuestion question) {
        question.setUpdatedAt(LocalDateTime.now());
        QaQuestion saved = qaQuestionRepository.save(question);
        
        // 清除相关缓存
        if (cacheService != null) {
            cacheService.deleteQaQuestionDetailCache(question.getId());
            cacheService.deleteLatestQuestionsCache();
            cacheService.deleteHotQuestionsCache();
            LogUtils.info(logger, "问题更新，已清除相关缓存: questionId={}", question.getId());
        }
        
        return saved;
    }
    
    /**
     * 删除问题
     */
    @Transactional
    public void deleteQuestion(Long questionId) {
        LogUtils.info(logger, "删除问题: questionId={}", questionId);
        try {
            // 先加载问题实体，确保 JPA 能处理所有关联数据（包括标签表）
            Optional<QaQuestion> questionOpt = qaQuestionRepository.findById(questionId);
            if (!questionOpt.isPresent()) {
                LogUtils.warn(logger, "问题不存在，无需删除: questionId={}", questionId);
                return;
            }
            
            QaQuestion question = questionOpt.get();
            
            // 先删除所有关联的回答，避免外键约束冲突
            List<QaAnswer> answers = qaAnswerRepository.findByQuestionIdOrderByCreatedAtAsc(questionId);
            if (!answers.isEmpty()) {
                LogUtils.info(logger, "删除问题关联的回答: questionId={}, answerCount={}", questionId, answers.size());
                qaAnswerRepository.deleteAll(answers);
            }
            
            // 清除相关缓存
            if (cacheService != null) {
                cacheService.deleteQaQuestionDetailCache(questionId);
                cacheService.deleteLatestQuestionsCache();
                cacheService.deleteHotQuestionsCache();
                LogUtils.info(logger, "问题删除，已清除相关缓存: questionId={}", questionId);
            }
            
            // 删除问题实体（JPA 会自动删除 @ElementCollection 关联的标签表数据）
            qaQuestionRepository.delete(question);
            LogUtils.info(logger, "问题删除成功: questionId={}", questionId);
        } catch (Exception e) {
            LogUtils.error(logger, "删除问题失败: questionId={}", questionId, e);
            throw e;
        }
    }
    
    /**
     * 获取问题统计数据
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总问题数
        long totalQuestions = qaQuestionRepository.count();
        statistics.put("totalQuestions", totalQuestions);
        
        // 已解决问题数
        long solvedQuestions = qaQuestionRepository.countByIsSolvedTrue();
        statistics.put("solvedQuestions", solvedQuestions);
        
        // 解决率
        double solveRate = totalQuestions > 0 ? (double) solvedQuestions / totalQuestions : 0;
        statistics.put("solveRate", Math.round(solveRate * 10000) / 100.0); // 保留两位小数
        
        // 今日新增问题数
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        long todayNewQuestions = qaQuestionRepository.countByCreatedAtAfter(startOfToday);
        statistics.put("todayNew", todayNewQuestions);
        
        // 待解决问题数
        long unsolvedQuestions = qaQuestionRepository.countByIsSolvedFalse();
        statistics.put("unsolved", unsolvedQuestions);
        
        return statistics;
    }
    
    /**
     * 获取标签统计数据（按问题数量）
     */
    public List<Object[]> getTagStatistics() {
        return qaQuestionRepository.countQuestionsByTag();
    }
    
    /**
     * 获取标签点击量统计数据（按点击量降序，返回前5名）
     */
    public List<Object[]> getTagViewCountStatistics() {
        List<Object[]> allTags = qaQuestionRepository.countViewCountByTag();
        // 返回前5名
        return allTags.stream().limit(5).collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 获取热门标签统计数据（按标签出现次数降序，返回前5名）
     * 使用Redis缓存热门标签统计，减少数据库查询
     */
    @SuppressWarnings("unchecked")
    public List<Object[]> getPopularTagStatistics() {
        // 先尝试从Redis获取缓存
        if (cacheService != null) {
            Object cached = cacheService.getPopularTagsCache();
            if (cached != null) {
                org.slf4j.LoggerFactory.getLogger(QaQuestionService.class)
                    .info("========== 从Redis缓存获取热门标签统计 ==========");
                return (List<Object[]>) cached;
            }
        }
        
        // 缓存未命中，从数据库查询
        org.slf4j.LoggerFactory.getLogger(QaQuestionService.class)
            .info("========== 缓存未命中，从数据库查询热门标签统计 ==========");
        List<Object[]> allTags = qaQuestionRepository.countQuestionsByTagOrderByCount();
        // 返回前5名
        List<Object[]> result = allTags.stream()
                .limit(5)
                .collect(java.util.stream.Collectors.toList());
        
        // 存入Redis缓存（30分钟过期）
        if (cacheService != null) {
            cacheService.setPopularTagsCache(result);
            org.slf4j.LoggerFactory.getLogger(QaQuestionService.class)
                .info("========== 热门标签统计已存入Redis缓存，数量={} ==========", result.size());
        }
        
        return result;
    }
}

