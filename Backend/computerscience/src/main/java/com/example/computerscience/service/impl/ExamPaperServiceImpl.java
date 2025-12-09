package com.example.computerscience.service.impl;

import com.example.computerscience.entity.ExamPaper;
import com.example.computerscience.entity.ExamPaperQuestion;
import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.ExamPaperRepository;
import com.example.computerscience.repository.ExamPaperQuestionRepository;
import com.example.computerscience.repository.QuestionRepository;
import com.example.computerscience.service.ExamPaperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 试卷服务实现类
 */
@Service
@Transactional
public class ExamPaperServiceImpl implements ExamPaperService {

    @Autowired
    private ExamPaperRepository examPaperRepository;

    @Autowired
    private ExamPaperQuestionRepository examPaperQuestionRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Override
    public ExamPaper createExamPaper(ExamPaper examPaper, User createdBy) {
        // Set required fields
        examPaper.setCreatedBy(createdBy);
        examPaper.setCreatedAt(LocalDateTime.now());
        examPaper.setUpdatedAt(LocalDateTime.now());

        // Set default status if not provided
        if (examPaper.getStatus() == null) {
            examPaper.setStatus(ExamPaper.PaperStatus.DRAFT);
        }

        // Ensure subject is not null
        if (examPaper.getSubject() == null) {
            examPaper.setSubject("");
        }

        // Ensure isPublic has a default value
        if (examPaper.getIsPublic() == null) {
            examPaper.setIsPublic(true);
        }

        return examPaperRepository.save(examPaper);
    }

    @Override
    public ExamPaper updateExamPaper(ExamPaper examPaper, Long paperId) {
        ExamPaper existingPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        // 更新试卷基本信息
        existingPaper.setTitle(examPaper.getTitle());
        existingPaper.setDescription(examPaper.getDescription());
        existingPaper.setTotalScore(examPaper.getTotalScore());
        existingPaper.setDuration(examPaper.getDuration());

        // 更新新字段
        if (examPaper.getSubject() != null) {
            existingPaper.setSubject(examPaper.getSubject());
        }
        if (examPaper.getIsPublic() != null) {
            existingPaper.setIsPublic(examPaper.getIsPublic());
        }
        if (examPaper.getScheduledPublishTime() != null) {
            existingPaper.setScheduledPublishTime(examPaper.getScheduledPublishTime());
        }

        // 更新时间戳
        existingPaper.setUpdatedAt(LocalDateTime.now());

        return examPaperRepository.save(existingPaper);
    }

    @Override
    public void deleteExamPaper(Long paperId) {
        examPaperRepository.deleteById(paperId);
    }

    @Override
    public Optional<ExamPaper> getExamPaperById(Long paperId) {
        return examPaperRepository.findById(paperId);
    }

    @Override
    public Page<ExamPaper> getAllExamPapers(Pageable pageable) {
        return examPaperRepository.findAll(pageable);
    }

    @Override
    public List<ExamPaper> getExamPapersByCreatedBy(User user) {
        return examPaperRepository.findByCreatedBy(user);
    }

    @Override
    public List<ExamPaper> getExamPapersByStatus(ExamPaper.PaperStatus status) {
        return examPaperRepository.findByStatus(status);
    }

    @Override
    public ExamPaper publishExamPaper(Long paperId, User publishedBy) {
        ExamPaper examPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        examPaper.setStatus(ExamPaper.PaperStatus.PUBLISHED);
        examPaper.setPublishedBy(publishedBy);
        examPaper.setPublishedAt(LocalDateTime.now());

        return examPaperRepository.save(examPaper);
    }

    @Override
    public ExamPaper unpublishExamPaper(Long paperId) {
        ExamPaper examPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        examPaper.setStatus(ExamPaper.PaperStatus.DRAFT);
        examPaper.setPublishedBy(null);
        examPaper.setPublishedAt(null);

        return examPaperRepository.save(examPaper);
    }

    @Override
    public ExamPaper disableExamPaper(Long paperId) {
        ExamPaper examPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        examPaper.setStatus(ExamPaper.PaperStatus.DISABLED);

        return examPaperRepository.save(examPaper);
    }

    @Override
    public ExamPaper enableExamPaper(Long paperId) {
        ExamPaper examPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        examPaper.setStatus(ExamPaper.PaperStatus.DRAFT);

        return examPaperRepository.save(examPaper);
    }

    @Override
    public ExamPaperQuestion addQuestionToPaper(Long paperId, Long questionId, Integer order, Integer score) {
        ExamPaper examPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + questionId));

        ExamPaperQuestion paperQuestion = new ExamPaperQuestion();
        paperQuestion.setExamPaper(examPaper);
        paperQuestion.setQuestion(question);
        paperQuestion.setQuestionOrder(order);
        paperQuestion.setScore(score);
        // Set required timestamp fields
        paperQuestion.setCreatedAt(LocalDateTime.now());
        paperQuestion.setUpdatedAt(LocalDateTime.now());

        return examPaperQuestionRepository.save(paperQuestion);
    }

    @Override
    public void removeQuestionFromPaper(Long paperId, Long questionId) {
        ExamPaper examPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + questionId));

        // 查找并删除关联
        List<ExamPaperQuestion> paperQuestions = examPaperQuestionRepository.findByExamPaper(examPaper);
        for (ExamPaperQuestion paperQuestion : paperQuestions) {
            if (paperQuestion.getQuestion().getId().equals(questionId)) {
                examPaperQuestionRepository.delete(paperQuestion);
                break;
            }
        }
    }

    @Override
    public ExamPaperQuestion updatePaperQuestion(Long paperId, Long questionId, Integer order, Integer score) {
        ExamPaper examPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        List<ExamPaperQuestion> paperQuestions = examPaperQuestionRepository.findByExamPaper(examPaper);
        ExamPaperQuestion existingPaperQuestion = null;

        // 查找关联
        for (ExamPaperQuestion paperQuestion : paperQuestions) {
            if (paperQuestion.getQuestion().getId().equals(questionId)) {
                existingPaperQuestion = paperQuestion;
                break;
            }
        }

        if (existingPaperQuestion == null) {
            throw new RuntimeException("Question not found in paper with id: " + paperId);
        }

        // 更新关联信息
        existingPaperQuestion.setQuestionOrder(order);
        existingPaperQuestion.setScore(score);
        existingPaperQuestion.setUpdatedAt(LocalDateTime.now());

        return examPaperQuestionRepository.save(existingPaperQuestion);
    }

    @Override
    public List<ExamPaperQuestion> getQuestionsByPaperId(Long paperId) {
        ExamPaper examPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        return examPaperQuestionRepository.findByExamPaper(examPaper);
    }

    @Override
    public Page<ExamPaper> searchExamPapers(String keyword, Pageable pageable) {
        return examPaperRepository.findByTitleContainingIgnoreCase(keyword, pageable);
    }

    @Override
    public List<ExamPaper> getAccessiblePapers(User user) {
        return examPaperRepository.findAccessiblePapers(user);
    }
}
