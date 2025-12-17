package com.example.computerscience.service;

import com.example.computerscience.repository.QaQuestionRepository;
import com.example.computerscience.repository.ResourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 点击量统计服务
 * 异步更新数据库，每次点击都增加浏览量
 */
@Service
public class ViewCountService {

    private static final Logger logger = LoggerFactory.getLogger(ViewCountService.class);

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private QaQuestionRepository qaQuestionRepository;
    
    @Autowired(required = false)
    private CacheService cacheService;

    /**
     * 增加学习资源点击量
     * @param resourceId 资源ID
     * @param userId 用户ID（可为null，未登录用户使用IP）
     * @param userIp 用户IP（保留参数，兼容性）
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void incrementResourceViewCount(Long resourceId, Long userId, String userIp) {
        if (resourceId == null || resourceId <= 0) {
            logger.warn("资源ID无效，无法统计点击量: resourceId={}", resourceId);
            return;
        }
        
        try {
            logger.info("资源 {} 开始统计点击量（用户：{}，IP：{}）", resourceId, userId != null ? userId : "匿名", userIp);
            
            // 直接同步更新数据库（使用新事务确保不影响主事务）
            int updated = resourceRepository.incrementViewCount(resourceId);
            if (updated > 0) {
                logger.info("资源 {} 点击量已更新到数据库，影响行数: {}", resourceId, updated);
                // 清除资源相关缓存，确保前端获取最新数据
                if (cacheService != null) {
                    cacheService.delete("all_published_resources");
                    cacheService.delete("all_resources_including_drafts");
                    cacheService.deleteResourceCache(resourceId);
                }
            } else {
                logger.warn("资源 {} 点击量更新失败，影响行数为0，可能资源不存在", resourceId);
            }
            
        } catch (Exception e) {
            logger.error("增加资源点击量失败: resourceId={}, userId={}, error={}", 
                    resourceId, userId, e.getMessage(), e);
            // 不重新抛出异常，避免影响主流程
        }
    }

    /**
     * 异步更新资源点击量到数据库（保留方法，但当前使用同步方式）
     * 使用 REQUIRES_NEW 确保在新事务中执行
     */
    @Async("viewCountExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void incrementResourceViewCountAsync(Long resourceId) {
        try {
            if (resourceId == null || resourceId <= 0) {
                logger.warn("资源ID无效，跳过更新: resourceId={}", resourceId);
                return;
            }
            
            int updated = resourceRepository.incrementViewCount(resourceId);
            if (updated > 0) {
                logger.info("资源 {} 点击量已异步更新到数据库，影响行数: {}", resourceId, updated);
                // 清除资源相关缓存，确保前端获取最新数据
                if (cacheService != null) {
                    cacheService.delete("all_published_resources");
                    cacheService.delete("all_resources_including_drafts");
                    cacheService.deleteResourceCache(resourceId);
                }
            } else {
                logger.warn("资源 {} 点击量更新失败，影响行数为0，可能资源不存在", resourceId);
            }
        } catch (Exception e) {
            logger.error("异步更新资源点击量失败: resourceId={}, error={}", 
                    resourceId, e.getMessage(), e);
            // 不重新抛出异常，避免影响主流程
        }
    }

    /**
     * 增加问答问题点击量
     * @param questionId 问题ID
     * @param userId 用户ID（可为null，未登录用户使用IP）
     * @param userIp 用户IP（保留参数，兼容性）
     */
    public void incrementQuestionViewCount(Long questionId, Long userId, String userIp) {
        try {
            logger.debug("问题 {} 开始统计点击量（用户：{}）", questionId, userId != null ? userId : userIp);
            
            // 直接异步更新数据库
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
     * 增加学习资源下载量
     * @param resourceId 资源ID
     * @param userId 用户ID（可为null，未登录用户使用IP）
     * @param userIp 用户IP（保留参数，兼容性）
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void incrementResourceDownloadCount(Long resourceId, Long userId, String userIp) {
        if (resourceId == null || resourceId <= 0) {
            logger.warn("资源ID无效，无法统计下载量: resourceId={}", resourceId);
            return;
        }
        
        try {
            logger.info("资源 {} 开始统计下载量（用户：{}，IP：{}）", resourceId, userId != null ? userId : "匿名", userIp);
            
            // 直接同步更新数据库（使用新事务确保不影响主事务）
            int updated = resourceRepository.incrementDownloadCount(resourceId);
            if (updated > 0) {
                logger.info("资源 {} 下载量已更新到数据库，影响行数: {}", resourceId, updated);
                // 清除资源相关缓存，确保前端获取最新数据
                if (cacheService != null) {
                    cacheService.delete("all_published_resources");
                    cacheService.delete("all_resources_including_drafts");
                    cacheService.deleteResourceCache(resourceId);
                }
            } else {
                logger.warn("资源 {} 下载量更新失败，影响行数为0，可能资源不存在", resourceId);
            }
            
        } catch (Exception e) {
            logger.error("增加资源下载量失败: resourceId={}, userId={}, error={}", 
                    resourceId, userId, e.getMessage(), e);
            // 不重新抛出异常，避免影响主流程
        }
    }

    /**
     * 异步更新资源下载量到数据库（保留方法，但当前使用同步方式）
     * 使用 REQUIRES_NEW 确保在新事务中执行
     */
    @Async("viewCountExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void incrementResourceDownloadCountAsync(Long resourceId) {
        try {
            if (resourceId == null || resourceId <= 0) {
                logger.warn("资源ID无效，跳过更新: resourceId={}", resourceId);
                return;
            }
            
            int updated = resourceRepository.incrementDownloadCount(resourceId);
            if (updated > 0) {
                logger.info("资源 {} 下载量已异步更新到数据库，影响行数: {}", resourceId, updated);
                // 清除资源相关缓存，确保前端获取最新数据
                if (cacheService != null) {
                    cacheService.delete("all_published_resources");
                    cacheService.delete("all_resources_including_drafts");
                    cacheService.deleteResourceCache(resourceId);
                }
            } else {
                logger.warn("资源 {} 下载量更新失败，影响行数为0，可能资源不存在", resourceId);
            }
        } catch (Exception e) {
            logger.error("异步更新资源下载量失败: resourceId={}, error={}", 
                    resourceId, e.getMessage(), e);
            // 不重新抛出异常，避免影响主流程
        }
    }

}

