package com.example.computerscience.service;

import com.example.computerscience.entity.ExamPaper;
import com.example.computerscience.entity.ExamPaperQuestion;
import com.example.computerscience.entity.User;
import com.example.computerscience.dto.ExamPaperDTO;
import com.example.computerscience.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * 试卷服务接口
 */
public interface ExamPaperService {

    /**
     * 创建试卷
     */
    ExamPaper createExamPaper(ExamPaper examPaper, User createdBy);

    /**
     * 更新试卷
     */
    ExamPaper updateExamPaper(ExamPaper examPaper, Long paperId);

    /**
     * 删除试卷
     */
    void deleteExamPaper(Long paperId);

    /**
     * 根据ID查询试卷
     */
    Optional<ExamPaper> getExamPaperById(Long paperId);

    /**
     * 查询所有试卷
     */
    PageResponse<ExamPaperDTO> getAllExamPapers(Pageable pageable);

    /**
     * 根据创建者查询试卷
     */
    List<ExamPaperDTO> getExamPapersByCreatedBy(User user);

    /**
     * 根据状态查询试卷
     */
    List<ExamPaperDTO> getExamPapersByStatus(ExamPaper.PaperStatus status);

    /**
     * 发布试卷
     */
    ExamPaper publishExamPaper(Long paperId, User publishedBy);

    /**
     * 撤销发布试卷
     */
    ExamPaper unpublishExamPaper(Long paperId);

    /**
     * 禁用试卷
     */
    ExamPaper disableExamPaper(Long paperId);

    /**
     * 启用试卷
     */
    ExamPaper enableExamPaper(Long paperId);

    /**
     * 向试卷添加题目
     */
    ExamPaperQuestion addQuestionToPaper(Long paperId, Long questionId, Integer order, Integer score);

    /**
     * 从试卷移除题目
     */
    void removeQuestionFromPaper(Long paperId, Long questionId);

    /**
     * 更新试卷中的题目
     */
    ExamPaperQuestion updatePaperQuestion(Long paperId, Long questionId, Integer order, Integer score);

    /**
     * 获取试卷中的所有题目
     */
    List<ExamPaperQuestion> getQuestionsByPaperId(Long paperId);

    /**
     * 搜索试卷
     */
    PageResponse<ExamPaperDTO> searchExamPapers(String keyword, Pageable pageable);

    /**
     * 获取用户可访问的试卷
     */
    List<ExamPaperDTO> getAccessiblePapers(User user);

    /**
     * 获取试卷的题目数量（优化性能，避免加载完整题目列表）
     */
    Integer getQuestionCountByPaperId(Long paperId);
}
