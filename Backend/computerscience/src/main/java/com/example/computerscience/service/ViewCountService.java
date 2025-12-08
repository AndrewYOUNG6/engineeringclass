package com.example.computerscience.service;

import com.example.computerscience.repository.QaQuestionRepository;
import com.example.computerscience.repository.ResourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

/**
 * 点击量统计服务
 * 使用 Redis 防重复 + 异步更新数据库
 */
@Service
public class ViewCountService {

    private static final Logger logger = LoggerFactory.getLogger(ViewCountService.class);

    // Redis key 前缀
    private static final String RESOURCE_VIEW_KEY_PREFIX = "view:resource:";
    private static final String QUESTION_VIEW_KEY_PREFIX = "view:question:";
    
    // 防重复时间（24小时）
    private static final long VIEW_EXPIRE_HOURS = 24;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private QaQuestionRepository qaQuestionRepository;

    /**
     * 增加学习资源点击量（带防重复）
     * @param resourceId 资源ID
     * @param userId 用户ID（可为null，未登录用户使用IP）
     * @param userIp 用户IP（用于未登录用户去重）
     */
    public void incrementResourceViewCount(Long resourceId, Long userId, String userIp) {
        try {
            // 生成 Redis key
            String viewKey;
            if (userId != null) {
                // 已登录用户：使用用户ID
                viewKey = RESOURCE_VIEW_KEY_PREFIX + resourceId + ":user:" + userId;
            } else {
                // 未登录用户：使用IP
                viewKey = RESOURCE_VIEW_KEY_PREFIX + resourceId + ":ip:" + (userIp != null ? userIp : "anonymous");
            }

            // 检查 Redis 中是否已记录（防重复）
            Boolean exists = redisTemplate.hasKey(viewKey);
            if (exists != null && exists) {
                // 已访问过，不重复统计
                logger.debug("资源 {} 已被用户 {} 访问过，跳过统计", resourceId, userId != null ? userId : userIp);
                return;
            }

            // 首次访问，记录到 Redis（24小时过期）
            redisTemplate.opsForValue().set(viewKey, "1", VIEW_EXPIRE_HOURS, TimeUnit.HOURS);
            
            logger.info("资源 {} 开始统计点击量（用户：{}）", resourceId, userId != null ? userId : userIp);
            
            // 异步更新数据库
            incrementResourceViewCountAsync(resourceId);
            
        } catch (Exception e) {
            logger.error("增加资源点击量失败: resourceId={}, userId={}, error={}", 
                    resourceId, userId, e.getMessage(), e);
        }
    }

    /**
     * 异步更新资源点击量到数据库
     * 使用 REQUIRES_NEW 确保在新事务中执行
     */
    @Async("viewCountExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void incrementResourceViewCountAsync(Long resourceId) {
        try {
            resourceRepository.incrementViewCount(resourceId);
            logger.info("资源 {} 点击量已异步更新到数据库", resourceId);
        } catch (Exception e) {
            logger.error("异步更新资源点击量失败: resourceId={}, error={}", 
                    resourceId, e.getMessage(), e);
        }
    }

    /**
     * 增加问答问题点击量（带防重复）
     * @param questionId 问题ID
     * @param userId 用户ID（可为null，未登录用户使用IP）
     * @param userIp 用户IP（用于未登录用户去重）
     */
    public void incrementQuestionViewCount(Long questionId, Long userId, String userIp) {
        try {
            // 生成 Redis key
            String viewKey;
            if (userId != null) {
                // 已登录用户：使用用户ID
                viewKey = QUESTION_VIEW_KEY_PREFIX + questionId + ":user:" + userId;
            } else {
                // 未登录用户：使用IP
                viewKey = QUESTION_VIEW_KEY_PREFIX + questionId + ":ip:" + (userIp != null ? userIp : "anonymous");
            }

            // 检查 Redis 中是否已记录（防重复）
            Boolean exists = redisTemplate.hasKey(viewKey);
            if (exists != null && exists) {
                // 已访问过，不重复统计
                logger.debug("问题 {} 已被用户 {} 访问过，跳过统计", questionId, userId != null ? userId : userIp);
                return;
            }

            // 首次访问，记录到 Redis（24小时过期）
            redisTemplate.opsForValue().set(viewKey, "1", VIEW_EXPIRE_HOURS, TimeUnit.HOURS);
            
            logger.info("问题 {} 开始统计点击量（用户：{}）", questionId, userId != null ? userId : userIp);
            
            // 异步更新数据库
            incrementQuestionViewCountAsync(questionId);
            
        } catch (Exception e) {
            logger.error("增加问题点击量失败: questionId={}, userId={}, error={}", 
                    questionId, userId, e.getMessage(), e);
        }
    }

    /**
     * 异步更新问题点击量到数据库
     * 使用 REQUIRES_NEW 确保在新事务中执行
     */
    @Async("viewCountExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void incrementQuestionViewCountAsync(Long questionId) {
        try {
            qaQuestionRepository.incrementViewCount(questionId);
            logger.info("问题 {} 点击量已异步更新到数据库", questionId);
        } catch (Exception e) {
            logger.error("异步更新问题点击量失败: questionId={}, error={}", 
                    questionId, e.getMessage(), e);
        }
    }

    /**
     * 检查用户是否已访问过资源（用于前端判断）
     * @param resourceId 资源ID
     * @param userId 用户ID
     * @return 是否已访问过
     */
    public boolean hasViewedResource(Long resourceId, Long userId) {
        if (userId == null) {
            return false;
        }
        String viewKey = RESOURCE_VIEW_KEY_PREFIX + resourceId + ":user:" + userId;
        Boolean exists = redisTemplate.hasKey(viewKey);
        return exists != null && exists;
    }

    /**
     * 检查用户是否已访问过问题（用于前端判断）
     * @param questionId 问题ID
     * @param userId 用户ID
     * @return 是否已访问过
     */
    public boolean hasViewedQuestion(Long questionId, Long userId) {
        if (userId == null) {
            return false;
        }
        String viewKey = QUESTION_VIEW_KEY_PREFIX + questionId + ":user:" + userId;
        Boolean exists = redisTemplate.hasKey(viewKey);
        return exists != null && exists;
    }
}

