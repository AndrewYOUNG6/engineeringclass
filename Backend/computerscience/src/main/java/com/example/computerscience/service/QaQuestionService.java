package com.example.computerscience.service;

import com.example.computerscience.entity.QaQuestion;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.QaQuestionRepository;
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
     */
    public Optional<QaQuestion> findById(Long id) {
        return qaQuestionRepository.findById(id);
    }
    
    /**
     * 获取所有问题（分页）
     */
    public Page<QaQuestion> findAll(Pageable pageable) {
        return qaQuestionRepository.findAll(pageable);
    }
    
    /**
     * 获取最新问题
     */
    public Page<QaQuestion> findLatestQuestions(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return qaQuestionRepository.findAllByOrderByCreatedAtDesc(pageable);
    }
    
    /**
     * 获取热门问题
     */
    public Page<QaQuestion> findHotQuestions(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return qaQuestionRepository.findHotQuestions(pageable);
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
        return qaQuestionRepository.save(question);
    }
    
    /**
     * 删除问题
     */
    @Transactional
    public void deleteQuestion(Long questionId) {
        LogUtils.info(logger, "删除问题: questionId={}", questionId);
        try {
            qaQuestionRepository.deleteById(questionId);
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

