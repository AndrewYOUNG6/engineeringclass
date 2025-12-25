package com.example.computerscience.controller;

import com.example.computerscience.annotation.LogOperation;
import com.example.computerscience.entity.Resource;
import com.example.computerscience.model.FileUploadRequest;
import com.example.computerscience.model.FileUploadResponse;
import com.example.computerscience.service.ResourceService;
import com.example.computerscience.service.UploadService;
import com.example.computerscience.util.XssSanitizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学习资源控制器类
 * 支持API版本控制：
 * - /api/resources (当前版本，向后兼容)
 * - /api/v1/resources (v1版本)
 */
@RestController
@RequestMapping({ "/api/resources", "/api/v1/resources" })
public class ResourceController {

    private static final Logger logger = LoggerFactory.getLogger(ResourceController.class);

    @Autowired
    private ResourceService resourceService;

    @Autowired
    private UploadService uploadService;

    @Autowired
    private com.example.computerscience.repository.ResourceRepository resourceRepository;

    @Autowired(required = false)
    private com.example.computerscience.service.CacheService cacheService;

    @Autowired
    private com.example.computerscience.service.RecommendationService recommendationService;

    // Attachment 模式已移除

    /**
     * 获取所有学习资源
     * 所有用户都可以访问
     * 
     * @param page 页码（从0开始，可选，默认不使用分页）
     * @param size 每页大小（可选，默认不使用分页）
     * @return 包含学习资源列表的响应
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllResources(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        Map<String, Object> response = new HashMap<>();

        // 如果提供了分页参数，验证参数有效性
        if (page != null || size != null) {
            // 如果只提供了一个参数，另一个也必须提供
            if (page == null || size == null) {
                response.put("success", false);
                response.put("message", "分页参数不完整，page和size必须同时提供");
                return ResponseEntity.badRequest().body(response);
            }

            // 验证页码（必须 >= 0）
            if (page < 0) {
                response.put("success", false);
                response.put("message", "页码不能为负数，页码必须大于等于0");
                return ResponseEntity.badRequest().body(response);
            }

            // 验证每页大小（必须 > 0）
            if (size <= 0) {
                response.put("success", false);
                response.put("message", "每页大小必须大于0");
                return ResponseEntity.badRequest().body(response);
            }

            // 验证每页大小上限（防止过大请求）
            if (size > 100) {
                response.put("success", false);
                response.put("message", "每页大小不能超过100");
                return ResponseEntity.badRequest().body(response);
            }
        }

        try {
            // 如果提供了分页参数，使用分页查询
            if (page != null && size != null) {
                Pageable pageable = PageRequest.of(page, size);
                Page<Resource> resourcePage = resourceService.getResources(pageable);
                response.put("success", true);
                response.put("message", "获取学习资源成功");
                response.put("data", resourcePage.getContent());
                response.put("totalElements", resourcePage.getTotalElements());
                response.put("totalPages", resourcePage.getTotalPages());
                response.put("currentPage", page);
                response.put("pageSize", size);
            } else {
                // 未提供分页参数，返回所有资源
                List<Resource> resources = resourceService.getAllResources();
                response.put("success", true);
                response.put("message", "获取学习资源成功");
                response.put("data", resources);
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取学习资源失败", e);
            response.put("success", false);
            response.put("message", "获取学习资源失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 分页获取学习资源
     * 所有用户都可以访问
     * 
     * @param page    页码（从0开始，默认0）
     * @param size    每页数量（默认20）
     * @param subject 学科领域（可选）
     * @param type    资源类型（可选）
     * @param keyword 搜索关键词（可选）
     * @param chapter 章节名称（可选）
     * @param sortBy  排序字段（可选：createdAt, viewCount, downloadCount，默认createdAt）
     * @param sortDir 排序方向（可选：asc, desc，默认desc）
     * @return 包含分页资源列表的响应
     */
    @GetMapping("/page")
    public ResponseEntity<Map<String, Object>> getResourcesPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String chapter,
            @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortDir) {

        Map<String, Object> response = new HashMap<>();
        try {
            // 构建排序
            Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
            Sort sort = Sort.by(direction, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            // 生成缓存key（包含所有查询参数）
            String cacheKey = String.format("resources_page_%d_%d_%s_%s_%s_%s_%s_%s",
                    page, size,
                    subject != null ? subject : "null",
                    type != null ? type : "null",
                    keyword != null ? keyword.trim() : "null",
                    chapter != null ? chapter : "null",
                    sortBy, sortDir);

            // 尝试从缓存获取
            @SuppressWarnings("unchecked")
            Page<Resource> cachedPage = cacheService != null ? (Page<Resource>) cacheService.get(cacheKey) : null;
            if (cachedPage != null) {
                logger.debug("从Redis缓存获取分页资源: {}", cacheKey);
                Map<String, Object> pageData = new HashMap<>();
                pageData.put("content", cachedPage.getContent());
                pageData.put("totalElements", cachedPage.getTotalElements());
                pageData.put("totalPages", cachedPage.getTotalPages());
                pageData.put("number", cachedPage.getNumber());
                pageData.put("size", cachedPage.getSize());
                pageData.put("first", cachedPage.isFirst());
                pageData.put("last", cachedPage.isLast());

                response.put("success", true);
                response.put("message", "获取学习资源成功（缓存）");
                response.put("data", pageData);
                return ResponseEntity.ok(response);
            }

            Page<Resource> resourcePage;

            // 根据条件查询（优先级：keyword > chapter > type > subject）
            if (keyword != null && !keyword.trim().isEmpty()) {
                String trimmedKeyword = keyword.trim();

                // 验证搜索关键词安全性
                try {
                    XssSanitizer.validateSearchKeyword(trimmedKeyword);
                } catch (IllegalArgumentException e) {
                    response.put("success", false);
                    response.put("message", e.getMessage());
                    return ResponseEntity.badRequest().body(response);
                }

                // 搜索关键词（直接搜索已发布的资源）
                resourcePage = resourceRepository.searchByKeywordAndStatus(trimmedKeyword, "PUBLISHED", pageable);
            } else if (subject != null && chapter != null && type != null) {
                // 按学科、类型和章节（优先判断chapter，确保章节过滤生效）
                resourcePage = resourceRepository.findBySubjectAndTypeAndChapterAndStatus(
                        subject, type, chapter, "PUBLISHED", pageable);
            } else if (subject != null && chapter != null) {
                // 按学科和章节
                resourcePage = resourceRepository.findBySubjectAndChapterAndStatus(
                        subject, chapter, "PUBLISHED", pageable);
            } else if (subject != null && type != null) {
                // 按学科和类型
                resourcePage = resourceRepository.findBySubjectAndTypeAndStatus(
                        subject, type, "PUBLISHED", pageable);
            } else if (subject != null) {
                // 按学科
                resourcePage = resourceRepository.findBySubjectAndStatus(
                        subject, "PUBLISHED", pageable);
            } else if (type != null) {
                // 按类型
                resourcePage = resourceRepository.findByTypeAndStatus(
                        type, "PUBLISHED", pageable);
            } else {
                // 全部已发布资源
                resourcePage = resourceRepository.findByStatus("PUBLISHED", pageable);
            }

            // 缓存结果（5分钟过期，因为分页数据变化较频繁）
            if (cacheService != null) {
                cacheService.set(cacheKey, resourcePage, 300);
                logger.info("分页资源已存入Redis缓存: {}, 数量={}", cacheKey, resourcePage.getContent().size());
            }

            // 构建响应
            Map<String, Object> pageData = new HashMap<>();
            pageData.put("content", resourcePage.getContent());
            pageData.put("totalElements", resourcePage.getTotalElements());
            pageData.put("totalPages", resourcePage.getTotalPages());
            pageData.put("number", resourcePage.getNumber());
            pageData.put("size", resourcePage.getSize());
            pageData.put("first", resourcePage.isFirst());
            pageData.put("last", resourcePage.isLast());

            response.put("success", true);
            response.put("message", "获取学习资源成功");
            response.put("data", pageData);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            // 输入验证错误
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("分页获取学习资源失败", e);
            response.put("success", false);
            response.put("message", "获取学习资源失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 根据学科领域获取学习资源
     * 所有用户都可以访问
     * 
     * @param subject 学科领域
     * @return 包含学习资源列表的响应
     */
    @GetMapping("/subject/{subject}")
    public Map<String, Object> getResourcesBySubject(@PathVariable String subject) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Resource> resources = resourceService.getResourcesBySubject(subject);
            response.put("success", true);
            response.put("message", "获取学习资源成功");
            response.put("data", resources);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取学习资源失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 根据资源类型获取学习资源
     * 所有用户都可以访问
     * 
     * @param type 资源类型
     * @return 包含学习资源列表的响应
     */
    @GetMapping("/type/{type}")
    public Map<String, Object> getResourcesByType(@PathVariable String type) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Resource> resources = resourceService.getResourcesByType(type);
            response.put("success", true);
            response.put("message", "获取学习资源成功");
            response.put("data", resources);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取学习资源失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 根据学科领域和资源类型获取学习资源
     * 所有用户都可以访问
     * 
     * @param subject 学科领域
     * @param type    资源类型
     * @return 包含学习资源列表的响应
     */
    @GetMapping("/subject/{subject}/type/{type}")
    public Map<String, Object> getResourcesBySubjectAndType(
            @PathVariable String subject,
            @PathVariable String type) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Resource> resources = resourceService.getResourcesBySubjectAndType(subject, type);
            response.put("success", true);
            response.put("message", "获取学习资源成功");
            response.put("data", resources);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取学习资源失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 搜索学习资源
     * 所有用户都可以访问
     * 
     * @param keyword 搜索关键词
     * @return 包含匹配学习资源列表的响应
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchResources(@RequestParam String keyword) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 1. 验证关键词非空
            if (keyword == null || keyword.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "搜索关键词不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            // 2. 验证关键词长度
            if (keyword.length() > 100) {
                response.put("success", false);
                response.put("message", "搜索关键词过长，最多允许100个字符");
                return ResponseEntity.badRequest().body(response);
            }

            // 3. 检测命令注入风险
            if (XssSanitizer.containsCommandInjection(keyword)) {
                logger.warn("检测到命令注入尝试: keyword={}", keyword);
                response.put("success", false);
                response.put("message", "搜索关键词包含非法字符，不允许包含命令注入相关字符");
                return ResponseEntity.badRequest().body(response);
            }

            // 4. 检测XSS风险
            if (XssSanitizer.containsXss(keyword)) {
                logger.warn("检测到XSS攻击尝试: keyword={}", keyword);
                response.put("success", false);
                response.put("message", "搜索关键词包含非法字符，不允许包含HTML标签或脚本");
                return ResponseEntity.badRequest().body(response);
            }

            // 5. 清理搜索关键词（移除危险字符）
            String sanitizedKeyword = XssSanitizer.sanitizeSearchKeyword(keyword);

            // 6. 如果清理后关键词为空，拒绝请求
            if (sanitizedKeyword == null || sanitizedKeyword.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "搜索关键词无效，请使用有效的搜索关键词");
                return ResponseEntity.badRequest().body(response);
            }

            // 7. 执行搜索（使用清理后的关键词）
            List<Resource> resources = resourceService.searchResources(sanitizedKeyword);
            response.put("success", true);
            response.put("message", "搜索学习资源成功");
            response.put("data", resources);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("搜索学习资源失败: keyword={}", keyword, e);
            response.put("success", false);
            response.put("message", "搜索学习资源失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取资源总数统计（供管理员后台使用）
     * 
     * @return 包含资源总数的响应
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getResourceStatsForAdmin() {
        Map<String, Object> response = new HashMap<>();
        try {
            long totalCount = resourceRepository.count();
            Map<String, Object> stats = new HashMap<>();
            stats.put("total", (int) totalCount);

            response.put("success", true);
            response.put("data", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取资源统计失败", e);
            response.put("success", false);
            response.put("message", "获取资源统计失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 检查数据库中的资源统计信息（用于调试）
     * 注意：此接口必须在 /{id} 之前，避免路由冲突
     * 
     * @return 包含统计信息的响应
     */
    @GetMapping("/debug/stats")
    public Map<String, Object> getDebugResourceStats() {
        Map<String, Object> response = new HashMap<>();
        try {
            // 获取所有资源（包括所有状态）
            List<Resource> allResources = resourceRepository.findAll();

            // 统计信息
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalCount", allResources.size());

            // 按状态统计
            Map<String, Long> statusCount = new HashMap<>();
            statusCount.put("PUBLISHED", allResources.stream().filter(r -> "PUBLISHED".equals(r.getStatus())).count());
            statusCount.put("DRAFT", allResources.stream().filter(r -> "DRAFT".equals(r.getStatus())).count());
            statusCount.put("NULL", allResources.stream().filter(r -> r.getStatus() == null).count());
            stats.put("statusCount", statusCount);

            // 按学科统计
            Map<String, Long> subjectCount = new HashMap<>();
            allResources.forEach(r -> {
                String subj = r.getSubject() != null ? r.getSubject() : "NULL";
                subjectCount.put(subj, subjectCount.getOrDefault(subj, 0L) + 1);
            });
            stats.put("subjectCount", subjectCount);

            // 按类型统计
            Map<String, Long> typeCount = new HashMap<>();
            allResources.forEach(r -> {
                String type = r.getType() != null ? r.getType() : "NULL";
                typeCount.put(type, typeCount.getOrDefault(type, 0L) + 1);
            });
            stats.put("typeCount", typeCount);

            // 最近10条资源的简要信息
            List<Map<String, Object>> recentResources = allResources.stream()
                    .sorted((a, b) -> {
                        if (a.getCreatedAt() == null || b.getCreatedAt() == null)
                            return 0;
                        return b.getCreatedAt().compareTo(a.getCreatedAt());
                    })
                    .limit(10)
                    .map(r -> {
                        Map<String, Object> info = new HashMap<>();
                        info.put("id", r.getId());
                        info.put("title", r.getTitle());
                        info.put("subject", r.getSubject());
                        info.put("status", r.getStatus());
                        info.put("type", r.getType());
                        info.put("createdAt", r.getCreatedAt());
                        return info;
                    })
                    .collect(java.util.stream.Collectors.toList());
            stats.put("recentResources", recentResources);

            response.put("success", true);
            response.put("message", "统计信息获取成功");
            response.put("data", stats);
        } catch (Exception e) {
            logger.error("获取资源统计信息失败", e);
            response.put("success", false);
            response.put("message", "获取统计信息失败: " + e.getMessage());
            response.put("error", e.getClass().getName() + ": " + e.getMessage());
        }
        return response;
    }

    /**
     * 获取推荐资源（按浏览量排序，前5名）
     * 所有用户都可以访问
     * 注意：此接口必须在 /{id} 之前，避免路由冲突
     * 
     * @return 包含推荐资源列表的响应
     */
    @GetMapping("/recommended")
    public Map<String, Object> getRecommendedResources() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Resource> resources = resourceService.getPopularResources(5);
            response.put("success", true);
            response.put("message", "获取推荐资源成功");
            response.put("data", resources);
        } catch (Exception e) {
            logger.error("获取推荐资源失败", e);
            response.put("success", false);
            response.put("message", "获取推荐资源失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 获取个性化推荐资源（基于用户操作日志分析）
     * 所有用户都可以访问
     * 注意：此接口必须在 /{id} 之前，避免路由冲突
     * 
     * @param userIdStr 用户ID（从请求头获取）
     * @return 包含个性化推荐资源列表的响应
     */
    @GetMapping("/personalized")
    public Map<String, Object> getPersonalizedRecommendations(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 解析用户ID
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    logger.warn("无效的用户ID: {}", userIdStr);
                }
            }

            // 如果没有用户ID，返回热门资源
            if (userId == null) {
                logger.info("未提供用户ID，返回热门资源");
                List<Resource> resources = resourceService.getPopularResources(10);
                response.put("success", true);
                response.put("message", "获取推荐资源成功（热门资源）");
                response.put("data", resources);
                return response;
            }

            // 获取个性化推荐
            List<Resource> resources = recommendationService.getPersonalizedRecommendations(userId);
            response.put("success", true);
            response.put("message", "获取个性化推荐成功");
            response.put("data", resources);

            logger.info("为用户 {} 返回了 {} 个个性化推荐", userId, resources.size());
        } catch (Exception e) {
            logger.error("获取个性化推荐失败", e);
            response.put("success", false);
            response.put("message", "获取个性化推荐失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 根据ID获取学习资源
     * 所有用户都可以访问
     * 
     * @param id 资源ID（必须是数字）
     * @return 包含学习资源的响应
     */
    @GetMapping("/{id:\\d+}")
    @Transactional // 确保事务提交
    @LogOperation(operationType = "QUERY", module = "RESOURCE", description = "查看学习资源")
    public Map<String, Object> getResourceById(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            javax.servlet.http.HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 记录请求日志（使用ERROR级别确保输出）
            logger.error("========== 收到获取资源请求 ========== resourceId={}, userId={}, userAgent={}, URI={}",
                    id, userIdStr, request.getHeader("User-Agent"), request.getRequestURI());

            // 解析用户ID
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    // 忽略无效的用户ID
                }
            }

            // 获取用户IP
            String userIp = getClientIpAddress(request);
            logger.info("解析后的用户信息: userId={}, userIp={}", userId, userIp);

            // 先获取资源（不统计点击量）
            Resource resource = resourceService.getResourceByIdForView(id);
            logger.info("资源获取结果: resourceId={}, resourceExists={}", id, resource != null);

            if (resource != null) {
                // 直接更新浏览量（在Controller层直接调用，确保事务提交）
                try {
                    logger.error("========== 开始更新资源 {} 的浏览量 ==========", id);
                    int updated = resourceRepository.incrementViewCount(id);
                    logger.error("========== 资源 {} 浏览量更新结果: 影响行数={} ==========", id, updated);

                    if (updated > 0) {
                        // 清除相关缓存，确保数据一致性
                        if (cacheService != null) {
                            cacheService.deleteResourceCache(id);
                            cacheService.deletePopularResourcesCache(); // 清除热门资源缓存
                        }
                        // 重新获取资源以获取最新的浏览量
                        resource = resourceService.getResourceByIdForView(id);
                        logger.error("========== 资源 {} 浏览量已更新，当前浏览量: {} ==========", id, resource.getViewCount());
                    } else {
                        logger.error("========== 资源 {} 浏览量更新失败，影响行数为0，可能资源不存在 ==========", id);
                    }
                } catch (Exception e) {
                    logger.error("========== 更新资源浏览量失败: resourceId={}, error={} ==========", id, e.getMessage(), e);
                    e.printStackTrace(); // 打印完整堆栈
                    // 即使更新失败，也返回资源信息
                }

                response.put("success", true);
                response.put("message", "获取学习资源成功");
                response.put("data", resource);
            } else {
                response.put("success", false);
                response.put("message", "未找到指定的学习资源");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取学习资源失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 下载资源（统计下载量）
     * 所有用户都可以访问
     * 
     * @param id 资源ID
     * @return 包含下载统计结果的响应
     */
    @PostMapping("/{id}/download")
    @Transactional // 确保事务提交
    public Map<String, Object> downloadResource(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            javax.servlet.http.HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 记录请求日志（使用ERROR级别确保输出）
            logger.error("========== 收到下载资源请求 ========== resourceId={}, userId={}, URI={}",
                    id, userIdStr, request.getRequestURI());

            // 解析用户ID
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    // 忽略无效的用户ID
                }
            }

            // 获取用户IP
            String userIp = getClientIpAddress(request);
            logger.info("下载请求 - 解析后的用户信息: userId={}, userIp={}", userId, userIp);

            // 检查资源是否存在
            Resource resource = resourceService.getResourceByIdForView(id);
            if (resource == null) {
                logger.warn("下载请求 - 资源不存在: resourceId={}", id);
                response.put("success", false);
                response.put("message", "资源不存在");
                return response;
            }

            // 直接更新下载量（在Controller层直接调用，确保事务提交）
            try {
                logger.error("========== 开始更新资源 {} 的下载量 ==========", id);
                int updated = resourceRepository.incrementDownloadCount(id);
                logger.error("========== 资源 {} 下载量更新结果: 影响行数={} ==========", id, updated);

                if (updated > 0) {
                    // 清除相关缓存，确保数据一致性
                    if (cacheService != null) {
                        cacheService.deleteResourceCache(id);
                        cacheService.deletePopularResourcesCache(); // 清除热门资源缓存
                    }
                    // 重新获取资源以获取最新的下载量
                    resource = resourceService.getResourceByIdForView(id);
                    logger.error("========== 资源 {} 下载量已更新，当前下载量: {} ==========", id, resource.getDownloadCount());
                } else {
                    logger.error("========== 资源 {} 下载量更新失败，影响行数为0，可能资源不存在 ==========", id);
                }
            } catch (Exception e) {
                logger.error("========== 更新资源下载量失败: resourceId={}, error={} ==========", id, e.getMessage(), e);
                e.printStackTrace(); // 打印完整堆栈
                // 即使更新失败，也返回资源信息
            }

            response.put("success", true);
            response.put("message", "下载统计成功");
            response.put("data", resource);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "下载统计失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 获取客户端真实IP地址
     */
    private String getClientIpAddress(javax.servlet.http.HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 处理多个IP的情况，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 创建学习资源（纯文本或文件资源均可；文件资源请在创建前完成文件上传并填充 url/fileName/fileSize）
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    @LogOperation(operationType = "CREATE", module = "RESOURCE", description = "创建学习资源")
    public Map<String, Object> createResource(
            @RequestBody Resource resource,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    // 忽略格式错误
                }
            }

            Resource createdResource = resourceService.createResource(resource, userId);
            response.put("success", true);
            response.put("message", "创建学习资源成功");
            response.put("data", createdResource);
        } catch (Exception e) {
            logger.error("创建学习资源失败", e);
            response.put("success", false);
            response.put("message", "创建学习资源失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 更新学习资源（纯文本或文件资源均可；文件资源请在更新前完成文件上传并填充 url/fileName/fileSize）
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    @LogOperation(operationType = "UPDATE", module = "RESOURCE", description = "更新学习资源")
    public Map<String, Object> updateResource(
            @PathVariable Long id,
            @RequestBody Resource resource,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 解析用户ID
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    response.put("success", false);
                    response.put("message", "无效的用户ID");
                    return response;
                }
            } else {
                response.put("success", false);
                response.put("message", "缺少用户ID");
                return response;
            }

            // 检查权限（需要先获取资源以检查创建者）
            Resource existingResource = resourceService.getResourceByIdForUpdate(id);
            if (existingResource == null) {
                response.put("success", false);
                response.put("message", "未找到指定的学习资源");
                return response;
            }

            if (!resourceService.canManageResource(existingResource, userId, userRole)) {
                response.put("success", false);
                response.put("message", "您没有权限修改此资源");
                return response;
            }

            Resource updatedResource = resourceService.updateResource(id, resource);
            if (updatedResource != null) {
                response.put("success", true);
                response.put("message", "更新学习资源成功");
                response.put("data", updatedResource);
            } else {
                response.put("success", false);
                response.put("message", "更新失败");
            }
        } catch (Exception e) {
            logger.error("更新学习资源失败", e);
            response.put("success", false);
            response.put("message", "更新学习资源失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 删除学习资源
     * 权限：教师只能删除自己发布的资源，管理员可以删除所有资源
     * 
     * @param id        资源ID
     * @param userIdStr 用户ID（从请求头获取，用于权限检查）
     * @param userRole  用户角色（从请求头获取，用于权限检查）
     * @return 包含删除结果的响应
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    @LogOperation(operationType = "DELETE", module = "RESOURCE", description = "删除学习资源")
    public Map<String, Object> deleteResource(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 解析用户ID
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    response.put("success", false);
                    response.put("message", "无效的用户ID");
                    return response;
                }
            } else {
                response.put("success", false);
                response.put("message", "缺少用户ID");
                return response;
            }

            // 检查权限（需要先获取资源以检查创建者）
            Resource existingResource = resourceService.getResourceByIdForUpdate(id);
            if (existingResource == null) {
                response.put("success", false);
                response.put("message", "未找到指定的学习资源");
                return response;
            }

            if (!resourceService.canManageResource(existingResource, userId, userRole)) {
                response.put("success", false);
                response.put("message", "您没有权限删除此资源");
                return response;
            }

            boolean deleted = resourceService.deleteResource(id);
            if (deleted) {
                response.put("success", true);
                response.put("message", "删除学习资源成功");
            } else {
                response.put("success", false);
                response.put("message", "删除失败");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除学习资源失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 上传文件并创建学习资源
     * 该接口将文件上传和资源创建合并为一个操作
     * 
     * @param file        上传的文件
     * @param title       资源标题
     * @param description 资源描述
     * @param subject     学科领域
     * @param type        资源类型（video/document/exercise等）
     * @param difficulty  难度等级
     * @param duration    时长（分钟，可选）
     * @param tags        标签（逗号分隔，可选）
     * @return 包含创建结果的响应
     */
    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    @LogOperation(operationType = "UPLOAD", module = "RESOURCE", description = "上传资源文件")
    public Map<String, Object> uploadResourceFile(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("subject") String subject,
            @RequestParam("type") String type,
            @RequestParam("difficulty") String difficulty,
            @RequestParam(value = "duration", required = false) Long duration,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "chapter", required = false) String chapter,
            @RequestParam(value = "status", required = false, defaultValue = "PUBLISHED") String status,
            @RequestParam(value = "resourceId", required = false) Long resourceId,
            @RequestParam(value = "content", required = false) String content,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 1) 可选上传文件：如果选择了文件，则用现有分片上传逻辑（单分片简化版）上传到COS
            // 如果没选文件，则视为“纯文本资源”（只保存content）
            FileUploadResponse uploadResponse = null;
            String fileName = null;
            if (file != null && !file.isEmpty()) {
                fileName = file.getOriginalFilename();
                if (fileName == null || fileName.isEmpty()) {
                    response.put("success", false);
                    response.put("message", "文件名不能为空");
                    return response;
                }

                String fileIdentifier = fileName + "_" + System.currentTimeMillis();
                FileUploadRequest uploadRequest = new FileUploadRequest();
                uploadRequest.setFile(file);
                uploadRequest.setFileName(fileName);
                uploadRequest.setFileIdentifier(fileIdentifier);
                uploadRequest.setChunkNumber(1);
                uploadRequest.setTotalChunks(1);
                uploadRequest.setFileSize(file.getSize());

                uploadResponse = uploadService.uploadChunk(uploadRequest);
                if (!uploadResponse.isSuccess() || uploadResponse.getFileUrl() == null) {
                    response.put("success", false);
                    response.put("message", "文件上传失败: " + uploadResponse.getMessage());
                    return response;
                }
            }

            // 获取用户ID
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    response.put("success", false);
                    response.put("message", "无效的用户ID");
                    return response;
                }
            } else {
                response.put("success", false);
                response.put("message", "缺少用户ID");
                return response;
            }

            // 2. 创建或更新资源记录
            Resource resource;
            if (resourceId != null && resourceId > 0) {
                // 更新已有资源
                Resource existingResource = resourceService.getResourceByIdForUpdate(resourceId);
                if (existingResource == null) {
                    response.put("success", false);
                    response.put("message", "未找到指定的学习资源");
                    return response;
                }

                // 检查权限
                if (!resourceService.canManageResource(existingResource, userId, userRole)) {
                    response.put("success", false);
                    response.put("message", "您没有权限修改此资源");
                    return response;
                }

                // 更新资源信息
                resource = existingResource;
                resource.setTitle(title);
                resource.setDescription(description != null ? description : "");
                resource.setSubject(subject);
                resource.setChapter(chapter);
                resource.setType(type);
                resource.setStatus(status);
                resource.setDifficulty(difficulty);
                // 有文件才更新文件字段
                if (uploadResponse != null && file != null && !file.isEmpty()) {
                    resource.setResourceMode("FILE");
                    resource.setUrl(uploadResponse.getFileUrl()); // 更新文件URL
                    resource.setFileName(fileName); // 更新文件名
                    resource.setFileSize(file.getSize()); // 更新文件大小
                } else {
                    // 无文件：纯文本模式
                    resource.setResourceMode("TEXT");
                    resource.setUrl(null);
                    resource.setFileName(null);
                    resource.setFileSize(null);
                }
                resource.setDuration(duration != null ? duration : 0L);
                resource.setContent(content != null ? content : resource.getContent());

                // 处理标签
                if (tags != null && !tags.trim().isEmpty()) {
                    List<String> tagList = Arrays.asList(tags.split(","));
                    resource.setTags(tagList);
                }

                // 更新资源（不更新附件关联）
                Resource updatedResource = resourceService.updateResource(resourceId, resource);
                response.put("success", true);
                response.put("message", uploadResponse != null ? "文件上传并更新资源成功" : "更新资源成功");
                response.put("data", updatedResource);
            } else {
                // 创建新资源
                resource = new Resource();
                resource.setTitle(title);
                resource.setDescription(description != null ? description : "");
                resource.setSubject(subject);
                resource.setChapter(chapter); // 设置章节
                resource.setType(type);
                resource.setStatus(status); // 设置发布状态
                resource.setDifficulty(difficulty);
                resource.setContent(content != null ? content : null);
                if (uploadResponse != null && file != null && !file.isEmpty()) {
                    resource.setResourceMode("FILE"); // 文件资源
                    resource.setUrl(uploadResponse.getFileUrl()); // 保存文件访问URL
                    resource.setFileName(fileName); // 保存原始文件名
                    resource.setFileSize(file.getSize()); // 保存文件大小
                } else {
                    resource.setResourceMode("TEXT"); // 纯文本资源（无文件）
                    resource.setUrl(null);
                    resource.setFileName(null);
                    resource.setFileSize(null);
                }
                resource.setDuration(duration != null ? duration : 0L);
                resource.setDownloadCount(0);
                resource.setViewCount(0);

                // 处理标签
                if (tags != null && !tags.trim().isEmpty()) {
                    List<String> tagList = Arrays.asList(tags.split(","));
                    resource.setTags(tagList);
                } else {
                    resource.setTags(new ArrayList<>());
                }

                // 保存资源（关联用户，不绑定附件）
                Resource createdResource = resourceService.createResource(resource, userId);
                response.put("success", true);
                response.put("message", uploadResponse != null ? "文件上传并创建资源成功" : "创建资源成功");
                response.put("data", createdResource);
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "上传资源失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 创建纯文本资源
     * 
     * @param resource  资源对象（包含content字段）
     * @param userIdStr 用户ID（从请求头获取）
     * @return 包含创建结果的响应
     */
    @PostMapping("/text")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    @LogOperation(operationType = "CREATE", module = "RESOURCE", description = "创建文本资源")
    public Map<String, Object> createTextResource(
            @RequestBody Resource resource,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    // 忽略格式错误
                }
            }

            Resource createdResource = resourceService.createTextResource(resource, userId);
            response.put("success", true);
            response.put("message", "创建纯文本资源成功");
            response.put("data", createdResource);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建纯文本资源失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 根据学科和章节获取学习资源
     * 所有用户都可以访问（仅已发布的）
     * 
     * @param subject 学科领域
     * @param chapter 章节名称
     * @return 包含学习资源列表的响应
     */
    @GetMapping("/subject/{subject}/chapter/{chapter}")
    public Map<String, Object> getResourcesByChapter(
            @PathVariable String subject,
            @PathVariable String chapter) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Resource> resources = resourceService.getResourcesBySubjectAndChapter(subject, chapter);
            response.put("success", true);
            response.put("message", "获取学习资源成功");
            response.put("data", resources);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取学习资源失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 获取我的资源（教师查看自己发布的资源，包括草稿）
     * 
     * @param userIdStr 用户ID（从请求头获取）
     * @return 包含学习资源列表的响应
     */
    @GetMapping("/my-resources")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    public Map<String, Object> getMyResources(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    response.put("success", false);
                    response.put("message", "无效的用户ID");
                    return response;
                }
            } else {
                response.put("success", false);
                response.put("message", "缺少用户ID");
                return response;
            }

            List<Resource> resources = resourceService.getMyResources(userId);
            response.put("success", true);
            response.put("message", "获取我的资源成功");
            response.put("data", resources);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取我的资源失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 更新资源状态（发布/草稿）
     * 权限：教师只能更新自己发布的资源状态，管理员可以更新所有资源状态
     * 
     * @param id        资源ID
     * @param status    新状态（PUBLISHED/DRAFT）
     * @param userIdStr 用户ID（从请求头获取，用于权限检查）
     * @param userRole  用户角色（从请求头获取，用于权限检查）
     * @return 包含更新结果的响应
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    public Map<String, Object> updateResourceStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 解析用户ID
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    response.put("success", false);
                    response.put("message", "无效的用户ID");
                    return response;
                }
            } else {
                response.put("success", false);
                response.put("message", "缺少用户ID");
                return response;
            }

            // 验证状态值
            if (!"PUBLISHED".equals(status) && !"DRAFT".equals(status)) {
                response.put("success", false);
                response.put("message", "无效的状态值，必须是PUBLISHED或DRAFT");
                return response;
            }

            // 检查权限（需要先获取资源以检查创建者）
            Resource existingResource = resourceService.getResourceByIdForUpdate(id);
            if (existingResource == null) {
                response.put("success", false);
                response.put("message", "未找到指定的学习资源");
                return response;
            }

            if (!resourceService.canManageResource(existingResource, userId, userRole)) {
                response.put("success", false);
                response.put("message", "您没有权限修改此资源");
                return response;
            }

            boolean updated = resourceService.updateResourceStatus(id, status);
            if (updated) {
                response.put("success", true);
                response.put("message", "更新资源状态成功");
            } else {
                response.put("success", false);
                response.put("message", "更新失败");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新资源状态失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 获取指定学科的所有章节列表
     * 所有用户都可以访问
     * 
     * @param subject 学科领域
     * @return 包含章节列表的响应
     */
    @GetMapping("/chapters/{subject}")
    public Map<String, Object> getChaptersBySubject(@PathVariable String subject) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 定义章节映射（可以后续改为从数据库读取）
            Map<String, List<String>> subjectChapters = new HashMap<>();
            subjectChapters.put("数据结构", Arrays.asList("线性表", "栈和队列", "树与二叉树", "图", "查找", "排序"));
            subjectChapters.put("操作系统", Arrays.asList("进程管理", "内存管理", "文件系统", "设备管理", "死锁"));
            subjectChapters.put("计算机网络", Arrays.asList("物理层", "数据链路层", "网络层", "传输层", "应用层"));
            subjectChapters.put("计算机组成原理", Arrays.asList("数据表示", "运算器", "存储器", "指令系统", "CPU"));
            subjectChapters.put("算法设计与分析", Arrays.asList("排序算法", "查找算法", "图算法", "动态规划", "贪心算法"));
            subjectChapters.put("算法", Arrays.asList("排序算法", "查找算法", "图算法", "动态规划", "贪心算法"));

            List<String> chapters = subjectChapters.get(subject);
            if (chapters == null) {
                chapters = new ArrayList<>();
            }

            response.put("success", true);
            response.put("message", "获取章节列表成功");
            response.put("data", chapters);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取章节列表失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 管理员获取所有已发布资源（分页）
     * 权限：仅管理员可访问
     * 注意：只返回已发布的资源，不包括草稿
     * 
     * @param page 页码（从0开始，默认0）
     * @param size 每页数量（默认20）
     * @return 包含分页资源列表的响应
     */
    @GetMapping("/admin/all")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllPublishedResourcesForAdmin(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 验证分页参数
            if (page < 0) {
                response.put("success", false);
                response.put("message", "页码不能为负数");
                return ResponseEntity.badRequest().body(response);
            }
            if (size <= 0 || size > 100) {
                response.put("success", false);
                response.put("message", "每页大小必须在1-100之间");
                return ResponseEntity.badRequest().body(response);
            }

            // 尝试从Redis缓存获取
            @SuppressWarnings("unchecked")
            Map<String, Object> cachedPageData = cacheService != null
                    ? (Map<String, Object>) cacheService.getAdminResourcesCache(page, size)
                    : null;
            if (cachedPageData != null) {
                logger.debug("从Redis缓存获取管理员资源列表: page={}, size={}", page, size);
                response.put("success", true);
                response.put("message", "获取学习资源成功（缓存）");
                response.put("data", cachedPageData);
                return ResponseEntity.ok(response);
            }

            // 缓存未命中，从数据库查询
            logger.debug("缓存未命中，从数据库查询管理员资源列表: page={}, size={}", page, size);

            // 构建分页参数，按创建时间倒序
            Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
            Pageable pageable = PageRequest.of(page, size, sort);

            // 查询已发布的资源（不包括草稿）
            Page<Resource> resourcePage = resourceRepository.findByStatus("PUBLISHED", pageable);

            // 构建响应数据
            Map<String, Object> pageData = new HashMap<>();
            pageData.put("content", resourcePage.getContent());
            pageData.put("totalElements", resourcePage.getTotalElements());
            pageData.put("totalPages", resourcePage.getTotalPages());
            pageData.put("number", resourcePage.getNumber());
            pageData.put("size", resourcePage.getSize());
            pageData.put("first", resourcePage.isFirst());
            pageData.put("last", resourcePage.isLast());

            // 存入Redis缓存（5分钟过期）
            if (cacheService != null) {
                cacheService.setAdminResourcesCache(page, size, pageData);
                logger.info("管理员资源列表已存入Redis缓存: page={}, size={}, total={}",
                        page, size, resourcePage.getTotalElements());
            }

            response.put("success", true);
            response.put("message", "获取学习资源成功");
            response.put("data", pageData);

            logger.info("管理员获取已发布资源: page={}, size={}, total={}",
                    page, size, resourcePage.getTotalElements());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("管理员获取学习资源失败", e);
            response.put("success", false);
            response.put("message", "获取学习资源失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

}