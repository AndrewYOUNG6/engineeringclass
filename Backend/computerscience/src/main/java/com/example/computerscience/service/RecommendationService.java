package com.example.computerscience.service;

import com.example.computerscience.entity.OperationLog;
import com.example.computerscience.entity.Resource;
import com.example.computerscience.repository.OperationLogRepository;
import com.example.computerscience.repository.ResourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐服务类
 * 基于用户操作日志分析，提供个性化资源推荐
 */
@Service
public class RecommendationService {

    private static final Logger logger = LoggerFactory.getLogger(RecommendationService.class);

    @Autowired
    private OperationLogRepository operationLogRepository;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private ResourceService resourceService;

    // 推荐数量
    private static final int RECOMMENDATION_COUNT = 10;

    // 分析日志时间范围（最近30天）
    private static final int ANALYSIS_DAYS = 30;

    // 评分权重
    private static final double WEIGHT_SUBJECT_MATCH = 0.4; // 科目匹配度权重
    private static final double WEIGHT_POPULARITY = 0.3; // 热度权重
    private static final double WEIGHT_RECENCY = 0.2; // 新鲜度权重
    private static final double WEIGHT_NOT_VIEWED = 0.1; // 未查看过权重

    /**
     * 获取用户的个性化推荐
     * 
     * @param userId 用户ID
     * @return 推荐的资源列表
     */
    public List<Resource> getPersonalizedRecommendations(Long userId) {
        try {
            // 1. 分析用户偏好
            UserPreference userPreference = analyzeUserPreference(userId);

            // 2. 如果用户没有足够的历史记录，返回热门资源
            if (userPreference.isEmpty()) {
                logger.info("用户 {} 没有足够的历史记录，返回热门资源", userId);
                return resourceService.getPopularResources(RECOMMENDATION_COUNT);
            }

            // 3. 获取候选资源（已发布的资源）
            List<Resource> candidateResources = resourceRepository.findByStatus("PUBLISHED");

            // 4. 计算每个资源的推荐分数
            List<ScoredResource> scoredResources = candidateResources.stream()
                    .map(resource -> new ScoredResource(resource, calculateScore(resource, userPreference)))
                    .sorted((a, b) -> Double.compare(b.score, a.score))
                    .limit(RECOMMENDATION_COUNT)
                    .collect(Collectors.toList());

            // 5. 返回推荐资源列表
            List<Resource> recommendations = scoredResources.stream()
                    .map(sr -> sr.resource)
                    .collect(Collectors.toList());

            logger.info("为用户 {} 生成了 {} 个个性化推荐", userId, recommendations.size());
            return recommendations;

        } catch (Exception e) {
            logger.error("生成个性化推荐失败: userId={}, error={}", userId, e.getMessage(), e);
            // 出错时返回热门资源作为降级方案
            return resourceService.getPopularResources(RECOMMENDATION_COUNT);
        }
    }

    /**
     * 分析用户偏好
     * 
     * @param userId 用户ID
     * @return 用户偏好对象
     */
    private UserPreference analyzeUserPreference(Long userId) {
        UserPreference preference = new UserPreference();

        try {
            // 获取用户最近的操作日志
            LocalDateTime startTime = LocalDateTime.now().minusDays(ANALYSIS_DAYS);
            LocalDateTime endTime = LocalDateTime.now();

            Pageable pageable = PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "operationTime"));
            List<OperationLog> logs = operationLogRepository
                    .findByUserIdAndOperationTimeBetween(userId, startTime, endTime, pageable)
                    .getContent();

            // 统计科目访问频率
            Map<String, Integer> subjectFrequency = new HashMap<>();
            // 统计资源类型访问频率
            Map<String, Integer> typeFrequency = new HashMap<>();
            // 记录已查看的资源ID
            Set<Long> viewedResourceIds = new HashSet<>();

            for (OperationLog log : logs) {
                // 筛选资源相关的查询操作
                if ("RESOURCE".equals(log.getModule()) && "QUERY".equals(log.getOperationType())) {
                    // 从请求参数中提取信息
                    String params = log.getRequestParams();
                    if (params != null) {
                        // 简单的参数解析（实际项目中可能需要更复杂的JSON解析）
                        extractSubjectFromParams(params, subjectFrequency);
                        extractTypeFromParams(params, typeFrequency);
                    }
                }

                // 记录已查看的资源
                if ("RESOURCE".equals(log.getModule()) && log.getRequestUrl() != null) {
                    extractResourceIdFromUrl(log.getRequestUrl(), viewedResourceIds);
                }
            }

