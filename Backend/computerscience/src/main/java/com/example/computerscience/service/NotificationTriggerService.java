package com.example.computerscience.service;

/**
 * 通知触发服务接口
 * 用于在业务操作时触发相应的通知
 */
public interface NotificationTriggerService {
    
    /**
     * 触发问答回复通知
     * @param questionId 问题ID
     * @param answerId 回答ID
     * @param answerUserId 回答用户ID
     */
    void triggerQaReplyNotification(Long questionId, Long answerId, Long answerUserId);
    
    /**
     * 触发评论回复通知
     * @param commentId 评论ID
     * @param replyId 回复ID
     * @param replyUserId 回复用户ID
     */
    void triggerCommentReplyNotification(Long commentId, Long replyId, Long replyUserId);
    
    /**
     * 触发评论点赞通知
     * @param commentId 评论ID
     * @param likeUserId 点赞用户ID
     */
    void triggerCommentLikeNotification(Long commentId, Long likeUserId);
    
    /**
     * 触发回复点赞通知
     * @param replyId 回复ID
     * @param likeUserId 点赞用户ID
     */
    void triggerReplyLikeNotification(Long replyId, Long likeUserId);
    
    /**
     * 触发评论删除通知
     * @param commentId 评论ID
     * @param commentUserId 评论用户ID
     * @param resourceId 资源ID
     */
    void triggerCommentDeleteNotification(Long commentId, Long commentUserId, Long resourceId);
    
    /**
     * 触发回复删除通知
     * @param replyId 回复ID
     * @param replyUserId 回复用户ID
     * @param resourceId 资源ID
     */
    void triggerReplyDeleteNotification(Long replyId, Long replyUserId, Long resourceId);
    
    /**
     * 触发学习资源发布提醒
     * @param resourceId 资源ID
     */
    void triggerLearningReminder(Long resourceId);
}

