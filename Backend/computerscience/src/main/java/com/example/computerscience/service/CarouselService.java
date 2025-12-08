package com.example.computerscience.service;

import com.example.computerscience.entity.Carousel;
import com.example.computerscience.repository.CarouselRepository;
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
    
    @Autowired
    private CarouselRepository carouselRepository;
    
    /**
     * 获取所有启用的轮播图
     */
    public List<Carousel> getActiveCarousels() {
        return carouselRepository.findByIsActiveTrueOrderByOrderIndexAsc();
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
        return carouselRepository.save(carousel);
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
        
        return carouselRepository.save(existingCarousel);
    }
    
    /**
     * 删除轮播图
     */
    @Transactional
    public void deleteCarousel(Long id) {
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
    }
}

