package com.example.computerscience.service;

import com.example.computerscience.entity.ExamSession;
import com.example.computerscience.entity.User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 考试服务接口
 */
public interface ExamService {

    /**
     * 创建考试会话
     */
    ExamSession createExamSession(User user, Long paperId);

    /**
     * 创建复习会话 (错题本)
     */
    ExamSession createReviewSession(User user, List<Long> questionIds);

    /**
     * 获取考试会话的题目
     */
    List<com.example.computerscience.entity.Question> getExamSessionQuestions(Long sessionId);

    /**
     * 根据ID获取考试会话
     */
    Optional<ExamSession> getExamSessionById(Long id);

    /**
     * 根据用户获取考试会话列表
     */
    List<ExamSession> getExamSessionsByUser(User user);

    /**
     * 提交答案
     */
    void submitAnswer(Long sessionId, Long questionId, String userAnswer, Integer timeSpent, String notes);

    /**
     * 结束考试
     */
    ExamSession finishExam(Long sessionId);

    /**
     * 获取考试结果
     */
    Map<String, Object> getExamResult(Long sessionId);

    /**
     * 统计用户考试次数
     */
    long countUserExams(User user);

    /**
     * 获取用户考试统计信息
     */
    Map<String, Object> getUserExamStats(User user);

    /**
     * 获取用户最近的考试记录
     */
    List<ExamSession> getRecentExamSessions(User user, int limit);

    /**
     * 创建随机考试会话
     */
    ExamSession createRandomExamSession(User user, String subject);

    /**
     * 评分主观题
     */
    void scoreSubjectiveQuestion(Long sessionId, Long questionId, Integer score);

    /**
     * 获取试卷统计信息
     */
    Map<String, Object> getPaperStats(Long paperId);

    /**
     * 获取用户考试历史记录（已完成的考试）
     */
    List<ExamSession> getExamHistory(User user);

    /**
     * 获取用户学习时间统计
     * @param user 用户
     * @param days 统计天数（默认7天）
     * @return 学习时间统计信息
     */
    Map<String, Object> getStudyTimeStats(User user, Integer days);
}
