package com.example.computerscience.service;

import com.example.computerscience.entity.ExamSession;
import com.example.computerscience.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

/**
 * 成绩服务接口
 */
public interface ScoreService {

    /**
     * 获取学生的所有考试成绩
     */
    List<ExamSession> getStudentScores(User student);

    /**
     * 获取学生在特定试卷上的成绩
     */
    List<ExamSession> getStudentScoresByPaper(User student, Long paperId);

    /**
     * 获取特定试卷的所有学生成绩
     */
    List<ExamSession> getPaperScores(Long paperId);

    /**
     * 获取特定试卷的成绩统计
     */
    Map<String, Object> getPaperScoreStats(Long paperId);

    /**
     * 获取学生的成绩统计
     */
    Map<String, Object> getStudentScoreStats(User student);

    /**
     * 分页获取所有成绩记录
     */
    Page<ExamSession> getAllScores(Pageable pageable);

    /**
     * 根据学生姓名或学号搜索成绩
     */
    Page<ExamSession> searchScores(String keyword, Pageable pageable);

    /**
     * 根据分数范围搜索成绩
     */
    Page<ExamSession> searchScoresByScoreRange(Integer minScore, Integer maxScore, Pageable pageable);

    /**
     * 获取成绩排名
     */
    List<Map<String, Object>> getScoreRanking(Long paperId, int limit);

    /**
     * 获取学生的排名
     */
    Map<String, Object> getStudentRanking(Long paperId, User student);
}