package com.example.computerscience.service;

import com.example.computerscience.entity.Carousel;
import com.example.computerscience.repository.CarouselRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 轮播图服务类
 */
@Service
public class CarouselService {
    
    private static final Logger logger = LoggerFactory.getLogger(CarouselService.class);
    
    @Autowired
    private CarouselRepository carouselRepository;
    
    @Autowired(required = false)
    private CacheService cacheService;
    
    /**
     * 获取所有启用的轮播图
     * 使用 Redis 缓存提升性能
     */
    @SuppressWarnings("unchecked")
    public List<Carousel> getActiveCarousels() {
        // 1. 先尝试从 Redis 缓存获取
        List<Carousel> cachedCarousels = (List<Carousel>) cacheService.getActiveCarouselsCache();
        if (cachedCarousels != null) {
            logger.debug("从Redis缓存获取启用的轮播图，数量={}", cachedCarousels.size());
            return cachedCarousels;
        }
        
        // 2. 缓存未命中，从数据库查询
        logger.debug("缓存未命中，从数据库查询启用的轮播图");
        List<Carousel> carousels = carouselRepository.findByIsActiveTrueOrderByOrderIndexAsc();
        
        // 3. 存入 Redis 缓存（2小时过期，轮播图变化不频繁）
        if (cacheService != null) {
            cacheService.setActiveCarouselsCache(carousels);
            logger.info("启用的轮播图已存入Redis缓存，数量={}", carousels.size());
        }
        
        return carousels;
    }
    
    /**
     * 获取所有轮播图（包括未启用的）
     */
    public List<Carousel> getAllCarousels() {
        return carouselRepository.findAllByOrderByOrderIndexAsc();
    }
    
    /**
     * 根据ID获取轮播图
     */
    public Optional<Carousel> getCarouselById(Long id) {
        return carouselRepository.findById(id);
    }
    
    /**
     * 创建轮播图
     */
    @Transactional
    public Carousel createCarousel(Carousel carousel) {
        // 如果没有指定排序索引，设置为最大值+1
        if (carousel.getOrderIndex() == null) {
            List<Carousel> allCarousels = carouselRepository.findAllByOrderByOrderIndexAsc();
            int maxOrder = allCarousels.stream()
                    .mapToInt(Carousel::getOrderIndex)
                    .max()
                    .orElse(0);
            carousel.setOrderIndex(maxOrder + 1);
        }
        Carousel saved = carouselRepository.save(carousel);
        
        // 清除轮播图缓存
        if (cacheService != null && saved.getIsActive() != null && saved.getIsActive()) {
            cacheService.deleteActiveCarouselsCache();
            logger.info("轮播图创建，已清除轮播图缓存");
        }
        
        return saved;
    }
    
    /**
     * 更新轮播图
     */
    @Transactional
    public Carousel updateCarousel(Long id, Carousel carousel) {
        Optional<Carousel> existingCarouselOpt = carouselRepository.findById(id);
        if (existingCarouselOpt.isEmpty()) {
            throw new RuntimeException("轮播图不存在");
        }
        
        Carousel existingCarousel = existingCarouselOpt.get();
        if (carousel.getUrl() != null) {
            existingCarousel.setUrl(carousel.getUrl());
        }
        if (carousel.getTitle() != null) {
            existingCarousel.setTitle(carousel.getTitle());
        }
        if (carousel.getDescription() != null) {
            existingCarousel.setDescription(carousel.getDescription());
        }
        if (carousel.getLinkUrl() != null) {
            existingCarousel.setLinkUrl(carousel.getLinkUrl());
        }
        if (carousel.getOrderIndex() != null) {
            existingCarousel.setOrderIndex(carousel.getOrderIndex());
        }
        if (carousel.getIsActive() != null) {
            existingCarousel.setIsActive(carousel.getIsActive());
        }
        
        Carousel saved = carouselRepository.save(existingCarousel);
        
        // 清除轮播图缓存（如果状态改变或内容改变）
        if (cacheService != null) {
            cacheService.deleteActiveCarouselsCache();
            logger.info("轮播图更新，已清除轮播图缓存: carouselId={}", id);
        }
        
        return saved;
    }
    
    /**
     * 删除轮播图
     */
    @Transactional
    public void deleteCarousel(Long id) {
        // 清除轮播图缓存
        if (cacheService != null) {
            cacheService.deleteActiveCarouselsCache();
            logger.info("轮播图删除，已清除轮播图缓存: carouselId={}", id);
        }
        carouselRepository.deleteById(id);
    }
    
    /**
     * 更新轮播图排序
     */
    @Transactional
    public void updateCarouselOrder(List<Long> carouselIds) {
        for (int i = 0; i < carouselIds.size(); i++) {
            Optional<Carousel> carouselOpt = carouselRepository.findById(carouselIds.get(i));
            if (carouselOpt.isPresent()) {
                Carousel carousel = carouselOpt.get();
                carousel.setOrderIndex(i + 1);
                carouselRepository.save(carousel);
            }
        }
        
        // 清除轮播图缓存
        if (cacheService != null) {
            cacheService.deleteActiveCarouselsCache();
            logger.info("轮播图排序更新，已清除轮播图缓存");
        }
    }
}