            // 设置用户偏好
            preference.preferredSubjects = getTopItems(subjectFrequency, 3);
            preference.preferredTypes = getTopItems(typeFrequency, 2);
            preference.viewedResourceIds = viewedResourceIds;

            logger.info("用户 {} 的偏好: 科目={}, 类型={}, 已查看资源数={}",
                    userId, preference.preferredSubjects, preference.preferredTypes,
                    preference.viewedResourceIds.size());

        } catch (Exception e) {
            logger.error("分析用户偏好失败: userId={}, error={}", userId, e.getMessage(), e);
        }

        return preference;
    }

    /**
     * 从参数中提取科目信息
     */
    private void extractSubjectFromParams(String params, Map<String, Integer> subjectFrequency) {
        String[] subjects = { "数据结构", "操作系统", "计算机网络", "计算机组成原理", "算法设计与分析" };
        for (String subject : subjects) {
            if (params.contains(subject)) {
                subjectFrequency.put(subject, subjectFrequency.getOrDefault(subject, 0) + 1);
            }
        }
    }

    /**
     * 从参数中提取类型信息
     */
    private void extractTypeFromParams(String params, Map<String, Integer> typeFrequency) {
        String[] types = { "video", "document", "exercise", "test" };
        for (String type : types) {
            if (params.contains(type)) {
                typeFrequency.put(type, typeFrequency.getOrDefault(type, 0) + 1);
            }
        }
    }

    /**
     * 从URL中提取资源ID
     */
    private void extractResourceIdFromUrl(String url, Set<Long> viewedResourceIds) {
        try {
            // URL 格式示例: /api/resources/123
            if (url.contains("/api/resources/")) {
                String[] parts = url.split("/");
                for (int i = 0; i < parts.length; i++) {
                    if ("resources".equals(parts[i]) && i + 1 < parts.length) {
                        String idStr = parts[i + 1].split("\\?")[0]; // 去除查询参数
                        try {
                            Long resourceId = Long.parseLong(idStr);
                            viewedResourceIds.add(resourceId);
                        } catch (NumberFormatException e) {
                            // 忽略非数字ID
                        }
                        break;
                    }
                }
            }
        } catch (Exception e) {
            // 忽略解析错误
        }
    }

    /**
     * 获取频率最高的前N项
     */
    private List<String> getTopItems(Map<String, Integer> frequency, int topN) {
        return frequency.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(topN)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * 计算资源的推荐分数
     * 
     * @param resource   资源
     * @param preference 用户偏好
     * @return 推荐分数（0-100）
     */
    private double calculateScore(Resource resource, UserPreference preference) {
        double score = 0;

        // 1. 科目匹配度得分（0-100）
        double subjectScore = 0;
        if (resource.getSubject() != null && preference.preferredSubjects.contains(resource.getSubject())) {
            subjectScore = 100;
        }

        // 2. 热度得分（基于浏览量，归一化到0-100）
        double popularityScore = 0;
        if (resource.getViewCount() != null) {
            // 使用对数函数归一化，避免极端值
            popularityScore = Math.min(100, Math.log1p(resource.getViewCount()) * 10);
        }

        // 3. 新鲜度得分（0-100，越新分数越高）
        double recencyScore = 0;
        if (resource.getCreatedAt() != null) {
            long daysAgo = java.time.Duration.between(resource.getCreatedAt(), LocalDateTime.now()).toDays();
            recencyScore = Math.max(0, 100 - daysAgo); // 每天递减1分
        }

        // 4. 未查看过加分
        double notViewedBonus = 0;
        if (resource.getId() != null && !preference.viewedResourceIds.contains(resource.getId())) {
            notViewedBonus = 100;
        }

        // 加权计算总分
        score = subjectScore * WEIGHT_SUBJECT_MATCH +
                popularityScore * WEIGHT_POPULARITY +
                recencyScore * WEIGHT_RECENCY +
                notViewedBonus * WEIGHT_NOT_VIEWED;

        return score;
    }

    /**
     * 用户偏好内部类
     */
    private static class UserPreference {
        List<String> preferredSubjects = new ArrayList<>();
        List<String> preferredTypes = new ArrayList<>();
        Set<Long> viewedResourceIds = new HashSet<>();

        boolean isEmpty() {
            return preferredSubjects.isEmpty() && preferredTypes.isEmpty();
        }
    }

    /**
     * 带分数的资源内部类
     */
    private static class ScoredResource {
        Resource resource;
        double score;

        ScoredResource(Resource resource, double score) {
            this.resource = resource;
            this.score = score;
        }
    }
}
