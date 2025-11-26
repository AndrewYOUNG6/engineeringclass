package com.example.computerscience.repository;

import com.example.computerscience.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 反馈数据访问接口
 */
@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    
    /**
     * 根据反馈类型查询
     */
    List<Feedback> findByType(String type);
    
    /**
     * 根据处理状态查询
     */
    List<Feedback> findByStatus(String status);
    
    /**
     * 根据创建时间范围查询
     */
    List<Feedback> findByCreatedAtBetween(java.util.Date startDate, java.util.Date endDate);
    
    /**
     * 根据联系方式查询
     */
    List<Feedback> findByContact(String contact);

    /**
     * 根据标题或内容搜索反馈
     */
    List<Feedback> findByTitleContainingOrContentContaining(String title, String content);
}