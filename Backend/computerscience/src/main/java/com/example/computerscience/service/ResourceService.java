package com.example.computerscience.service;

import com.example.computerscience.entity.Resource;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.ResourceRepository;
import com.example.computerscience.repository.UserRepository;
import com.example.computerscience.log.LogUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;

/**
 * 学习资源服务类
 * 使用TiDB数据库存储资源信息
 */
@Service
public class ResourceService {
    
    @Autowired
    private ResourceRepository resourceRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CacheService cacheService;
    
    @Autowired
    private ViewCountService viewCountService;
    
    private static final Logger logger = LogUtils.getLogger(ResourceService.class);

    /**
     * 获取所有学习资源（仅已发布的，供学生查看）
     * @return 学习资源列表
     */
    @SuppressWarnings("unchecked")
    public List<Resource> getAllResources() {
        LogUtils.methodStart(logger, "getAllResources");
        long startTime = System.currentTimeMillis();
        
        try {
            // 检查缓存
            String cacheKey = "all_published_resources";
            List<Resource> cachedResources = (List<Resource>) cacheService.get(cacheKey);
            if (cachedResources != null) {
                LogUtils.debug(logger, "从缓存获取已发布资源, 数量={}", cachedResources.size());
                return cachedResources;
            }
            
            // 缓存未命中，查询数据库（只查询已发布的资源）
            LogUtils.debug(logger, "缓存未命中，从数据库查询已发布资源");
            List<Resource> resources = resourceRepository.findByStatus("PUBLISHED");
            
            // 缓存结果
            cacheService.set(cacheKey, resources, 3600); // 1小时缓存
            LogUtils.info(logger, "获取已发布资源成功, 数量={}", resources.size());
            
            return resources;
        } finally {
            LogUtils.methodTime(logger, "getAllResources", startTime);
            LogUtils.methodEnd(logger, "getAllResources");
        }
    }

    /**
     * 获取所有学习资源（包括草稿，供管理员和教师查看）
     * @return 学习资源列表
     */
    @SuppressWarnings("unchecked")
    public List<Resource> getAllResourcesIncludingDrafts() {
        // 检查缓存
        String cacheKey = "all_resources_including_drafts";
        List<Resource> cachedResources = (List<Resource>) cacheService.get(cacheKey);
        if (cachedResources != null) {
            return cachedResources;
        }
        
        // 缓存未命中，查询数据库（所有资源）
        List<Resource> resources = resourceRepository.findAll();
        
        // 缓存结果
        cacheService.set(cacheKey, resources, 3600); // 1小时缓存
        
        return resources;
    }

    /**
     * 分页获取所有学习资源
     * @param pageable 分页参数
     * @return 分页资源列表
     */
    public Page<Resource> getResources(Pageable pageable) {
        return resourceRepository.findAll(pageable);
    }

    /**
     * 根据学科领域获取学习资源（仅已发布的）
     * @param subject 学科领域
     * @return 学习资源列表
     */
    public List<Resource> getResourcesBySubject(String subject) {
        return resourceRepository.findBySubjectAndStatus(subject, "PUBLISHED");
    }
    
    /**
     * 根据学科领域和章节获取学习资源（仅已发布的）
     * @param subject 学科领域
     * @param chapter 章节名称
     * @return 学习资源列表
     */
    public List<Resource> getResourcesBySubjectAndChapter(String subject, String chapter) {
        return resourceRepository.findBySubjectAndChapterAndStatus(subject, chapter, "PUBLISHED");
    }
    
    /**
     * 根据学科领域和章节获取学习资源（包括草稿，供管理员和教师查看）
     * @param subject 学科领域
     * @param chapter 章节名称
     * @return 学习资源列表
     */
    public List<Resource> getResourcesBySubjectAndChapterIncludingDrafts(String subject, String chapter) {
        return resourceRepository.findBySubjectAndChapter(subject, chapter);
    }

    /**
     * 根据资源类型获取学习资源
     * @param type 资源类型
     * @return 学习资源列表
     */
    public List<Resource> getResourcesByType(String type) {
        return resourceRepository.findByType(type);
    }

