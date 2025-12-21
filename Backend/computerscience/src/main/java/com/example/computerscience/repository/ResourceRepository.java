package com.example.computerscience.repository;

import com.example.computerscience.entity.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 学习资源数据访问层
 * 继承JpaRepository获得基本的CRUD操作
 */
@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {
    
    /**
     * 根据学科查询资源
     */
    List<Resource> findBySubject(String subject);
    
    /**
     * 根据学科查询资源（分页）
     */
    Page<Resource> findBySubject(String subject, Pageable pageable);
    
    /**
     * 根据类型查询资源
     */
    List<Resource> findByType(String type);
    
    /**
     * 根据类型查询资源（分页）
     */
    Page<Resource> findByType(String type, Pageable pageable);
    
    /**
     * 根据学科和类型查询资源
     */
    List<Resource> findBySubjectAndType(String subject, String type);
    
    /**
     * 根据学科和类型查询资源（分页）
     */
    Page<Resource> findBySubjectAndType(String subject, String type, Pageable pageable);
    
    /**
     * 根据难度查询资源
     */
    List<Resource> findByDifficulty(String difficulty);
    
    /**
     * 根据上传者查询资源
     */
    @Query("SELECT r FROM Resource r WHERE r.createdBy.id = :userId")
    List<Resource> findByCreatedById(@Param("userId") Long userId);
    
    /**
     * 根据上传者查询资源（分页）
     */
    @Query("SELECT r FROM Resource r WHERE r.createdBy.id = :userId")
    Page<Resource> findByCreatedById(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * 搜索：标题或描述包含关键词
     */
    @Query("SELECT r FROM Resource r WHERE r.title LIKE CONCAT('%', :keyword, '%') OR r.description LIKE CONCAT('%', :keyword, '%')")
    List<Resource> searchByKeyword(@Param("keyword") String keyword);
    
    /**
     * 搜索：标题或描述包含关键词（分页）
     */
    @Query("SELECT r FROM Resource r WHERE r.title LIKE CONCAT('%', :keyword, '%') OR r.description LIKE CONCAT('%', :keyword, '%')")
    Page<Resource> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 搜索：标题或描述包含关键词（分页，指定状态）
     */
    @Query("SELECT r FROM Resource r WHERE (r.title LIKE CONCAT('%', :keyword, '%') OR r.description LIKE CONCAT('%', :keyword, '%')) AND r.status = :status")
    Page<Resource> searchByKeywordAndStatus(@Param("keyword") String keyword, @Param("status") String status, Pageable pageable);
    
    /**
     * 增加浏览次数
     * 注意：此方法必须在事务中调用
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Resource r SET r.viewCount = COALESCE(r.viewCount, 0) + 1, r.updatedAt = CURRENT_TIMESTAMP WHERE r.id = :id")
    int incrementViewCount(@Param("id") Long id);
    
    /**
     * 增加下载次数
     * 注意：此方法必须在事务中调用
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Resource r SET r.downloadCount = COALESCE(r.downloadCount, 0) + 1, r.updatedAt = CURRENT_TIMESTAMP WHERE r.id = :id")
    int incrementDownloadCount(@Param("id") Long id);
    
    
    /**
     * 按创建时间倒序查询（最新资源）
     */
    List<Resource> findTop10ByOrderByCreatedAtDesc();
    
    /**
     * 按浏览次数倒序查询（热门资源）
     */
    List<Resource> findTop10ByOrderByViewCountDesc();
    
    /**
     * 按下载次数倒序查询（热门下载）
     */
    List<Resource> findTop10ByOrderByDownloadCountDesc();
    
    /**
     * 根据章节查询资源
     */
    List<Resource> findBySubjectAndChapter(String subject, String chapter);
    
    /**
     * 根据章节查询资源（分页）
     */
    Page<Resource> findBySubjectAndChapter(String subject, String chapter, Pageable pageable);
    
    /**
     * 根据状态查询资源
     */
    List<Resource> findByStatus(String status);
    
    /**
     * 根据状态查询资源（分页）
     */
    Page<Resource> findByStatus(String status, Pageable pageable);
    
    /**
     * 根据学科和状态查询资源
     */
    List<Resource> findBySubjectAndStatus(String subject, String status);
    
    /**
     * 根据学科和状态查询资源（分页）
     */
    Page<Resource> findBySubjectAndStatus(String subject, String status, Pageable pageable);
    
    /**
     * 根据类型和状态查询资源（分页）
     */
    Page<Resource> findByTypeAndStatus(String type, String status, Pageable pageable);
    
    /**
     * 根据学科、类型和状态查询资源（分页）
     */
    Page<Resource> findBySubjectAndTypeAndStatus(String subject, String type, String status, Pageable pageable);
    
    /**
     * 根据学科、章节和状态查询资源
     */
    List<Resource> findBySubjectAndChapterAndStatus(String subject, String chapter, String status);
    
    /**
     * 根据学科、章节和状态查询资源（分页）
     */
    Page<Resource> findBySubjectAndChapterAndStatus(String subject, String chapter, String status, Pageable pageable);
    
    /**
     * 根据学科、类型、章节和状态查询资源（分页）
     */
    Page<Resource> findBySubjectAndTypeAndChapterAndStatus(String subject, String type, String chapter, String status, Pageable pageable);
    
    /**
     * 根据创建者和状态查询资源
     */
    @Query("SELECT r FROM Resource r WHERE r.createdBy.id = :userId AND r.status = :status")
    List<Resource> findByCreatedByIdAndStatus(@Param("userId") Long userId, @Param("status") String status);
    
    /**
     * 根据创建者查询资源（包含所有状态）
     */
    @Query("SELECT r FROM Resource r WHERE r.createdBy.id = :userId ORDER BY r.createdAt DESC")
    List<Resource> findByCreatedByIdOrderByCreatedAtDesc(@Param("userId") Long userId);
    
    /**
     * 查询已发布的资源（按创建时间倒序）
     */
    List<Resource> findByStatusOrderByCreatedAtDesc(String status);
    
    /**
     * 查询已发布的资源（按浏览次数倒序）
     */
    List<Resource> findByStatusOrderByViewCountDesc(String status);
}

