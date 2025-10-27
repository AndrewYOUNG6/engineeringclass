package com.example.computerscience.entity;

import java.util.List;

/**
 * 学习资源实体类
 */
public class Resource {
    private Long id;
    private String title;
    private String description;
    private String subject; // 学科领域（数据结构、操作系统等）
    private String type; // 资源类型（视频、文档、习题等）
    private String difficulty; // 难度等级（初级、中级、高级）
    private String url; // 资源链接
    private Long duration; // 时长（分钟）
    private Integer downloadCount; // 下载次数
    private Integer viewCount; // 浏览次数
    private List<String> tags; // 标签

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
        this.tags = tags;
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
        this.tags = tags;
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
                ", duration=" + duration +
                ", downloadCount=" + downloadCount +
                ", viewCount=" + viewCount +
                ", tags=" + tags +
                '}';
    }
}