package com.example.computerscience;

import com.example.computerscience.entity.ExamPaper;
import com.example.computerscience.entity.ExamPaperQuestion;
import com.example.computerscience.entity.Question;
import com.example.computerscience.repository.ExamPaperQuestionRepository;
import com.example.computerscience.repository.ExamPaperRepository;
import com.example.computerscience.repository.QuestionRepository;
import com.example.computerscience.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.example.computerscience.entity.QuestionType;

/**
 * 初始化测试数据
 * 用于添加默认的试卷和题目关联数据，方便调试
 */
@Component
public class InitTestData implements CommandLineRunner {

    @Autowired
    private ExamPaperRepository examPaperRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private ExamPaperQuestionRepository examPaperQuestionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 初始化用户数据
        initUserData();

        // 生成大量题目用于随机考试
        generateBulkQuestions();

        // 检查是否已存在试卷数据，避免重复初始化
        if (examPaperRepository.count() > 0) {
            System.out.println("试卷数据已存在，跳过初始化");
            return;
        }

        System.out.println("开始初始化测试试卷数据...");

        // 获取已有的题目
        List<Question> questions = questionRepository.findAll();
        if (questions.isEmpty()) {
            System.out.println("题目数据不存在，请先初始化题目数据");
            return;
        }

        // 定义需要创建试卷的科目列表
        String[] subjects = { "数据结构", "操作系统", "计算机网络", "数据库", "Java编程" };
        int paperCount = 0;

        // 获取管理员用户
        com.example.computerscience.entity.User adminUser = userRepository.findByUsername("admin").orElse(null);

        // 为每个科目创建两套试卷
        for (String subject : subjects) {
            // 1. 创建期中测试卷 (难度较易)
            ExamPaper midtermPaper = new ExamPaper();
            midtermPaper.setTitle(subject + "期中测试卷");
            midtermPaper.setDescription("包含" + subject + "前半部分核心知识点的测试，难度适中。适合期中复习检测。");
            midtermPaper.setSubject(subject);
            midtermPaper.setTotalScore(100);
            midtermPaper.setDuration(90); // 90分钟
            midtermPaper.setStatus(ExamPaper.PaperStatus.PUBLISHED);
            midtermPaper.setCreatedAt(LocalDateTime.now());
            midtermPaper.setUpdatedAt(LocalDateTime.now());
            // 设置创建者
            midtermPaper.setCreatedBy(adminUser);
            midtermPaper.setPublishedBy(adminUser);
            midtermPaper.setPublishedAt(LocalDateTime.now());
            examPaperRepository.save(midtermPaper);
            paperCount++;

            // 添加简单-中等难度的题目 (ID 1-5 假设为基础题)
            // 实际场景应根据题目难度筛选，这里简化为固定ID演示
            addQuestionsToPaper(midtermPaper.getId(), Arrays.asList(1L, 2L, 3L, 4L, 5L));

            // 2. 创建期末模拟卷 (难度较高)
            ExamPaper finalPaper = new ExamPaper();
            finalPaper.setTitle(subject + "期末模拟卷");
            finalPaper.setDescription("综合全科知识点，包含难题和综合题。适合期末冲刺模拟。");
            finalPaper.setSubject(subject);
            finalPaper.setTotalScore(100); // 通常期末也是100分
            finalPaper.setDuration(120); // 120分钟
            finalPaper.setStatus(ExamPaper.PaperStatus.PUBLISHED);
            finalPaper.setCreatedAt(LocalDateTime.now());
            finalPaper.setUpdatedAt(LocalDateTime.now());
            finalPaper.setCreatedBy(adminUser);
            finalPaper.setPublishedBy(adminUser);
            finalPaper.setPublishedAt(LocalDateTime.now());
            examPaperRepository.save(finalPaper);
            paperCount++;

            // 添加中等-困难难度的题目 (ID 3-7 假设为进阶题)
            addQuestionsToPaper(finalPaper.getId(), Arrays.asList(3L, 4L, 5L, 6L, 7L));
        }

        // 创建一个草稿状态的试卷（用于测试草稿功能）
        ExamPaper draftPaper = new ExamPaper();
        draftPaper.setTitle("草稿测试卷");
        draftPaper.setDescription("这是一个草稿状态的试卷");
        draftPaper.setSubject("数据结构");
        draftPaper.setTotalScore(80);
        draftPaper.setDuration(60);
        draftPaper.setStatus(ExamPaper.PaperStatus.DRAFT);
        draftPaper.setCreatedAt(LocalDateTime.now());
        draftPaper.setUpdatedAt(LocalDateTime.now());
        draftPaper.setCreatedBy(adminUser);
        examPaperRepository.save(draftPaper);
        paperCount++;

        // 添加题目到草稿试卷
        addQuestionsToPaper(draftPaper.getId(), Arrays.asList(1L, 2L, 3L));

