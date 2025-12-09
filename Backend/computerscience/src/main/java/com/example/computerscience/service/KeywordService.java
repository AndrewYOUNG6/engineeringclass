package com.example.computerscience.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

/**
 * 关键词提取和匹配服务
 * 用于学生自主核对答案功能
 */
@Service
public class KeywordService {
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 从标准答案中提取关键词
     * 支持多种提取策略
     */
    public List<String> extractKeywords(String correctAnswer, String questionType) {
        if (correctAnswer == null || correctAnswer.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        List<String> keywords = new ArrayList<>();
        
        // 根据题目类型采用不同的提取策略
        switch (questionType.toUpperCase()) {
            case "SHORT_ANSWER":
            case "ESSAY":
                keywords = extractKeywordsFromEssay(correctAnswer);
                break;
            case "FILL_BLANK":
                keywords = extractKeywordsFromFillBlank(correctAnswer);
                break;
            default:
                keywords = extractKeywordsFromText(correctAnswer);
        }
        
        return keywords;
    }
    
    /**
     * 从简答题中提取关键词
     */
    private List<String> extractKeywordsFromEssay(String text) {
        List<String> keywords = new ArrayList<>();
        
        // 移除标点符号并分词
        String cleanText = text.replaceAll("[，。！？；：\"\"'']", " ");
        String[] words = cleanText.split("\\s+");
        
        // 提取重要词汇（长度大于2，且不是常见停用词）
        Set<String> stopWords = getStopWords();
        for (String word : words) {
            if (word.length() >= 2 && !stopWords.contains(word.toLowerCase())) {
                keywords.add(word);
            }
        }
        
        return keywords.stream().distinct().limit(10).collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    /**
     * 从填空题中提取关键词
     */
    private List<String> extractKeywordsFromFillBlank(String text) {
        List<String> keywords = new ArrayList<>();
        
        // 提取括号内的内容作为关键词
        Pattern pattern = Pattern.compile("【([^】]+)】");
        java.util.regex.Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            keywords.add(matcher.group(1));
        }
        
        // 如果没有括号，提取关键术语
        if (keywords.isEmpty()) {
            keywords = extractKeywordsFromText(text);
        }
        
        return keywords;
    }
    
    /**
     * 通用文本关键词提取
     */
    private List<String> extractKeywordsFromText(String text) {
        List<String> keywords = new ArrayList<>();
        
        // 提取专业术语（假设以大写字母开头或包含特定关键词）
        String[] sentences = text.split("[。！？]");
        for (String sentence : sentences) {
            // 提取专业名词（简单规则）
            String[] words = sentence.split("\\s+");
            for (String word : words) {
                if (word.length() >= 2 && 
                    (Character.isUpperCase(word.charAt(0)) || 
                     word.contains("性") || word.contains("化") || word.contains("原理"))) {
                    keywords.add(word.replaceAll("[，。！？；：\"\"'']", ""));
                }
            }
        }
        
        return keywords.stream().distinct().limit(8).collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    /**
     * 匹配学生答案中的关键词
     */
    public Map<String, Boolean> matchKeywords(String studentAnswer, List<String> keywords) {
        Map<String, Boolean> result = new HashMap<>();
        
        if (studentAnswer == null || keywords == null || keywords.isEmpty()) {
            return result;
        }
        
        String lowerStudentAnswer = studentAnswer.toLowerCase();
        
        for (String keyword : keywords) {
            boolean hit = lowerStudentAnswer.contains(keyword.toLowerCase());
            result.put(keyword, hit);
        }
        
        return result;
    }
    
    /**
     * 计算自评得分
     */
    public int calculateSelfScore(Map<String, Boolean> keywordHits, int totalScore) {
        if (keywordHits.isEmpty()) {
            return 0;
        }
        
        long hitCount = keywordHits.values().stream().filter(Boolean::booleanValue).count();
        long totalKeywords = keywordHits.size();
        
        // 根据关键词命中率计算得分
        double hitRate = (double) hitCount / totalKeywords;
        
        if (hitRate >= 0.8) {
            return (int) (totalScore * 0.9); // 命中80%以上，得90%分数
        } else if (hitRate >= 0.6) {
            return (int) (totalScore * 0.7); // 命中60%以上，得70%分数
        } else if (hitRate >= 0.4) {
            return (int) (totalScore * 0.5); // 命中40%以上，得50%分数
        } else {
            return (int) (totalScore * 0.3); // 命中不足40%，得30%分数
        }
    }
    
    /**
     * 将关键词匹配结果转换为JSON字符串
     */
    public String convertKeywordsToJson(Map<String, Boolean> keywordHits) {
        try {
            return objectMapper.writeValueAsString(keywordHits);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
    
    /**
     * 从JSON字符串解析关键词匹配结果
     */
    public Map<String, Boolean> parseKeywordsFromJson(String json) {
        try {
            if (json == null || json.isEmpty()) {
                return new HashMap<>();
            }
            return objectMapper.readValue(json, Map.class);
        } catch (JsonProcessingException e) {
            return new HashMap<>();
        }
    }
    
    /**
     * 获取停用词列表
     */
    private Set<String> getStopWords() {
        return new HashSet<>(Arrays.asList(
            "的", "了", "在", "是", "我", "有", "和", "就", "不", "人", "都", "一", "一个",
            "上", "也", "很", "到", "说", "要", "去", "你", "会", "着", "没有", "看", "好",
            "自己", "这", "那", "他", "她", "它", "们", "与", "或", "但", "而", "因为", "所以"
        ));
    }
}