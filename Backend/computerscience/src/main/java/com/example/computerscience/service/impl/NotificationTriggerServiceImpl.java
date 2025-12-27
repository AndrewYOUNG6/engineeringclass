package com.example.computerscience.service.impl;

import com.example.computerscience.entity.*;
import com.example.computerscience.repository.*;
import com.example.computerscience.service.NotificationService;
import com.example.computerscience.service.NotificationTriggerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 通知触发服务实现类
 */
@Service
public class NotificationTriggerServiceImpl implements NotificationTriggerService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationTriggerServiceImpl.class);
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private QaQuestionRepository qaQuestionRepository;
    
    @Autowired
    private QaAnswerRepository qaAnswerRepository;
    
    @Autowired
    private ResourceCommentRepository resourceCommentRepository;
    
    @Autowired
    private ResourceCommentReplyRepository resourceCommentReplyRepository;
    
    @Autowired
    private ResourceRepository resourceRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserNotificationSettingsRepository userNotificationSettingsRepository;
    
    @Override
    @Transactional
    public void triggerQaReplyNotification(Long questionId, Long answerId, Long answerUserId) {
        try {
            Optional<QaQuestion> questionOpt = qaQuestionRepository.findById(questionId);
            if (!questionOpt.isPresent()) {
                logger.warn("问题不存在: {}", questionId);
                return;
            }
            
            QaQuestion question = questionOpt.get();
            Long questionUserId = question.getUser().getId();
            
            // 不给自己发通知
            if (questionUserId.equals(answerUserId)) {
                return;
            }
            
            Optional<QaAnswer> answerOpt = qaAnswerRepository.findById(answerId);
            if (!answerOpt.isPresent()) {
                logger.warn("回答不存在: {}", answerId);
                return;
            }
            
            Optional<User> answerUserOpt = userRepository.findById(answerUserId);
            String answerUserName = answerUserOpt.isPresent() ? answerUserOpt.get().getName() : "某用户";
            
            String title = "您的问题有了新回复";
            String content = String.format("%s 回复了您的问题《%s》", answerUserName, question.getTitle());
            
            Notification notification = notificationService.createNotification(
                questionUserId,
                NotificationType.QA_REPLY,
                title,
                content,
                questionId,
                "QUESTION"
            );
            if (notification != null) {
                logger.info("问答回复通知创建成功: questionId={}, questionUserId={}, answerUserId={}, notificationId={}", 
                    questionId, questionUserId, answerUserId, notification.getId());
            } else {
                logger.warn("问答回复通知创建失败或用户已关闭通知: questionId={}, questionUserId={}", 
                    questionId, questionUserId);
            }
        } catch (Exception e) {
            logger.error("触发问答回复通知失败: questionId={}, answerUserId={}", questionId, answerUserId, e);
        }
    }
    
    @Override
    @Transactional
    public void triggerCommentReplyNotification(Long commentId, Long replyId, Long replyUserId) {
        try {
            Optional<ResourceComment> commentOpt = resourceCommentRepository.findById(commentId);
            if (!commentOpt.isPresent()) {
                logger.warn("评论不存在: {}", commentId);
                return;
            }
            
            ResourceComment comment = commentOpt.get();
            Long commentUserId = comment.getUser().getId();
            Long resourceId = comment.getResource().getId();  // 获取资源ID
            
            // 不给自己发通知
            if (commentUserId.equals(replyUserId)) {
                return;
            }
            
            Optional<ResourceCommentReply> replyOpt = resourceCommentReplyRepository.findById(replyId);
            if (!replyOpt.isPresent()) {
                logger.warn("回复不存在: {}", replyId);
                return;
            }
            
            Optional<User> replyUserOpt = userRepository.findById(replyUserId);
            String replyUserName = replyUserOpt.isPresent() ? replyUserOpt.get().getName() : "某用户";
            
            String title = "您的评论有了新回复";
            String content = String.format("%s 回复了您的评论", replyUserName);
            
            Notification notification = notificationService.createNotification(
                commentUserId,
                NotificationType.COMMENT_REPLY,
                title,
                content,
                commentId,
                "COMMENT",
                resourceId  // 传递资源ID
            );
            if (notification != null) {
                logger.info("评论回复通知创建成功: commentId={}, commentUserId={}, replyUserId={}, notificationId={}", 
                    commentId, commentUserId, replyUserId, notification.getId());
            } else {
                logger.warn("评论回复通知创建失败或用户已关闭通知: commentId={}, commentUserId={}", 
                    commentId, commentUserId);
            }
        } catch (Exception e) {
            logger.error("触发评论回复通知失败: commentId={}, replyUserId={}", commentId, replyUserId, e);
        }
    }
    
    @Override
    @Transactional
    public void triggerCommentLikeNotification(Long commentId, Long likeUserId) {
        try {
            Optional<ResourceComment> commentOpt = resourceCommentRepository.findById(commentId);
            if (!commentOpt.isPresent()) {
                logger.warn("评论不存在: {}", commentId);
                return;
            }
            
            ResourceComment comment = commentOpt.get();
            Long commentUserId = comment.getUser().getId();
            Long resourceId = comment.getResource().getId();  // 获取资源ID
            
            // 不给自己发通知
            if (commentUserId.equals(likeUserId)) {
                return;
            }
            
            Optional<User> likeUserOpt = userRepository.findById(likeUserId);
            String likeUserName = likeUserOpt.isPresent() ? likeUserOpt.get().getName() : "某用户";
            
            String title = "您的评论被点赞了";
            String content = String.format("%s 点赞了您的评论", likeUserName);
            
            Notification notification = notificationService.createNotification(
                commentUserId,
                NotificationType.COMMENT_LIKE,
                title,
                content,
                commentId,
                "COMMENT",
                resourceId  // 传递资源ID
            );
            if (notification != null) {
                logger.info("评论点赞通知创建成功: commentId={}, commentUserId={}, likeUserId={}, notificationId={}", 
                    commentId, commentUserId, likeUserId, notification.getId());
            } else {
                logger.warn("评论点赞通知创建失败或用户已关闭通知: commentId={}, commentUserId={}", 
                    commentId, commentUserId);
            }
        } catch (Exception e) {
            logger.error("触发评论点赞通知失败: commentId={}, likeUserId={}", commentId, likeUserId, e);
        }
    }
    
    @Override
    @Transactional
    public void triggerCommentDeleteNotification(Long commentId, Long commentUserId, Long resourceId) {
        try {
            String title = "您的评论已被删除";
            String content = "您发布的评论因违反社区规范已被删除";
            
            notificationService.createNotification(
                commentUserId,
                NotificationType.COMMENT_DELETE,
                title,
                content,
                commentId,
                "COMMENT",
                resourceId  // 传递资源ID
            );
        } catch (Exception e) {
            logger.error("触发评论删除通知失败", e);
        }
    }
    
    @Override
    @Transactional
    public void triggerResourceCommentNotification(Long resourceId, Long commentId, Long commentUserId) {
        try {
            Optional<Resource> resourceOpt = resourceRepository.findById(resourceId);
            if (!resourceOpt.isPresent()) {
                logger.warn("资源不存在: {}", resourceId);
                return;
            }
            
            Resource resource = resourceOpt.get();
            User resourceCreator = resource.getCreatedBy();
            if (resourceCreator == null) {
                logger.warn("资源发布者不存在: resourceId={}", resourceId);
                return;
            }
            
            Long resourceCreatorId = resourceCreator.getId();
            
            // 不给自己发通知（如果资源发布者自己评论，不发送通知）
            if (resourceCreatorId.equals(commentUserId)) {
                logger.debug("资源发布者自己评论，不发送通知: resourceId={}, commentUserId={}", resourceId, commentUserId);
                return;
            }
            
            Optional<User> commentUserOpt = userRepository.findById(commentUserId);
            String commentUserName = commentUserOpt.isPresent() ? commentUserOpt.get().getName() : "某用户";
            
            String title = "您的资源有了新评论";
            String content = String.format("%s 评论了您的资源《%s》", commentUserName, resource.getTitle());
            
            Notification notification = notificationService.createNotification(
                resourceCreatorId,
                NotificationType.RESOURCE_COMMENT,
                title,
                content,
                commentId,
                "COMMENT",
                resourceId  // 传递资源ID
            );
            if (notification != null) {
                logger.info("资源评论通知创建成功: resourceId={}, resourceCreatorId={}, commentId={}, commentUserId={}, notificationId={}", 
                    resourceId, resourceCreatorId, commentId, commentUserId, notification.getId());
            } else {
                logger.warn("资源评论通知创建失败或用户已关闭通知: resourceId={}, resourceCreatorId={}", 
                    resourceId, resourceCreatorId);
            }
        } catch (Exception e) {
            logger.error("触发资源评论通知失败: resourceId={}, commentId={}, commentUserId={}", resourceId, commentId, commentUserId, e);
        }
    }
    
    @Override
    @Transactional
    public void triggerLearningReminder(Long resourceId) {
        try {
            Optional<Resource> resourceOpt = resourceRepository.findById(resourceId);
            if (!resourceOpt.isPresent()) {
                logger.warn("资源不存在: {}", resourceId);
                return;
            }
            
            Resource resource = resourceOpt.get();
            Long resourceCreatorId = resource.getCreatedBy() != null ? 
                resource.getCreatedBy().getId() : null;
            
            // 获取所有学生用户
            List<User> allStudents = userRepository.findByRole(UserRole.STUDENT);
            if (allStudents.isEmpty()) {
                logger.info("没有学生用户需要通知");
                return;
            }
            
            // 获取所有学生ID（排除发布者）
            List<Long> allStudentIds = allStudents.stream()
                .map(User::getId)
                .filter(id -> !id.equals(resourceCreatorId)) // 排除发布者
                .collect(Collectors.toList());
            
            if (allStudentIds.isEmpty()) {
                logger.info("没有需要通知的学生用户（可能只有发布者本人）");
                return;
            }
            
            // 在数据库层面过滤出开启学习提醒的学生ID（方案四优化）
            List<Long> enabledStudentIds = userNotificationSettingsRepository
                .findEnabledStudentIdsForLearningReminder(allStudentIds, UserRole.STUDENT);
            
            if (enabledStudentIds.isEmpty()) {
                logger.info("没有开启学习提醒的学生用户");
                return;
            }
            
            String title = "新资源发布";
            String content = String.format("新资源《%s》已发布，快来学习吧！", resource.getTitle());
            
            // 使用优化后的批量创建通知方法（批量插入优化）
            notificationService.batchCreateNotificationsOptimized(
                enabledStudentIds,
                NotificationType.LEARNING_REMINDER,
                title,
                content,
                resourceId,
                "RESOURCE",
                resourceId
            );
            
            logger.info("学习资源发布提醒已触发: resourceId={}, enabledStudents={}, totalStudents={}, resourceCreatorId={}", 
                resourceId, enabledStudentIds.size(), allStudentIds.size(), resourceCreatorId);
        } catch (Exception e) {
            logger.error("触发学习资源发布提醒失败: resourceId={}", resourceId, e);
        }
    }
}

