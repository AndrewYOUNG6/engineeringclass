package com.example.computerscience.service;

import com.example.computerscience.entity.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 学习资源服务类
 */
@Service
public class ResourceService {
    // 模拟数据库存储
    private static final List<Resource> resourceDatabase = new ArrayList<>();
    
    @Autowired
    private CacheService cacheService;

    // 初始化一些测试数据
    static {
        resourceDatabase.add(new Resource(1L, "数据结构导论 - 基础数据结构总览与核心概念详解", 
            "数据结构是计算机科学的基础，本课程将介绍各种基础数据结构的概念和应用", 
            "数据结构", "video", "初级", "/resources/video/1", 90L, 1024, 2150, 
            Arrays.asList("数据结构", "基础", "导论")));
        
        resourceDatabase.add(new Resource(2L, "线索二叉树与二叉树非递归遍历专题讲解", 
            "深入讲解线索二叉树的概念和应用，以及二叉树的非递归遍历算法实现", 
            "数据结构", "video", "中级", "/resources/video/2", 120L, 864, 1862, 
            Arrays.asList("二叉树", "遍历", "线索二叉树")));
        
        resourceDatabase.add(new Resource(3L, "图论算法实战：最短路径、最小生成树解题思路", 
            "通过实际案例讲解图论中的经典算法，包括最短路径和最小生成树问题", 
            "数据结构", "video", "高级", "/resources/video/3", 180L, 726, 1560, 
            Arrays.asList("图论", "最短路径", "最小生成树")));
        
        resourceDatabase.add(new Resource(4L, "排序算法大比拼：从插入排序到堆排序的全面解析", 
            "详细解析各种排序算法的原理和实现，比较它们的时间复杂度和适用场景", 
            "数据结构", "document", "中级", "/resources/document/4", 108L, 920, 1890, 
            Arrays.asList("排序", "算法比较", "时间复杂度")));
        
        resourceDatabase.add(new Resource(5L, "2023考研数据结构真题解析 - 清华大学", 
            "清华大学2023年考研数据结构真题详细解析，帮助考生掌握解题思路", 
            "数据结构", "exercise", "高级", "/resources/exercise/5", 72L, 1054, 2560, 
            Arrays.asList("真题", "清华大学", "考研")));
        
        resourceDatabase.add(new Resource(6L, "内部排序算法的性能比较与应用场景分析", 
            "分析各种内部排序算法的性能特点，探讨在不同场景下的应用选择", 
            "数据结构", "video", "中级", "/resources/video/6", 90L, 832, 1720, 
            Arrays.asList("排序", "性能分析", "应用场景")));
    }

    /**
     * 获取所有学习资源
     * @return 学习资源列表
     */
    public List<Resource> getAllResources() {
        // 检查缓存
        String cacheKey = "all_resources";
        List<Resource> cachedResources = (List<Resource>) cacheService.get(cacheKey);
        if (cachedResources != null) {
            return cachedResources;
        }
        
        // 缓存未命中，查询数据库
        List<Resource> resources = new ArrayList<>(resourceDatabase);
        
        // 缓存结果
        cacheService.set(cacheKey, resources, 3600); // 1小时缓存
        
        return resources;
    }

    /**
     * 根据学科领域获取学习资源
     * @param subject 学科领域
     * @return 学习资源列表
     */
    public List<Resource> getResourcesBySubject(String subject) {
        return resourceDatabase.stream()
                .filter(resource -> resource.getSubject().equals(subject))
                .collect(Collectors.toList());
    }

    /**
     * 根据资源类型获取学习资源
     * @param type 资源类型
     * @return 学习资源列表
     */
    public List<Resource> getResourcesByType(String type) {
        return resourceDatabase.stream()
                .filter(resource -> resource.getType().equals(type))
                .collect(Collectors.toList());
    }

    /**
     * 根据ID获取学习资源
     * @param id 资源ID
     * @return 学习资源
     */
    public Resource getResourceById(Long id) {
        // 检查缓存
        Resource cachedResource = (Resource) cacheService.getResourceCache(id);
        if (cachedResource != null) {
            return cachedResource;
        }
        
        // 缓存未命中，查询数据库
        Resource resource = resourceDatabase.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElse(null);
        
        // 如果找到资源，缓存它
        if (resource != null) {
            cacheService.setResourceCache(id, resource);
        }
        
        return resource;
    }

    /**
     * 根据学科领域和资源类型获取学习资源
     * @param subject 学科领域
     * @param type 资源类型
     * @return 学习资源列表
     */
    public List<Resource> getResourcesBySubjectAndType(String subject, String type) {
        return resourceDatabase.stream()
                .filter(resource -> resource.getSubject().equals(subject) && resource.getType().equals(type))
                .collect(Collectors.toList());
    }

    /**
     * 搜索学习资源
     * @param keyword 搜索关键词
     * @return 匹配的学习资源列表
     */
    public List<Resource> searchResources(String keyword) {
        return resourceDatabase.stream()
                .filter(resource -> 
                    resource.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                    resource.getDescription().toLowerCase().contains(keyword.toLowerCase()) ||
                    resource.getTags().stream().anyMatch(tag -> tag.toLowerCase().contains(keyword.toLowerCase()))
                )
                .collect(Collectors.toList());
    }
}