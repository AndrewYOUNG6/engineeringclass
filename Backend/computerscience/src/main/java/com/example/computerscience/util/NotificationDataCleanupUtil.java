package com.example.computerscience.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 通知数据清理工具类
 * 用于修复数据库中无效的通知类型（如 RESOURCE_COMMENT）
 */
@Component
public class NotificationDataCleanupUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationDataCleanupUtil.class);
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    /**
     * 清理无效的通知类型
     * 将 RESOURCE_COMMENT 更新为 COMMENT_REPLY
     * 
     * @return 清理的记录数
     */
    @Transactional
    public int cleanupInvalidNotificationTypes() {
        try {
            // 1. 统计需要清理的记录数
            String countSql = "SELECT COUNT(*) FROM notifications WHERE type = ?";
            Integer count = jdbcTemplate.queryForObject(countSql, Integer.class, "RESOURCE_COMMENT");
            
            if (count == null || count == 0) {
                logger.info("没有需要清理的无效通知类型记录");
                return 0;
            }
            
            logger.info("发现 {} 条无效通知类型记录（RESOURCE_COMMENT），开始清理...", count);
            
            // 2. 执行清理：将 RESOURCE_COMMENT 更新为 COMMENT_REPLY
            String updateSql = "UPDATE notifications SET type = ?, updated_at = NOW() WHERE type = ?";
            int updatedCount = jdbcTemplate.update(updateSql, "COMMENT_REPLY", "RESOURCE_COMMENT");
            
            logger.info("成功清理 {} 条无效通知类型记录，已更新为 COMMENT_REPLY", updatedCount);
            
            // 3. 验证清理结果
            Integer remainingCount = jdbcTemplate.queryForObject(countSql, Integer.class, "RESOURCE_COMMENT");
            if (remainingCount != null && remainingCount > 0) {
                logger.warn("清理后仍有 {} 条 RESOURCE_COMMENT 记录，请检查", remainingCount);
            } else {
                logger.info("清理完成，所有无效通知类型已修复");
            }
            
            return updatedCount;
        } catch (Exception e) {
            logger.error("清理无效通知类型时发生错误", e);
            throw new RuntimeException("清理无效通知类型失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 检查是否存在无效的通知类型
     * 
     * @return 无效记录数
     */
    public int checkInvalidNotificationTypes() {
        try {
            String countSql = "SELECT COUNT(*) FROM notifications WHERE type = ?";
            Integer count = jdbcTemplate.queryForObject(countSql, Integer.class, "RESOURCE_COMMENT");
            return count != null ? count : 0;
        } catch (Exception e) {
            logger.error("检查无效通知类型时发生错误", e);
            return 0;
        }
    }
    
    /**
     * 获取所有无效通知类型的详细信息（用于调试）
     * 
     * @return 无效通知的ID列表（JSON格式）
     */
    public String getInvalidNotificationDetails() {
        try {
            String sql = "SELECT id, user_id, type, title, created_at FROM notifications WHERE type = ? LIMIT 100";
            return jdbcTemplate.query(sql, 
                (rs, rowNum) -> String.format("ID: %d, UserID: %d, Type: %s, Title: %s, CreatedAt: %s",
                    rs.getLong("id"),
                    rs.getLong("user_id"),
                    rs.getString("type"),
                    rs.getString("title"),
                    rs.getTimestamp("created_at")
                ),
                "RESOURCE_COMMENT"
            ).toString();
        } catch (Exception e) {
            logger.error("获取无效通知详情时发生错误", e);
            return "[]";
        }
    }
}

