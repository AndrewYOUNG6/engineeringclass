package com.example.computerscience.repository;

import com.example.computerscience.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 图片 Repository
 */
@Repository
public interface ImageRepository extends JpaRepository<Image, Long> {
}