        System.out.println("测试试卷数据初始化完成！");
        System.out.println("已创建" + paperCount + "个测试试卷");
    }

    private void initUserData() {
        // 创建管理员账户
        try {
            if (!userRepository.findByUsername("admin").isPresent()
                    && !userRepository.findByEmail("admin@example.com").isPresent()) {
                com.example.computerscience.entity.User admin = new com.example.computerscience.entity.User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("123456"));
                admin.setEmail("admin@example.com");
                admin.setRole(com.example.computerscience.entity.UserRole.ADMIN);
                admin.setCreatedAt(LocalDateTime.now());
                admin.setUpdatedAt(LocalDateTime.now());
                userRepository.save(admin);
                System.out.println("初始化管理员账户: admin / 123456");
            }
        } catch (Exception e) {
            System.err.println("初始化管理员失败 (可能已存在): " + e.getMessage());
        }

        // 创建学生账户
        try {
            if (!userRepository.findByUsername("student").isPresent()
                    && !userRepository.findByEmail("student@example.com").isPresent()) {
                com.example.computerscience.entity.User student = new com.example.computerscience.entity.User();
                student.setUsername("student");
                student.setPassword(passwordEncoder.encode("123456"));
                student.setEmail("student@example.com");
                student.setRole(com.example.computerscience.entity.UserRole.STUDENT);
                student.setCreatedAt(LocalDateTime.now());
                student.setUpdatedAt(LocalDateTime.now());
                userRepository.save(student);
                System.out.println("初始化学生账户: student / 123456");
            }
        } catch (Exception e) {
            System.err.println("初始化学生失败 (可能已存在): " + e.getMessage());
        }

        // 创建教师账户
        try {
            if (!userRepository.findByUsername("teacher").isPresent()
                    && !userRepository.findByEmail("teacher@example.com").isPresent()) {
                com.example.computerscience.entity.User teacher = new com.example.computerscience.entity.User();
                teacher.setUsername("teacher");
                teacher.setPassword(passwordEncoder.encode("123456"));
                teacher.setEmail("teacher@example.com");
                teacher.setRole(com.example.computerscience.entity.UserRole.TEACHER);
                teacher.setCreatedAt(LocalDateTime.now());
                teacher.setUpdatedAt(LocalDateTime.now());
                userRepository.save(teacher);
                System.out.println("初始化教师账户: teacher / 123456");
            }
        } catch (Exception e) {
            System.err.println("初始化教师失败 (可能已存在): " + e.getMessage());
        }
    }

    /**
     * 生成大量题目用于随机考试
     */
    private void generateBulkQuestions() {
        // 检查题库是否已存在
        long existingQuestionCount = questionRepository.count();
        if (existingQuestionCount >= 80) {
            System.out.println("题库已存在（共 " + existingQuestionCount + " 道题），跳过生成");
            return;
        }

        System.out.println("开始生成题库...");

        String[] subjects = { "数据结构", "操作系统", "计算机网络", "计算机组成原理" };
        QuestionType[] types = { QuestionType.SINGLE_CHOICE, QuestionType.MULTIPLE_CHOICE, QuestionType.TRUE_FALSE,
                QuestionType.SHORT_ANSWER };
        String[] difficulties = { "EASY", "MEDIUM", "HARD" };

        int totalGenerated = 0;

        for (String subject : subjects) {
            // 每个科目生成20道题
            for (int i = 1; i <= 20; i++) {
                Question q = new Question();
                q.setContent(subject + " - 题目" + i + ": 这是一道关于" + subject + "的测试题目");
                q.setQuestionType(types[i % types.length]);
                q.setDifficultyLevel(difficulties[i % difficulties.length]);
                q.setKnowledgePoint(subject);
                q.setScore(5);

                // 根据题型设置选项和答案
                if (q.getQuestionType() == QuestionType.SINGLE_CHOICE
                        || q.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
                    Map<String, String> options = new HashMap<>();
                    options.put("A", "选项A");
                    options.put("B", "选项B");
                    options.put("C", "选项C");
                    options.put("D", "选项D");
                    q.setOptions(options);
                    q.setCorrectAnswer(q.getQuestionType() == QuestionType.SINGLE_CHOICE ? "A" : "AB");
                } else if (q.getQuestionType() == QuestionType.TRUE_FALSE) {
                    Map<String, String> options = new HashMap<>();
                    options.put("T", "正确");
                    options.put("F", "错误");
                    q.setOptions(options);
                    q.setCorrectAnswer("T");
                } else {
                    q.setCorrectAnswer("参考答案：这是简答题的标准答案");
                    q.setKeywords("关键词1,关键词2,关键词3");
                    q.setKeywordExplanation("关键词1(2分): 说明; 关键词2(2分): 说明; 关键词3(1分): 说明");
                }

                q.setExplanation("这道题考查" + subject + "的核心知识点");
                q.setIsActive(true);

                try {
                    questionRepository.save(q);
                    totalGenerated++;
                } catch (Exception e) {
                    System.err.println("生成题目失败: " + e.getMessage());
                }
            }
        }

        System.out.println("题库生成完成，共生成 " + totalGenerated + " 道题目");
    }

    /**
     * 将题目添加到指定试卷
     */
    private void addQuestionsToPaper(Long paperId, List<Long> questionIds) {
        ExamPaper paper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("试卷不存在: " + paperId));

        for (int i = 0; i < questionIds.size(); i++) {
            Long questionId = questionIds.get(i);
            Question question = questionRepository.findById(questionId).orElse(null);

            if (question == null) {
                System.err.println("初始化警告: 题目 ID " + questionId + " 不存在，跳过添加。");
                continue;
            }

            ExamPaperQuestion paperQuestion = new ExamPaperQuestion();
            paperQuestion.setExamPaper(paper);
            paperQuestion.setQuestion(question);
            paperQuestion.setQuestionOrder(i + 1);
            // 设置分值，根据题目类型和难度调整
            paperQuestion.setScore(10);
            paperQuestion.setCreatedAt(LocalDateTime.now());
            paperQuestion.setUpdatedAt(LocalDateTime.now());

            examPaperQuestionRepository.save(paperQuestion);
        }
    }
}
