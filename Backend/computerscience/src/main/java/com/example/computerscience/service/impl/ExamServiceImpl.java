package com.example.computerscience.service.impl;

import com.example.computerscience.entity.ExamSession;
import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.StudyRecord;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.ExamSessionRepository;
import com.example.computerscience.repository.QuestionRepository;
import com.example.computerscience.repository.StudyRecordRepository;
import com.example.computerscience.service.ExamService;
import com.example.computerscience.service.MistakeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.computerscience.entity.QuestionType;
import java.util.stream.Collectors;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.computerscience.entity.ExamPaper;
import com.example.computerscience.service.ExamPaperService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 考试服务实现类
 */
@Service
@Transactional
public class ExamServiceImpl implements ExamService {

    private static final Logger logger = LoggerFactory.getLogger(ExamServiceImpl.class);

    @Autowired
    private ExamSessionRepository examSessionRepository;

    @Autowired
    private StudyRecordRepository studyRecordRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private com.example.computerscience.service.ExamPaperService examPaperService;

    @Autowired
    private MistakeService mistakeService;

    @Override
    public ExamSession createExamSession(User user, Long paperId) {
        // 获取试卷
        com.example.computerscience.entity.ExamPaper examPaper = examPaperService.getExamPaperById(paperId)
                .orElseThrow(() -> new RuntimeException("试卷不存在 (ID: " + paperId + ")"));

        // 检查试卷状态 (Optional: only allow PUBLISHED)
        if (examPaper.getStatus() != com.example.computerscience.entity.ExamPaper.PaperStatus.PUBLISHED) {
            throw new RuntimeException("试卷未发布，无法开始考试（试卷: " + examPaper.getTitle() + "）");
        }

        // 获取试卷题目并检查是否有题目
        List<com.example.computerscience.entity.ExamPaperQuestion> paperQuestions = examPaperService
                .getQuestionsByPaperId(paperId);

        if (paperQuestions == null || paperQuestions.isEmpty()) {
            throw new RuntimeException("试卷没有题目，无法开始考试（试卷: " + examPaper.getTitle() + "）");
        }

        ExamSession examSession = new ExamSession();
        examSession.setUser(user);
        examSession.setPaper(examPaper);
        examSession.setStartTime(LocalDateTime.now());
        examSession.setStatus(ExamSession.ExamStatus.DOING);
        examSession = examSessionRepository.save(examSession);

        // 初始化学习记录
        for (com.example.computerscience.entity.ExamPaperQuestion pq : paperQuestions) {
            StudyRecord studyRecord = new StudyRecord();
            studyRecord.setUser(user);
            studyRecord.setQuestion(pq.getQuestion());
            studyRecord.setExamSessionId(examSession.getId());
            studyRecord.setAnsweredAt(null);
            studyRecord.setIsCorrect(false); // Default
            studyRecord.setScore(0);
            studyRecordRepository.save(studyRecord);
        }

        return examSession;
    }

    @Override
    public ExamSession createReviewSession(User user, List<Long> questionIds) {
        ExamSession examSession = new ExamSession();
        examSession.setUser(user);
        examSession.setStartTime(LocalDateTime.now());
        examSession.setStatus(ExamSession.ExamStatus.DOING);
        // Review session usually doesn't link to a specific paper, or we could create a
        // virtual one.
        // For now, paper is null.
        examSession = examSessionRepository.save(examSession);

        for (Long qId : questionIds) {
            Question question = questionRepository.findById(qId)
                    .orElseThrow(() -> new RuntimeException("Question not found with id: " + qId));

            StudyRecord studyRecord = new StudyRecord();
            studyRecord.setUser(user);
            studyRecord.setQuestion(question);
            studyRecord.setExamSessionId(examSession.getId());
            studyRecordRepository.save(studyRecord);
        }

        return examSession;
    }

    @Override
    public List<Question> getExamSessionQuestions(Long sessionId) {
        // 获取该考试的所有学习记录
        List<StudyRecord> studyRecords = studyRecordRepository.findByExamSessionId(sessionId);

        return studyRecords.stream()
                .map(StudyRecord::getQuestion)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ExamSession> getExamSessionById(Long id) {
        return examSessionRepository.findById(id);
    }

    @Override
    public List<ExamSession> getExamSessionsByUser(User user) {
        return examSessionRepository.findByUser(user);
    }

    @Override
    public void submitAnswer(Long sessionId, Long questionId, String userAnswer, Integer timeSpent, String notes) {
        // 获取考试会话
        ExamSession examSession = examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Exam session not found with id: " + sessionId));

        // 查找或创建学习记录
        // With pre-population, we should find the existing record.

        Optional<StudyRecord> existingRecord = studyRecordRepository.findByExamSessionIdAndQuestionId(sessionId,
                questionId);

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + questionId));

