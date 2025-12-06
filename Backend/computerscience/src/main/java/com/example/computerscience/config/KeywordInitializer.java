package com.example.computerscience.config;

import com.example.computerscience.entity.ForbiddenKeyword;
import com.example.computerscience.repository.ForbiddenKeywordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 关键词初始化器
 * 在应用启动时自动检查并初始化关键词数据
 */
@Component
@Order(1) // 确保在其他组件之前执行
public class KeywordInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(KeywordInitializer.class);
    
    @Autowired
    private ForbiddenKeywordRepository forbiddenKeywordRepository;
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("开始检查关键词数据...");
        
        long count = forbiddenKeywordRepository.count();
        logger.info("当前数据库中有 {} 个关键词", count);
        
        if (count == 0) {
            logger.warn("关键词表为空，开始初始化默认关键词...");
            initializeDefaultKeywords();
        } else {
            logger.info("关键词数据已存在，跳过初始化");
        }
    }
    
    /**
     * 初始化默认关键词
     */
    private void initializeDefaultKeywords() {
        List<KeywordData> defaultKeywords = Arrays.asList(
            // 违法违禁内容
            new KeywordData("违法", "禁止发布违法内容"),
            new KeywordData("违禁", "禁止发布违禁内容"),
            new KeywordData("犯罪", "禁止发布犯罪相关内容"),
            new KeywordData("毒品", "禁止发布毒品相关内容"),
            new KeywordData("赌博", "禁止发布赌博相关内容"),
            new KeywordData("色情", "禁止发布色情内容"),
            new KeywordData("暴力", "禁止发布暴力内容"),
            new KeywordData("恐怖", "禁止发布恐怖主义相关内容"),
            new KeywordData("诈骗", "禁止发布诈骗相关内容"),
            new KeywordData("传销", "禁止发布传销相关内容"),
            new KeywordData("非法", "禁止发布非法内容"),
            new KeywordData("违禁品", "禁止发布违禁品相关内容"),
            // 反党反政府内容
            new KeywordData("反党", "禁止发布反党内容"),
            new KeywordData("反政府", "禁止发布反政府内容"),
            new KeywordData("颠覆", "禁止发布颠覆国家政权相关内容"),
            new KeywordData("分裂", "禁止发布分裂国家相关内容"),
            new KeywordData("反动", "禁止发布反动内容"),
            new KeywordData("政治敏感", "禁止发布政治敏感内容"),
            // 其他不良内容
            new KeywordData("广告", "禁止发布广告内容"),
            new KeywordData("垃圾", "禁止发布垃圾信息"),
            new KeywordData("恶意", "禁止发布恶意内容"),
            new KeywordData("诽谤", "禁止发布诽谤内容"),
            new KeywordData("造谣", "禁止发布造谣内容"),
            new KeywordData("虚假", "禁止发布虚假信息"),
            new KeywordData("欺诈", "禁止发布欺诈内容"),
            new KeywordData("骚扰", "禁止发布骚扰内容"),
            new KeywordData("歧视", "禁止发布歧视性内容"),
            new KeywordData("仇恨", "禁止发布仇恨言论")
        );
        
        int savedCount = 0;
        for (KeywordData data : defaultKeywords) {
            try {
                // 检查关键词是否已存在（不区分大小写）
                if (!forbiddenKeywordRepository.existsByKeywordIgnoreCase(data.keyword)) {
                    ForbiddenKeyword keyword = new ForbiddenKeyword(data.keyword, data.description);
                    forbiddenKeywordRepository.save(keyword);
                    savedCount++;
                }
            } catch (Exception e) {
                logger.error("保存关键词失败: {} - {}", data.keyword, e.getMessage());
            }
        }
        
        logger.info("关键词初始化完成，成功添加 {} 个关键词", savedCount);
    }
    
    /**
     * 关键词数据内部类
     */
    private static class KeywordData {
        String keyword;
        String description;
        
        KeywordData(String keyword, String description) {
            this.keyword = keyword;
            this.description = description;
        }
    }
}

