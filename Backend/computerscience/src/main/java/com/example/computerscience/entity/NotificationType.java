package com.example.computerscience.entity;

/**
 * 通知类型枚举
 */
public enum NotificationType {
    SYSTEM("系统通知"),
    LEARNING_REMINDER("学习提醒"),
    QA_REPLY("用户通知"), // 问答回复属于用户通知
    COMMENT_REPLY("用户通知"), // 评论回复属于用户通知
    COMMENT_LIKE("用户通知"), // 评论点赞属于用户通知
    COMMENT_DELETE("用户通知"), // 评论删除属于用户通知
    REPLY_DELETE("用户通知"), // 回复删除属于用户通知
    FEEDBACK_REPLY("反馈回复");

    private final String description;

    NotificationType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