        // 检查答案是否正确 - 改进的答案比较逻辑
        boolean isCorrect = false;
        if (userAnswer != null && question.getCorrectAnswer() != null) {
            String correctAnswer = question.getCorrectAnswer().trim();
            String userAnswerTrimmed = userAnswer.trim();

            if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
                // 对于多选题，去除空格、过滤空项、忽略大小写并排序后比较
                List<String> userParts = java.util.Arrays.stream(userAnswerTrimmed.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(String::toUpperCase)
                        .sorted()
                        .collect(Collectors.toList());

                List<String> correctParts = java.util.Arrays.stream(correctAnswer.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(String::toUpperCase)
                        .sorted()
                        .collect(Collectors.toList());

                isCorrect = userParts.equals(correctParts);
            } else {
                // 对于单选题、判断题等，使用不区分大小写的比较
                isCorrect = correctAnswer.equalsIgnoreCase(userAnswerTrimmed);
            }
        }

        // 计算得分
        int score = isCorrect ? question.getScore() : 0;

        StudyRecord studyRecord;
        if (existingRecord.isPresent()) {
            studyRecord = existingRecord.get();
        } else {
            // Should not happen in new flow, but safe fallback
            studyRecord = new StudyRecord();
            studyRecord.setUser(examSession.getUser());
            studyRecord.setQuestion(question);
            studyRecord.setExamSessionId(sessionId);
        }

        studyRecord.setUserAnswer(userAnswer);
        studyRecord.setIsCorrect(isCorrect);
        studyRecord.setScore(score);
        studyRecord.setAnsweredAt(LocalDateTime.now());
        studyRecord.setTimeSpent(timeSpent);
        studyRecord.setNotes(notes);

        studyRecordRepository.save(studyRecord);

        // 更新题目使用次数和正确次数
        question.incrementUsage();
        if (isCorrect) {
            question.incrementCorrect();
        }
        questionRepository.save(question);
    }

    @Override
    public ExamSession finishExam(Long sessionId) {
        logger.info("finishExam called for sessionId: {}", sessionId);

        // 获取考试会话
        ExamSession examSession = examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Exam session not found with id: " + sessionId));

        // 获取该考试的所有学习记录
        List<StudyRecord> studyRecords = studyRecordRepository.findByExamSessionId(sessionId);
        logger.info("Found {} study records for session {}", studyRecords.size(), sessionId);

        // 计算总分
        int totalScore = studyRecords.stream()
                .mapToInt(StudyRecord::getScore)
                .sum();

        logger.info("Calculated totalScore: {} from {} records", totalScore, studyRecords.size());
        studyRecords.forEach(r -> logger.debug("  Record - questionId: {}, score: {}",
                r.getQuestion().getId(), r.getScore()));

        // 更新考试会话
        examSession.setEndTime(LocalDateTime.now());
        examSession.setTotalScore(totalScore);
        examSession.setStatus(ExamSession.ExamStatus.FINISHED);

        // 保存更新后的考试会话
        ExamSession updatedSession = examSessionRepository.save(examSession);
        logger.info("Exam session {} finished with totalScore: {}", sessionId, totalScore);

        // 自动收集错题
        for (StudyRecord record : studyRecords) {
            if (record.getUserAnswer() != null && !record.getIsCorrect()) { // Check answer presence
                mistakeService.addMistake(
                        record.getUser(),
                        record.getQuestion().getId(),
                        record.getUserAnswer(),
                        sessionId);
            }
        }

        return updatedSession;
    }

