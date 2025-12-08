package com.example.computerscience.repository;

import com.example.computerscience.entity.Carousel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 轮播图Repository
 */
@Repository
public interface CarouselRepository extends JpaRepository<Carousel, Long> {
    
    /**
     * 查找所有启用的轮播图，按排序索引升序排列
     */
    List<Carousel> findByIsActiveTrueOrderByOrderIndexAsc();
    
    /**
     * 查找所有轮播图，按排序索引升序排列
     */
    List<Carousel> findAllByOrderByOrderIndexAsc();
}

