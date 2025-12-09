package com.example.computerscience.service;

import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.StudyRecord;
import com.example.computerscience.repository.StudyRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生自主核对答案服务
 */
@Service
public class SelfCheckService {
    
    @Autowired
    private KeywordService keywordService;
    
    @Autowired
    private StudyRecordRepository studyRecordRepository;
    
    /**
     * 执行自主核对答案
     * 1. 提取标准答案关键词
     * 2. 匹配学生答案中的关键词
     * 3. 计算自评得分
     * 4. 保存结果到数据库
     */
    @Transactional
    public SelfCheckResult performSelfCheck(Long studyRecordId) {
        StudyRecord record = studyRecordRepository.findById(studyRecordId)
            .orElseThrow(() -> new RuntimeException("学习记录不存在"));
        
        Question question = record.getQuestion();
        String studentAnswer = record.getUserAnswer();
        
        if (studentAnswer == null || studentAnswer.trim().isEmpty()) {
            throw new RuntimeException("学生答案为空");
        }
        
        SelfCheckResult result = new SelfCheckResult();
        
        // 1. 提取关键词
        List<String> keywords = keywordService.extractKeywords(
            question.getCorrectAnswer(), 
            question.getQuestionType().name()
        );
        
        // 如果题目本身有关键词，优先使用
        if (question.getKeywords() != null && !question.getKeywords().isEmpty()) {
            keywords = List.of(question.getKeywords().split(","));
        }
        
        result.setKeywords(keywords);
        
        // 2. 匹配关键词
        Map<String, Boolean> keywordHits = keywordService.matchKeywords(studentAnswer, keywords);
        result.setKeywordHits(keywordHits);
        
        // 3. 计算自评得分
        int selfScore = keywordService.calculateSelfScore(keywordHits, question.getScore());
        result.setSuggestedScore(selfScore);
        
        // 4. 保存结果
        record.setKeywordsHit(keywordService.convertKeywordsToJson(keywordHits));
        record.setSelfScore(selfScore);
        record.setSelfCheckCompleted(true);
        studyRecordRepository.save(record);
        
        return result;
    }
    
    /**
     * 更新学生自评分数
     */
    @Transactional
    public void updateSelfScore(Long studyRecordId, Integer selfScore) {
        StudyRecord record = studyRecordRepository.findById(studyRecordId)
            .orElseThrow(() -> new RuntimeException("学习记录不存在"));
        
        record.setSelfScore(selfScore);
        studyRecordRepository.save(record);
    }
    
    /**
     * 获取自主核对结果
     */
    public SelfCheckResult getSelfCheckResult(Long studyRecordId) {
        StudyRecord record = studyRecordRepository.findById(studyRecordId)
            .orElseThrow(() -> new RuntimeException("学习记录不存在"));
        
        SelfCheckResult result = new SelfCheckResult();
        
        // 解析已保存的关键词匹配结果
        Map<String, Boolean> keywordHits = keywordService.parseKeywordsFromJson(record.getKeywordsHit());
        result.setKeywordHits(keywordHits);
        result.setSuggestedScore(record.getSelfScore());
        
        return result;
    }
    
    /**
     * 添加指导者建议
     */
    @Transactional
    public void addInstructorSuggestion(Long studyRecordId, Integer suggestedScore, String comment) {
        StudyRecord record = studyRecordRepository.findById(studyRecordId)
            .orElseThrow(() -> new RuntimeException("学习记录不存在"));
        
        record.setInstructorSuggestedScore(suggestedScore);
        record.setInstructorComment(comment);
        studyRecordRepository.save(record);
    }
    
    /**
     * 自主核对结果类
     */
    public static class SelfCheckResult {
        private List<String> keywords;
        private Map<String, Boolean> keywordHits = new HashMap<>();
        private Integer suggestedScore;
        private String explanation;
        
        // Getter和Setter
        public List<String> getKeywords() {
            return keywords;
        }
        
        public void setKeywords(List<String> keywords) {
            this.keywords = keywords;
        }
        
        public Map<String, Boolean> getKeywordHits() {
            return keywordHits;
        }
        
        public void setKeywordHits(Map<String, Boolean> keywordHits) {
            this.keywordHits = keywordHits;
        }
        
        public Integer getSuggestedScore() {
            return suggestedScore;
        }
        
        public void setSuggestedScore(Integer suggestedScore) {
            this.suggestedScore = suggestedScore;
        }
        
        public String getExplanation() {
            return explanation;
        }
        
        public void setExplanation(String explanation) {
            this.explanation = explanation;
        }
        
        public int getHitCount() {
            return (int) keywordHits.values().stream().filter(Boolean::booleanValue).count();
        }
        
        public int getTotalKeywords() {
            return keywordHits.size();
        }
        
        public double getHitRate() {
            if (getTotalKeywords() == 0) {
                return 0.0;
            }
            return (double) getHitCount() / getTotalKeywords();
        }
    }
}