    /**
     * 根据ID获取学习资源（用于查看，会自动统计点击量）
     * @param id 资源ID
     * @param userId 用户ID（可为null）
     * @param userIp 用户IP（用于未登录用户去重）
     * @return 学习资源
     */
    public Resource getResourceById(Long id, Long userId, String userIp) {
        LogUtils.debug(logger, "获取资源: resourceId={}, userId={}, userIp={}", id, userId, userIp);
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isPresent()) {
            Resource resource = optional.get();
            // 使用 ViewCountService 统计点击量（Redis防重复 + 异步更新）
            viewCountService.incrementResourceViewCount(id, userId, userIp);
            LogUtils.info(logger, "获取资源成功: resourceId={}, title={}, userId={}", 
                id, resource.getTitle(), userId);
            return resource;
        }
        LogUtils.warn(logger, "资源不存在: resourceId={}", id);
        return null;
    }
    
    /**
     * 根据ID获取学习资源（不统计点击量，用于内部调用）
     * @param id 资源ID
     * @return 学习资源
     */
    public Resource getResourceByIdForView(Long id) {
        Optional<Resource> optional = resourceRepository.findById(id);
        return optional.orElse(null);
    }
        
    /**
     * 根据ID获取学习资源（用于更新/删除操作，会加载 createdBy 字段）
     * @param id 资源ID
     * @return 学习资源
     */
    @Transactional
    public Resource getResourceByIdForUpdate(Long id) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isPresent()) {
            Resource resource = optional.get();
            // 强制加载 createdBy 字段（用于权限检查）
            if (resource.getCreatedBy() != null) {
                resource.getCreatedBy().getId(); // 触发懒加载
            }
        return resource;
        }
        return null;
    }

    /**
     * 根据学科领域和资源类型获取学习资源
     * @param subject 学科领域
     * @param type 资源类型
     * @return 学习资源列表
     */
    public List<Resource> getResourcesBySubjectAndType(String subject, String type) {
        return resourceRepository.findBySubjectAndType(subject, type);
    }

    /**
     * 搜索学习资源
     * @param keyword 搜索关键词
     * @return 匹配的学习资源列表
     */
    public List<Resource> searchResources(String keyword) {
        return resourceRepository.searchByKeyword(keyword);
    }

    /**
     * 创建学习资源
     * @param resource 资源对象
     * @param createdById 创建者ID（可选）
     * @return 创建的资源
     */
    @Transactional
    public Resource createResource(Resource resource, Long createdById) {
        LogUtils.methodStart(logger, "createResource");
        long startTime = System.currentTimeMillis();
        
        try {
            LogUtils.info(logger, "创建资源: title={}, subject={}, createdById={}", 
                resource.getTitle(), resource.getSubject(), createdById);
            
            // 设置创建者
            if (createdById != null && createdById > 0) {
                Optional<User> user = userRepository.findById(createdById);
                user.ifPresent(resource::setCreatedBy);
            }
            
            // 设置默认值
            if (resource.getDownloadCount() == null) {
                resource.setDownloadCount(0);
            }
            if (resource.getViewCount() == null) {
                resource.setViewCount(0);
            }
            if (resource.getDuration() == null) {
                resource.setDuration(0L);
            }
            if (resource.getTags() == null) {
                resource.setTags(new java.util.ArrayList<>());
            }
            
            // 保存到数据库
            Resource saved = resourceRepository.save(resource);
            
            // 清除缓存
            clearResourceCache();
            
            LogUtils.info(logger, "资源创建成功: resourceId={}, title={}, createdById={}", 
                saved.getId(), saved.getTitle(), createdById);
            
            return saved;
        } catch (Exception e) {
            LogUtils.error(logger, "创建资源失败: title={}, createdById={}", 
                resource.getTitle(), createdById, e);
            throw e;
        } finally {
            LogUtils.methodTime(logger, "createResource", startTime);
            LogUtils.methodEnd(logger, "createResource");
        }
    }

    /**
     * 更新学习资源
     * @param id 资源ID
     * @param updatedResource 更新的资源对象
     * @return 更新后的资源，如果不存在则返回null
     */
    @Transactional
    public Resource updateResource(Long id, Resource updatedResource) {
        if (id == null || id <= 0) {
            return null;
        }
        
        Optional<Resource> optional = resourceRepository.findById(id);
        if (!optional.isPresent()) {
            return null;
        }
        
        Resource existing = optional.get();
        
        // 更新字段（只更新非空字段）
        if (updatedResource.getTitle() != null) {
            existing.setTitle(updatedResource.getTitle());
        }
        if (updatedResource.getDescription() != null) {
            existing.setDescription(updatedResource.getDescription());
        }
        if (updatedResource.getSubject() != null) {
            existing.setSubject(updatedResource.getSubject());
        }
        if (updatedResource.getChapter() != null) {
            existing.setChapter(updatedResource.getChapter());
        }
        if (updatedResource.getType() != null) {
            existing.setType(updatedResource.getType());
        }
        if (updatedResource.getResourceMode() != null) {
            existing.setResourceMode(updatedResource.getResourceMode());
        }
        if (updatedResource.getContent() != null) {
            existing.setContent(updatedResource.getContent());
        }
        if (updatedResource.getStatus() != null) {
            existing.setStatus(updatedResource.getStatus());
        }
        if (updatedResource.getDifficulty() != null) {
            existing.setDifficulty(updatedResource.getDifficulty());
        }
        if (updatedResource.getUrl() != null) {
            existing.setUrl(updatedResource.getUrl());
        }
        if (updatedResource.getFileName() != null) {
            existing.setFileName(updatedResource.getFileName());
        }
        if (updatedResource.getFileSize() != null) {
            existing.setFileSize(updatedResource.getFileSize());
        }
        if (updatedResource.getDuration() != null) {
            existing.setDuration(updatedResource.getDuration());
        }
        if (updatedResource.getTags() != null) {
            existing.setTags(updatedResource.getTags());
        }
        
        // 保存更新
        Resource saved = resourceRepository.save(existing);
        
        // 清除缓存
        clearResourceCache();
        
        return saved;
    }

    /**
     * 删除学习资源
     * @param id 资源ID
     * @return 是否删除成功
     */
    @Transactional
    public boolean deleteResource(Long id) {
        if (id == null || id <= 0) {
            return false;
        }
        
        if (resourceRepository.existsById(id)) {
            resourceRepository.deleteById(id);
            // 清除缓存
            clearResourceCache();
            return true;
        }
        return false;
    }

    /**
     * 增加下载次数（同步方法，保留用于兼容）
     * @param id 资源ID
     */
    @Transactional
    public void incrementDownloadCount(Long id) {
        if (id != null && id > 0) {
            resourceRepository.incrementDownloadCount(id);
        }
    }

    /**
     * 增加下载次数（异步）
     * @param id 资源ID
     * @param userId 用户ID（可为null）
     * @param userIp 用户IP
     */
    public void incrementDownloadCount(Long id, Long userId, String userIp) {
        viewCountService.incrementResourceDownloadCount(id, userId, userIp);
    }

    /**
     * 获取热门资源（按浏览次数，仅已发布的资源）
     * 使用Redis缓存热门资源列表，减少数据库查询
     * @param limit 返回数量
     * @return 热门资源列表
     */
    @SuppressWarnings("unchecked")
    public List<Resource> getPopularResources(int limit) {
        // 先尝试从Redis获取缓存
        Object cached = cacheService.getPopularResourcesCache();
        if (cached != null) {
            logger.info("========== 从Redis缓存获取热门资源列表 ==========");
            return (List<Resource>) cached;
        }
        
        // 缓存未命中，从数据库查询
        logger.info("========== 缓存未命中，从数据库查询热门资源 ==========");
        List<Resource> resources = resourceRepository.findByStatusOrderByViewCountDesc("PUBLISHED")
                .stream()
                .limit(limit)
                .collect(java.util.stream.Collectors.toList());
        
        // 存入Redis缓存（30分钟过期）
        cacheService.setPopularResourcesCache(resources);
        logger.info("========== 热门资源列表已存入Redis缓存，数量={} ==========", resources.size());
        
        return resources;
    }

    /**
     * 获取最新资源
     * @param limit 返回数量
     * @return 最新资源列表
     */
    public List<Resource> getLatestResources(int limit) {
        return resourceRepository.findTop10ByOrderByCreatedAtDesc()
                .stream()
                .limit(limit)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 获取我的资源（教师查看自己发布的资源，包括草稿）
     * @param userId 用户ID
     * @return 资源列表
     */
    public List<Resource> getMyResources(Long userId) {
        if (userId == null || userId <= 0) {
            return new java.util.ArrayList<>();
        }
        return resourceRepository.findByCreatedByIdOrderByCreatedAtDesc(userId);
    }
    
    /**
     * 更新资源状态（发布/草稿）
     * @param id 资源ID
     * @param status 新状态
     * @return 是否更新成功
     */
    @Transactional
    public boolean updateResourceStatus(Long id, String status) {
        if (id == null || id <= 0 || status == null) {
            return false;
        }
        
        Optional<Resource> optional = resourceRepository.findById(id);
        if (!optional.isPresent()) {
            return false;
        }
        
        Resource resource = optional.get();
        resource.setStatus(status);
        resourceRepository.save(resource);
        
        // 清除缓存
        clearResourceCache();
        
        return true;
    }
    
    /**
     * 检查用户是否有权限管理资源
     * @param resource 资源对象
     * @param userId 用户ID
     * @param userRole 用户角色
     * @return 是否有权限
     */
    public boolean canManageResource(Resource resource, Long userId, String userRole) {
        if (resource == null || userId == null) {
            return false;
        }
        
        // 管理员可以管理所有资源
        if ("ADMIN".equalsIgnoreCase(userRole) || "ROLE_ADMIN".equalsIgnoreCase(userRole)) {
            return true;
        }
        
        // 教师只能管理自己发布的资源
        if ("TEACHER".equalsIgnoreCase(userRole) || 
            "INSTRUCTOR".equalsIgnoreCase(userRole) || 
            "ROLE_TEACHER".equalsIgnoreCase(userRole)) {
            try {
                // 处理懒加载的 createdBy 字段
                User createdBy = resource.getCreatedBy();
                if (createdBy == null) {
                    // 如果 createdBy 为 null，尝试从数据库查询
                    Resource fullResource = resourceRepository.findById(resource.getId()).orElse(null);
                    if (fullResource != null) {
                        createdBy = fullResource.getCreatedBy();
                    }
                }
                
                // 检查是否是资源创建者
                return createdBy != null && createdBy.getId().equals(userId);
            } catch (Exception e) {
                // 如果获取 createdBy 失败，返回 false
                return false;
            }
        }
        
        // 学生没有管理权限
        return false;
    }
    
    /**
     * 创建纯文本资源
     * @param resource 资源对象（包含content字段）
     * @param createdById 创建者ID
     * @return 创建的资源
     */
    @Transactional
    public Resource createTextResource(Resource resource, Long createdById) {
        // 设置资源模式为TEXT
        resource.setResourceMode("TEXT");
        // 如果没有设置类型，默认为text
        if (resource.getType() == null || resource.getType().isEmpty()) {
            resource.setType("text");
        }
        // 如果没有设置状态，默认为PUBLISHED
        if (resource.getStatus() == null || resource.getStatus().isEmpty()) {
            resource.setStatus("PUBLISHED");
        }
        
        return createResource(resource, createdById);
    }
    
    /**
     * 清除资源相关缓存
     */
    private void clearResourceCache() {
        cacheService.delete("all_resources");
        cacheService.delete("all_published_resources");
        cacheService.delete("all_resources_including_drafts");
    }
}
