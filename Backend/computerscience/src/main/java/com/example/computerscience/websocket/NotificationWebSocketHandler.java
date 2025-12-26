package com.example.computerscience.websocket;

import com.example.computerscience.entity.Notification;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 通知WebSocket处理器
 */
@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationWebSocketHandler.class);
    
    // 存储用户ID和WebSocket会话的映射
    private final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从session中获取用户ID（需要在连接时通过查询参数传递）
        Long userId = getUserIdFromSession(session);
        if (userId != null) {
            userSessions.put(userId, session);
            logger.info("用户 {} 建立WebSocket连接", userId);
        } else {
            logger.warn("无法从WebSocket会话中获取用户ID，关闭连接");
            session.close();
        }
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = getUserIdFromSession(session);
        if (userId != null) {
            userSessions.remove(userId);
            logger.info("用户 {} 关闭WebSocket连接", userId);
        }
    }
    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // 处理客户端发送的消息（如心跳包）
        logger.debug("收到WebSocket消息: {}", message.getPayload());
        
        // 可以在这里处理心跳等消息
        // 简单的心跳响应
        if ("ping".equals(message.getPayload())) {
            session.sendMessage(new TextMessage("pong"));
        }
    }
    
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        logger.error("WebSocket传输错误", exception);
        Long userId = getUserIdFromSession(session);
        if (userId != null) {
            userSessions.remove(userId);
        }
    }
    
    /**
     * 向指定用户发送通知
     */
    public void sendNotificationToUser(Long userId, Notification notification) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                Map<String, Object> message = new java.util.HashMap<>();
                message.put("type", "notification");
                message.put("data", convertNotificationToMap(notification));
                
                String json = objectMapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(json));
                
                logger.debug("向用户 {} 推送通知: {}", userId, notification.getTitle());
            } catch (IOException e) {
                logger.error("向用户 {} 推送通知失败", userId, e);
                // 移除失效的会话
                userSessions.remove(userId);
            }
        } else {
            logger.debug("用户 {} 不在线，无法推送通知", userId);
        }
    }
    
    /**
     * 从WebSocket会话中获取用户ID
     * 支持从查询参数或URI路径中获取
     */
    private Long getUserIdFromSession(WebSocketSession session) {
        try {
            // 从查询参数获取
            String query = session.getUri().getQuery();
            if (query != null) {
                String[] params = query.split("&");
                for (String param : params) {
                    String[] keyValue = param.split("=");
                    if (keyValue.length == 2 && "userId".equals(keyValue[0])) {
                        return Long.parseLong(keyValue[1]);
                    }
                }
            }
            
            // 从URI路径获取（如 /ws/notifications/{userId}）
            String path = session.getUri().getPath();
            String[] parts = path.split("/");
            if (parts.length > 0) {
                String lastPart = parts[parts.length - 1];
                return Long.parseLong(lastPart);
            }
        } catch (Exception e) {
            logger.error("解析用户ID失败", e);
        }
        return null;
    }
    
    /**
     * 将通知实体转换为Map
     */
    private Map<String, Object> convertNotificationToMap(Notification notification) {
        Map<String, Object> map = new java.util.HashMap<>();
        map.put("id", notification.getId());
        map.put("userId", notification.getUserId());
        map.put("type", notification.getType().name());
        map.put("typeDescription", notification.getType().getDescription());
        map.put("title", notification.getTitle());
        map.put("content", notification.getContent());
        map.put("relatedId", notification.getRelatedId());
        map.put("relatedType", notification.getRelatedType());
        map.put("resourceId", notification.getResourceId());  // 添加资源ID
        // 确保isRead始终返回布尔值，处理可能的NULL情况
        map.put("isRead", notification.getIsRead() != null ? notification.getIsRead() : false);
        map.put("createdAt", notification.getCreatedAt().toString());
        return map;
    }
    
    /**
     * 获取在线用户数量
     */
    public int getOnlineUserCount() {
        return userSessions.size();
    }
}