    @Override
    public Map<String, Object> getExamResult(Long sessionId) {
        // 获取考试会话
        ExamSession examSession = examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Exam session not found with id: " + sessionId));

        // 获取该考试的所有学习记录
        List<StudyRecord> studyRecords = studyRecordRepository.findByExamSessionId(sessionId);

        // 计算统计信息
        int totalQuestions = studyRecords.size();
        int correctCount = (int) studyRecords.stream()
                .filter(record -> Boolean.TRUE.equals(record.getIsCorrect())) // Safe check
                .count();
        int wrongCount = totalQuestions - correctCount;
        double correctRate = totalQuestions > 0 ? (double) correctCount / totalQuestions * 100 : 0;

        // 计算客观题和主观题分数
        int objectiveScore = 0;
        int subjectiveScore = 0;

        for (StudyRecord record : studyRecords) {
            Question q = record.getQuestion();
            if (q.getQuestionType() == QuestionType.SHORT_ANSWER ||
                    q.getQuestionType() == QuestionType.PROGRAMMING) {
                subjectiveScore += record.getScore();
            } else {
                objectiveScore += record.getScore();
            }
        }

        // 构建详细的答题记录列表
        List<Map<String, Object>> details = new ArrayList<>();
        for (StudyRecord record : studyRecords) {
            Map<String, Object> detail = new HashMap<>();
            Question q = record.getQuestion();

            detail.put("questionId", q.getId());
            detail.put("content", q.getContent());
            detail.put("type", q.getQuestionType());
            detail.put("userAnswer", record.getUserAnswer());
            detail.put("correctAnswer", q.getCorrectAnswer());
            detail.put("correct", record.getIsCorrect());
            detail.put("score", record.getScore());
            detail.put("maxScore", q.getScore());

            details.add(detail);
        }

        // 构建结果
        Map<String, Object> result = new HashMap<>();
        result.put("examSession", examSession);
        result.put("totalScore", examSession.getTotalScore());
        result.put("objectiveScore", objectiveScore);
        result.put("subjectiveScore", subjectiveScore);
        result.put("totalQuestions", totalQuestions);
        result.put("correctCount", correctCount);
        result.put("wrongCount", wrongCount);
        result.put("correctRate", correctRate);
        result.put("details", details);

        // Knowledge Point Analysis
        Map<String, Double> knowledgePointAnalysis = studyRecords.stream()
                .filter(record -> record.getQuestion().getKnowledgePoint() != null)
                .collect(Collectors.groupingBy(
                        record -> record.getQuestion().getKnowledgePoint(),
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream().filter(r -> Boolean.TRUE.equals(r.getIsCorrect())).count() * 100.0
                                        / list.size())));
        result.put("knowledgePointAnalysis", knowledgePointAnalysis);

