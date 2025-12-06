package com.example.computerscience.repository;

import com.example.computerscience.entity.ForbiddenKeyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 禁用关键词Repository
 */
@Repository
public interface ForbiddenKeywordRepository extends JpaRepository<ForbiddenKeyword, Long> {
    
    /**
     * 查找所有启用的关键词
     * @return 启用的关键词列表
     */
    List<ForbiddenKeyword> findByIsActiveTrue();
    
    /**
     * 根据关键词内容查找（不区分大小写）
     * @param keyword 关键词
     * @return 关键词对象
     */
    ForbiddenKeyword findByKeywordIgnoreCase(String keyword);
    
    /**
     * 检查关键词是否存在（不区分大小写）
     * @param keyword 关键词
     * @return 是否存在
     */
    boolean existsByKeywordIgnoreCase(String keyword);
}

