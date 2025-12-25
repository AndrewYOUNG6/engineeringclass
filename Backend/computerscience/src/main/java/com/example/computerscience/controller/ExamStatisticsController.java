package com.example.computerscience.controller;

import com.example.computerscience.dto.ExamStatisticsDTO;
import com.example.computerscience.entity.User;
import com.example.computerscience.service.ExamStatisticsService;
import com.example.computerscience.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 模拟考试统计控制器
 */
@RestController
@RequestMapping("/api/exam")
public class ExamStatisticsController {

    @Autowired
    private ExamStatisticsService examStatisticsService;

    @Autowired
    private UserService userService;

    /**
     * 辅助方法：根据用户ID字符串获取用户对象
     */
    private User getUser(String userIdStr) {
        Long userId = Long.parseLong(userIdStr);
        return userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    /**
     * 获取当前用户的模拟考试统计数据
     * GET /api/exam/statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getExamStatistics(@RequestHeader("X-User-Id") String userIdStr) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 获取当前用户
            User currentUser = getUser(userIdStr);

            // 获取统计数据
            ExamStatisticsDTO statistics = examStatisticsService.getUserExamStatistics(currentUser);

            response.put("success", true);
            response.put("message", "获取统计数据成功");
            response.put("data", statistics);

            return ResponseEntity.ok(response);

        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "无效的用户ID");
            return ResponseEntity.status(400).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取统计数据失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 获取指定试卷的统计数据
     * GET /api/exam/papers/{id}/stats
     */
    @GetMapping("/papers/{id}/stats")
    public ResponseEntity<Map<String, Object>> getPaperStatistics(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 注意：统计数据是公共的或教师/管理员可看的，这里可以添加权限校验
            // 但为了简单，先直接返回
            Map<String, Object> stats = examStatisticsService.getPaperStatistics(id);

            response.put("success", true);
            response.put("data", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取试卷统计数据失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
