package com.example.computerscience.service;

import com.example.computerscience.entity.ForbiddenKeyword;
import com.example.computerscience.repository.ForbiddenKeywordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 关键词过滤服务
 */
@Service
public class KeywordFilterService {
    
    private static final Logger logger = LoggerFactory.getLogger(KeywordFilterService.class);
    
    @Autowired
    private ForbiddenKeywordRepository forbiddenKeywordRepository;
    
    // 缓存启用的关键词列表，提高性能
    private List<String> activeKeywords = new ArrayList<>();
    
    /**
     * 初始化时加载所有启用的关键词到内存
     */
    @PostConstruct
    public void init() {
        try {
            refreshKeywords();
            logger.info("关键词过滤服务初始化成功，加载了 {} 个关键词", activeKeywords.size());
            if (activeKeywords.isEmpty()) {
                logger.warn("警告：关键词列表为空！请检查数据库表 forbidden_keywords 是否存在并包含数据。");
            }
        } catch (Exception e) {
            logger.error("关键词过滤服务初始化失败: {}", e.getMessage(), e);
            logger.warn("关键词过滤功能可能无法正常工作，请检查数据库连接和表结构");
        }
    }
    
    /**
     * 刷新关键词缓存（当关键词列表更新时调用）
     */
    public void refreshKeywords() {
        try {
            List<ForbiddenKeyword> keywords = forbiddenKeywordRepository.findByIsActiveTrue();
            activeKeywords = keywords.stream()
                    .map(ForbiddenKeyword::getKeyword)
                    .collect(Collectors.toList());
            logger.info("关键词缓存已刷新，当前有 {} 个启用的关键词", activeKeywords.size());
        } catch (Exception e) {
            logger.error("刷新关键词缓存失败: {}", e.getMessage(), e);
            // 如果刷新失败，保持原有缓存，避免清空导致过滤失效
        }
    }
    
    /**
     * 检查文本中是否包含禁用关键词
     * @param text 要检查的文本
     * @return 如果包含禁用关键词返回true，否则返回false
     */
    public boolean containsForbiddenKeyword(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        
        // 转换为小写进行不区分大小写的匹配
        String lowerText = text.toLowerCase();
        
        for (String keyword : activeKeywords) {
            if (lowerText.contains(keyword.toLowerCase())) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 查找文本中包含的所有禁用关键词
     * @param text 要检查的文本
     * @return 找到的禁用关键词列表
     */
    public List<String> findForbiddenKeywords(String text) {
        List<String> foundKeywords = new ArrayList<>();
        
        if (text == null || text.trim().isEmpty()) {
            return foundKeywords;
        }
        
        // 如果关键词列表为空，记录警告但继续执行（避免阻塞）
        if (activeKeywords.isEmpty()) {
            logger.warn("关键词列表为空，无法进行过滤检查。文本内容: {}", text.substring(0, Math.min(50, text.length())));
            return foundKeywords;
        }
        
        // 转换为小写进行不区分大小写的匹配
        String lowerText = text.toLowerCase();
        
        for (String keyword : activeKeywords) {
            if (keyword != null && !keyword.trim().isEmpty()) {
                if (lowerText.contains(keyword.toLowerCase())) {
                    foundKeywords.add(keyword);
                    logger.debug("检测到敏感词: {} 在文本中", keyword);
                }
            }
        }
        
        if (!foundKeywords.isEmpty()) {
            logger.info("文本包含 {} 个敏感词: {}", foundKeywords.size(), foundKeywords);
        }
        
        return foundKeywords;
    }
    
    /**
     * 获取所有启用的关键词列表
     * @return 关键词列表
     */
    public List<String> getAllActiveKeywords() {
        return new ArrayList<>(activeKeywords);
    }
}

