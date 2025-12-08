package com.example.computerscience.controller;

import com.example.computerscience.entity.Carousel;
import com.example.computerscience.service.CarouselService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 轮播图控制器
 */
@RestController
@RequestMapping("/api/carousel")
public class CarouselController {
    
    @Autowired
    private CarouselService carouselService;
    
    /**
     * 获取所有启用的轮播图（公开接口）
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getCarousels() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Carousel> carousels = carouselService.getActiveCarousels();
            response.put("success", true);
            response.put("message", "获取轮播图成功");
            response.put("data", carousels);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取轮播图失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 创建轮播图（需要教师或管理员权限）
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    public ResponseEntity<Map<String, Object>> createCarousel(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Carousel carousel = new Carousel();
            carousel.setUrl((String) request.get("url"));
            carousel.setTitle((String) request.get("title"));
            carousel.setDescription((String) request.get("description"));
            carousel.setLinkUrl((String) request.get("linkUrl"));
            if (request.get("order") != null) {
                carousel.setOrderIndex(((Number) request.get("order")).intValue());
            }
            carousel.setIsActive(true);
            
            Carousel savedCarousel = carouselService.createCarousel(carousel);
            
            response.put("success", true);
            response.put("message", "创建轮播图成功");
            response.put("data", savedCarousel);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建轮播图失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 更新轮播图（需要教师或管理员权限）
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    public ResponseEntity<Map<String, Object>> updateCarousel(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Carousel carousel = new Carousel();
            if (request.get("url") != null) {
                carousel.setUrl((String) request.get("url"));
            }
            if (request.get("title") != null) {
                carousel.setTitle((String) request.get("title"));
            }
            if (request.get("description") != null) {
                carousel.setDescription((String) request.get("description"));
            }
            if (request.get("linkUrl") != null) {
                carousel.setLinkUrl((String) request.get("linkUrl"));
            }
            if (request.get("orderIndex") != null) {
                carousel.setOrderIndex(((Number) request.get("orderIndex")).intValue());
            }
            if (request.get("isActive") != null) {
                carousel.setIsActive((Boolean) request.get("isActive"));
            }
            
            Carousel updatedCarousel = carouselService.updateCarousel(id, carousel);
            
            response.put("success", true);
            response.put("message", "更新轮播图成功");
            response.put("data", updatedCarousel);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新轮播图失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 删除轮播图（需要教师或管理员权限）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteCarousel(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            carouselService.deleteCarousel(id);
            response.put("success", true);
            response.put("message", "删除轮播图成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除轮播图失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 更新轮播图排序（需要教师或管理员权限）
     */
    @PutMapping("/order")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    public ResponseEntity<Map<String, Object>> updateCarouselOrder(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> orders = (List<Map<String, Object>>) request.get("orders");
            List<Long> carouselIds = orders.stream()
                    .map(order -> ((Number) order.get("id")).longValue())
                    .collect(java.util.stream.Collectors.toList());
            
            carouselService.updateCarouselOrder(carouselIds);
            
            response.put("success", true);
            response.put("message", "更新排序成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新排序失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}

