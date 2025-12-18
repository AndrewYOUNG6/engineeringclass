package com.example.computerscience.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 学习资源实体类
 * 对应数据库中的learning_resources表
 */
@Entity
@Table(name = "learning_resources")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Resource {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false, length = 50)
    private String subject; // 学科领域（数据结构、操作系统等）
    
    @Column(length = 100)
    private String chapter; // 章节名称（如：线性表、树与二叉树等）
    
    @Column(nullable = false, length = 20)
    private String type; // 资源类型（video, document, exercise, image, text, other）
    
    @Column(length = 20)
    private String resourceMode; // 资源模式：TEXT（纯文本）、FILE（文件）
    
    @Column(length = 10)
    private String difficulty; // 难度等级（初级、中级、高级）
    
    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content; // 纯文本资源的内容（富文本HTML）
    
    @Column(name = "status", length = 20, nullable = false)
    private String status = "PUBLISHED"; // 发布状态：PUBLISHED（已发布）、DRAFT（草稿）
    
    @Column(length = 500)
    private String url; // 文件访问URL：/api/files/文件名
    
    @Column(name = "file_name", length = 255)
    private String fileName; // 原始文件名
    
    @Column(name = "file_size")
    private Long fileSize; // 文件大小（字节）
    
    @Column(name = "duration")
    private Long duration; // 时长（分钟）
    
    @Column(name = "download_count", nullable = false)
    private Integer downloadCount = 0;
    
    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;
    
    // 使用 @ElementCollection 存储标签列表
    // TiDB 支持 JSON，但使用 @ElementCollection 更通用
    @ElementCollection
    @CollectionTable(name = "resource_tags", joinColumns = @JoinColumn(name = "resource_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    @JsonIgnore  // 直接忽略这个字段，避免序列化问题
    private User createdBy; // 上传者
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (downloadCount == null) {
            downloadCount = 0;
        }
        if (viewCount == null) {
            viewCount = 0;
        }
        if (tags == null) {
            tags = new ArrayList<>();
        }
        if (status == null) {
            status = "PUBLISHED";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 业务方法：增加浏览次数
    public void incrementViewCount() {
        if (viewCount == null) {
            viewCount = 0;
        }
        viewCount++;
    }
    
    // 业务方法：增加下载次数
    public void incrementDownloadCount() {
        if (downloadCount == null) {
            downloadCount = 0;
        }
        downloadCount++;
    }
    
    // 构造函数
    public Resource() {}

    public Resource(Long id, String title, String description, String subject, String type, 
                   String difficulty, String url, Long duration, Integer downloadCount, 
                   Integer viewCount, List<String> tags) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.type = type;
        this.difficulty = difficulty;
        this.url = url;
        this.duration = duration;
        this.downloadCount = downloadCount;
        this.viewCount = viewCount;
        this.tags = tags != null ? tags : new ArrayList<>();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public Long getDuration() {
        return duration;
    }

    public void setDuration(Long duration) {
        this.duration = duration;
    }

    public Integer getDownloadCount() {
        return downloadCount;
    }

    public void setDownloadCount(Integer downloadCount) {
        this.downloadCount = downloadCount;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags != null ? tags : new ArrayList<>();
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }
    
    /**
     * 获取创建者ID（用于前端权限检查）
     * @return 创建者ID，如果不存在则返回null
     */
    @JsonProperty("createdById")
    public Long getCreatedById() {
        return createdBy != null ? createdBy.getId() : null;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getChapter() {
        return chapter;
    }

    public void setChapter(String chapter) {
        this.chapter = chapter;
    }

    public String getResourceMode() {
        return resourceMode;
    }

    public void setResourceMode(String resourceMode) {
        this.resourceMode = resourceMode;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Resource{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", subject='" + subject + '\'' +
                ", type='" + type + '\'' +
                ", difficulty='" + difficulty + '\'' +
                ", url='" + url + '\'' +
                ", fileName='" + fileName + '\'' +
                ", fileSize=" + fileSize +
                ", duration=" + duration +
                ", downloadCount=" + downloadCount +
                ", viewCount=" + viewCount +
                ", tags=" + tags +
                ", chapter='" + chapter + '\'' +
                ", resourceMode='" + resourceMode + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