        // Question Type Analysis
        Map<Object, Double> typeAnalysis = studyRecords.stream()
                .collect(Collectors.groupingBy(
                        record -> record.getQuestion().getQuestionType(),
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream().filter(r -> Boolean.TRUE.equals(r.getIsCorrect())).count() * 100.0
                                        / list.size())));
        result.put("typeAnalysis", typeAnalysis);

        return result;
    }

    @Override
    public long countUserExams(User user) {
        return examSessionRepository.countByUser(user);
    }

    @Override
    public Map<String, Object> getUserExamStats(User user) {
        logger.info("getUserExamStats called for user: {}", user.getUsername());

        // 获取用户的所有考试会话
        List<ExamSession> examSessions = examSessionRepository.findByUser(user);
        logger.info("Found {} exam sessions for user {}", examSessions.size(), user.getUsername());

        // 计算统计信息
        long totalExams = examSessions.size();
        long finishedExams = examSessions.stream()
                .filter(session -> session.getStatus() == ExamSession.ExamStatus.FINISHED)
                .count();

        logger.info("finishedExams: {}", finishedExams);

        // 打印每个session的分数用于调试
        examSessions.forEach(session -> {
            logger.debug("Session {} - status: {}, totalScore: {}",
                    session.getId(), session.getStatus(), session.getTotalScore());
        });

        // 计算平均分数
        double averageScore = examSessions.stream()
                .filter(session -> session.getTotalScore() != null)
                .mapToInt(ExamSession::getTotalScore)
                .average()
                .orElse(0);

        // 计算最高分
        int highestScore = examSessions.stream()
                .filter(session -> session.getTotalScore() != null)
                .mapToInt(ExamSession::getTotalScore)
                .max()
                .orElse(0);

        logger.info("Stats calculated - averageScore: {}, highestScore: {}", averageScore, highestScore);

        // 构建统计结果
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalExams", totalExams);
        stats.put("finishedExams", finishedExams);
        stats.put("averageScore", averageScore);
        stats.put("highestScore", highestScore);

        return stats;
    }

    @Override
    public List<ExamSession> getRecentExamSessions(User user, int limit) {
        List<ExamSession> allSessions = examSessionRepository.findByUser(user);
        return allSessions.stream()
                .sorted((s1, s2) -> s2.getStartTime().compareTo(s1.getStartTime()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public ExamSession createRandomExamSession(User user, String subject) {
        // 科目名称规范化：优先尝试精确匹配，然后尝试模糊匹配
        String userInputSubject = subject;

        // 1. 检查题目数量
        long exactCount = questionRepository.countBySubjectExact(subject);
        long fuzzyCount = questionRepository.countBySubject(subject);

        System.out.println("=== 随机考试题目查询 ===");
        System.out.println("科目: " + subject);
        System.out.println("精确匹配题目数: " + exactCount);
        System.out.println("模糊匹配题目数: " + fuzzyCount);

        List<Question> randomQuestions = null;
        int desiredQuestions = 20; // 期望题目数量
        int minQuestions = 5; // 最少题目数量

        // 2. 根据题目数量选择查询策略
        if (exactCount >= desiredQuestions) {
            // 精确匹配足够，使用精确匹配
            randomQuestions = questionRepository.findRandomQuestionsBySubjectExact(subject, desiredQuestions);
            System.out.println("使用精确匹配，获取 " + desiredQuestions + " 道题");
        } else if (exactCount >= minQuestions) {
            // 精确匹配不足20道但至少有5道，使用全部
            randomQuestions = questionRepository.findRandomQuestionsBySubjectExact(subject, (int) exactCount);
            System.out.println("精确匹配数量不足，使用全部 " + exactCount + " 道题");
        } else if (fuzzyCount >= minQuestions) {
            // 精确匹配太少，尝试模糊匹配
            int questionsToFetch = (int) Math.min(fuzzyCount, desiredQuestions);
            randomQuestions = questionRepository.findRandomQuestionsBySubject(subject, questionsToFetch);
            System.out.println("使用模糊匹配，获取 " + questionsToFetch + " 道题");
        }

        // 3. 验证是否获取到足够题目
        if (randomQuestions == null || randomQuestions.size() < minQuestions) {
            throw new RuntimeException("科目\"" + subject + "\"的题目数量不足（至少需要" + minQuestions + "道题），" +
                    "精确匹配: " + exactCount + "道，模糊匹配: " + fuzzyCount + "道。请先添加更多题目。");
        }

        // 4. 创建临时试卷
        com.example.computerscience.entity.ExamPaper paper = new com.example.computerscience.entity.ExamPaper();
        paper.setTitle("随机测试 - " + subject + " - "
                + java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").format(LocalDateTime.now()));
        paper.setSubject(subject);
        paper.setDescription("系统自动生成的随机测试试卷（" + randomQuestions.size() + "道题）");
        paper.setDifficulty(3); // Default Medium
        paper.setStatus(com.example.computerscience.entity.ExamPaper.PaperStatus.PUBLISHED);
        paper.setDuration(60); // Default 60 mins

        // 根据题目数量动态计算总分
        int totalScore = randomQuestions.size() * 5;
        paper.setTotalScore(totalScore);
        paper.setPassScore((int) (totalScore * 0.6)); // 60%及格

        paper = examPaperService.createExamPaper(paper, user);
        System.out.println("创建试卷成功: " + paper.getTitle() + " (ID: " + paper.getId() + ")");

        // 5. 添加题目到试卷
        int order = 1;
        int scorePerQuestion = 5; // Simple distribution
        for (Question q : randomQuestions) {
            examPaperService.addQuestionToPaper(paper.getId(), q.getId(), order++, scorePerQuestion);
        }
        System.out.println("已添加 " + randomQuestions.size() + " 道题目到试卷");

        // 6. 创建考试会话
        return createExamSession(user, paper.getId());
    }

    @Override
    public void scoreSubjectiveQuestion(Long sessionId, Long questionId, Integer score) {
        ExamSession session = examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        StudyRecord record = studyRecordRepository.findByExamSessionIdAndQuestionId(sessionId, questionId)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        // Verify it is a subjective question?
        // For flexibility, just update score.

        record.setScore(score);
        record.setIsCorrect(score >= record.getQuestion().getScore() * 0.6); // Simple heuristic or just manual
        record.setNotes("Self-graded");
        studyRecordRepository.save(record);

        // Recalculate Total Score for session
        // Note: finishExam calculation was one-time. If we update post-finish, we need
        // to update session total.
        List<StudyRecord> allRecords = studyRecordRepository.findByExamSessionId(sessionId);
        int total = allRecords.stream().mapToInt(StudyRecord::getScore).sum();
        session.setTotalScore(total);
        examSessionRepository.save(session);
    }

    @Override
    public Map<String, Object> getPaperStats(Long paperId) {
        com.example.computerscience.entity.ExamPaper paper = examPaperService.getExamPaperById(paperId)
                .orElseThrow(() -> new RuntimeException("Paper not found"));

        List<ExamSession> sessions = examSessionRepository.findByPaperId(paperId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalAttempts", sessions.size());

        if (sessions.isEmpty()) {
            stats.put("averageScore", 0);
            stats.put("highestScore", 0);
            stats.put("lowestScore", 0);
            stats.put("passRate", 0);
            return stats;
        }

        List<Integer> scores = sessions.stream()
                .filter(s -> s.getStatus() == ExamSession.ExamStatus.FINISHED)
                .map(ExamSession::getTotalScore)
                .collect(Collectors.toList());

        if (scores.isEmpty()) {
            stats.put("averageScore", 0);
            stats.put("highestScore", 0);
            stats.put("lowestScore", 0);
            stats.put("passRate", 0);
            return stats;
        }

        double avg = scores.stream().mapToInt(Integer::intValue).average().orElse(0);
        int max = scores.stream().mapToInt(Integer::intValue).max().orElse(0);
        int min = scores.stream().mapToInt(Integer::intValue).min().orElse(0);
        long passCount = scores.stream().filter(s -> s >= paper.getPassScore()).count();
        double passRate = (double) passCount / scores.size() * 100;

        stats.put("averageScore", String.format("%.1f", avg));
        stats.put("highestScore", max);
        stats.put("lowestScore", min);
        stats.put("passRate", String.format("%.1f", passRate));

        return stats;
    }

    @Override
    public List<ExamSession> getExamHistory(User user) {
        // Get all finished exam sessions for the user
        List<ExamSession> allSessions = examSessionRepository.findByUserAndStatus(
                user, ExamSession.ExamStatus.FINISHED);

        // Sort by start time descending (most recent first)
        allSessions.sort((a, b) -> b.getStartTime().compareTo(a.getStartTime()));

        return allSessions;
    }

    @Override
    public Map<String, Object> getStudyTimeStats(User user, Integer days) {
        Map<String, Object> stats = new HashMap<>();

        // 默认7天
        if (days == null || days <= 0) {
            days = 7;
        }

        // 计算开始时间
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(days);

        // 获取指定时间范围内的学习记录
        List<StudyRecord> studyRecords = studyRecordRepository.findByUserAndDateRange(user, startDate, endDate);

        // 计算总学习时间（秒）
        int totalTimeSpent = studyRecords.stream()
                .filter(record -> record.getTimeSpent() != null)
                .mapToInt(StudyRecord::getTimeSpent)
                .sum();

        // 计算平均每天学习时间（秒）
        double avgDailyTime = days > 0 ? (double) totalTimeSpent / days : 0;

        // 计算答题数量
        long totalAnswers = studyRecords.size();

        // 计算正确答题数量
        long correctAnswers = studyRecords.stream()
                .filter(record -> Boolean.TRUE.equals(record.getIsCorrect()))
                .count();

        // 计算正确率
        double correctRate = totalAnswers > 0 ? (double) correctAnswers * 100 / totalAnswers : 0;

        // 按日期分组统计每日学习时间
        Map<String, Integer> dailyStats = new HashMap<>();
        for (StudyRecord record : studyRecords) {
            if (record.getAnsweredAt() != null && record.getTimeSpent() != null) {
                String dateKey = record.getAnsweredAt().toLocalDate().toString();
                dailyStats.put(dateKey, dailyStats.getOrDefault(dateKey, 0) + record.getTimeSpent());
            }
        }

        // 构建返回结果
        stats.put("totalTimeSpent", totalTimeSpent); // 总学习时间（秒）
        stats.put("totalTimeSpentHours", totalTimeSpent / 3600.0); // 总学习时间（小时）
        stats.put("avgDailyTime", avgDailyTime); // 平均每天学习时间（秒）
        stats.put("avgDailyTimeHours", avgDailyTime / 3600.0); // 平均每天学习时间（小时）
        stats.put("totalAnswers", totalAnswers); // 总答题数
        stats.put("correctAnswers", correctAnswers); // 正确答题数
        stats.put("correctRate", correctRate); // 正确率（百分比）
        stats.put("days", days); // 统计天数
        stats.put("dailyStats", dailyStats); // 每日学习时间统计

        return stats;
    }
}
