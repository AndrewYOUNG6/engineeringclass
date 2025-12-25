package com.example.computerscience.service.impl;

import com.example.computerscience.entity.ExamPaper;
import com.example.computerscience.entity.ExamPaperQuestion;
import com.example.computerscience.entity.Question;
import com.example.computerscience.entity.User;
import com.example.computerscience.repository.ExamPaperRepository;
import com.example.computerscience.repository.ExamPaperQuestionRepository;
import com.example.computerscience.repository.QuestionRepository;
import com.example.computerscience.service.ExamPaperService;
import com.example.computerscience.dto.ExamPaperDTO;
import com.example.computerscience.dto.PageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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

    @Autowired
    private com.example.computerscience.repository.ExamSessionRepository examSessionRepository;

    @Override
    @CacheEvict(value = "examPapers", allEntries = true)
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
    @CacheEvict(value = "examPapers", allEntries = true)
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
    @CacheEvict(value = "examPapers", allEntries = true)
    public void deleteExamPaper(Long paperId) {
        // First delete all exam sessions associated with this paper to avoid foreign
        // key constraints
        List<com.example.computerscience.entity.ExamSession> sessions = examSessionRepository.findByPaperId(paperId);
        if (!sessions.isEmpty()) {
            examSessionRepository.deleteAll(sessions);
        }
        examPaperRepository.deleteById(paperId);
    }

    @Override
    @Cacheable(value = "examPapers", key = "#paperId")
    public Optional<ExamPaper> getExamPaperById(Long paperId) {
        return examPaperRepository.findById(paperId);
    }

    @Override
    @Cacheable(value = "examPapers", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PageResponse<ExamPaperDTO> getAllExamPapers(Pageable pageable) {
        Page<ExamPaperDTO> page = examPaperRepository.findAll(pageable).map(this::convertToDTO);
        return new PageResponse<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize());
    }

    @Override
    @Cacheable(value = "examPapers", key = "'byUser_' + #user.id")
    public List<ExamPaperDTO> getExamPapersByCreatedBy(User user) {
        return examPaperRepository.findByCreatedBy(user).stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "examPapers", key = "'byStatus_' + #status")
    public List<ExamPaperDTO> getExamPapersByStatus(ExamPaper.PaperStatus status) {
        return examPaperRepository.findByStatus(status).stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    @CacheEvict(value = "examPapers", allEntries = true)
    public ExamPaper publishExamPaper(Long paperId, User publishedBy) {
        ExamPaper examPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        examPaper.setStatus(ExamPaper.PaperStatus.PUBLISHED);
        examPaper.setPublishedBy(publishedBy);
        examPaper.setPublishedAt(LocalDateTime.now());

        return examPaperRepository.save(examPaper);
    }

    @Override
    @CacheEvict(value = "examPapers", allEntries = true)
    public ExamPaper unpublishExamPaper(Long paperId) {
        ExamPaper examPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        examPaper.setStatus(ExamPaper.PaperStatus.DRAFT);
        examPaper.setPublishedBy(null);
        examPaper.setPublishedAt(null);

        return examPaperRepository.save(examPaper);
    }

    @Override
    @CacheEvict(value = "examPapers", allEntries = true)
    public ExamPaper disableExamPaper(Long paperId) {
        ExamPaper examPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        examPaper.setStatus(ExamPaper.PaperStatus.DISABLED);

        return examPaperRepository.save(examPaper);
    }

    @Override
    @CacheEvict(value = "examPapers", allEntries = true)
    public ExamPaper enableExamPaper(Long paperId) {
        ExamPaper examPaper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));

        examPaper.setStatus(ExamPaper.PaperStatus.DRAFT);

        return examPaperRepository.save(examPaper);
    }

    @Override
    @CacheEvict(value = "examPapers", allEntries = true)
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

        ExamPaperQuestion saved = examPaperQuestionRepository.save(paperQuestion);
        updatePaperTotalScore(examPaper);
        return saved;
    }

    @Override
    @CacheEvict(value = "examPapers", allEntries = true)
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
                updatePaperTotalScore(examPaper);
                break;
            }
        }
    }

    @Override
    @CacheEvict(value = "examPapers", allEntries = true)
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

        ExamPaperQuestion saved = examPaperQuestionRepository.save(existingPaperQuestion);
        updatePaperTotalScore(examPaper);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamPaperQuestion> getQuestionsByPaperId(Long paperId) {
        // Use the optimized repository method to fetch paper with questions in one go
        ExamPaper examPaper = examPaperRepository.findByIdWithQuestions(paperId)
                .orElseThrow(() -> new RuntimeException("Exam paper not found with id: " + paperId));
        return examPaper.getPaperQuestions();
    }

    @Override
    @Cacheable(value = "examPapers", key = "'search_' + #keyword + '_' + #pageable.pageNumber")
    public PageResponse<ExamPaperDTO> searchExamPapers(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllExamPapers(pageable);
        }
        Page<ExamPaperDTO> page = examPaperRepository.findByTitleContainingIgnoreCase(keyword, pageable)
                .map(this::convertToDTO);
        return new PageResponse<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize());
    }

    @Override
    @Cacheable(value = "examPapers", key = "'accessible_' + #user.id")
    public List<ExamPaperDTO> getAccessiblePapers(User user) {
        return examPaperRepository.findAccessiblePapers(user).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ExamPaperDTO convertToDTO(ExamPaper paper) {
        ExamPaperDTO dto = new ExamPaperDTO(paper);
        dto.setQuestionCount(examPaperQuestionRepository.countByExamPaperId(paper.getId()));
        return dto;
    }

    @Override
    @Cacheable(value = "examPapers", key = "'questionCount_' + #paperId")
    public Integer getQuestionCountByPaperId(Long paperId) {
        // 使用COUNT查询，不加载完整的题目列表，性能更优
        return examPaperQuestionRepository.countByExamPaperId(paperId);
    }

    private void updatePaperTotalScore(ExamPaper paper) {
        List<ExamPaperQuestion> paperQuestions = examPaperQuestionRepository.findByExamPaper(paper);
        int totalScore = paperQuestions.stream()
                .mapToInt(pq -> pq.getScore() != null ? pq.getScore() : 0)
                .sum();
        paper.setTotalScore(totalScore);
        paper.setUpdatedAt(LocalDateTime.now());
        examPaperRepository.save(paper);
    }
}
