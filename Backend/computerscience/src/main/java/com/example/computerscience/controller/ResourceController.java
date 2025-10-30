package com.example.computerscience.controller;

import com.example.computerscience.annotation.RequiresPermission;
import com.example.computerscience.entity.Resource;
import com.example.computerscience.service.ResourceService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学习资源控制器类
 */
@RestController
@RequestMapping("/api/resources")
@CrossOrigin(origins = "*")
public class ResourceController {
    
    private final ResourceService resourceService = new ResourceService();

    /**
     * 获取所有学习资源
     * @return 包含学习资源列表的响应
     */
    @GetMapping
    @RequiresPermission(resource = "/api/resources", action = "READ")
    public Map<String, Object> getAllResources() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Resource> resources = resourceService.getAllResources();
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
     * 根据学科领域获取学习资源
     * @param subject 学科领域
     * @return 包含学习资源列表的响应
     */
    @GetMapping("/subject/{subject}")
    @RequiresPermission(resource = "/api/resources/subject", action = "READ")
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
     * @param type 资源类型
     * @return 包含学习资源列表的响应
     */
    @GetMapping("/type/{type}")
    @RequiresPermission(resource = "/api/resources/type", action = "READ")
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
     * @param subject 学科领域
     * @param type 资源类型
     * @return 包含学习资源列表的响应
     */
    @GetMapping("/subject/{subject}/type/{type}")
    @RequiresPermission(resource = "/api/resources/subject/type", action = "READ")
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
     * @param keyword 搜索关键词
     * @return 包含匹配学习资源列表的响应
     */
    @GetMapping("/search")
    @RequiresPermission(resource = "/api/resources/search", action = "READ")
    public Map<String, Object> searchResources(@RequestParam String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Resource> resources = resourceService.searchResources(keyword);
            response.put("success", true);
            response.put("message", "搜索学习资源成功");
            response.put("data", resources);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "搜索学习资源失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 根据ID获取学习资源
     * @param id 资源ID
     * @return 包含学习资源的响应
     */
    @GetMapping("/{id}")
    @RequiresPermission(resource = "/api/resources/id", action = "READ")
    public Map<String, Object> getResourceById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Resource resource = resourceService.getResourceById(id);
            if (resource != null) {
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
}