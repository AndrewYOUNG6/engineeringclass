package com.example.computerscience.service;

import com.example.computerscience.entity.User;
import com.example.computerscience.entity.UserRole;
import com.example.computerscience.entity.UserStatus;
import com.example.computerscience.repository.UserRepository;
import com.example.computerscience.log.LogUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 用户服务层
 * 处理用户相关的业务逻辑
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CacheService cacheService;
    
    @Autowired(required = false)
    private com.example.computerscience.service.UserNotificationSettingsService userNotificationSettingsService;

    private static final Logger logger = LogUtils.getLogger(UserService.class);

    /**
     * 注册用户
     */
    @Transactional
    public User registerUser(User user) {
        // 检查邮箱是否已存在
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new com.example.computerscience.exception.ResourceConflictException(
                    "该邮箱已被注册", "email", user.getEmail());
        }

        // 检查用户名是否已存在
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new com.example.computerscience.exception.ResourceConflictException(
                    "该用户名已被使用", "username", user.getUsername());
        }

        // 设置默认状态
        if (user.getStatus() == null) {
            user.setStatus(UserStatus.ACTIVE);
        }

        // 设置默认角色
        if (user.getRole() == null) {
            user.setRole(UserRole.STUDENT);
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 设置创建时间和更新时间
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        // 保存用户
        User savedUser = userRepository.save(user);
        
        // 创建默认通知设置（所有通知默认开启）
        if (userNotificationSettingsService != null) {
            try {
                userNotificationSettingsService.getOrCreateSettings(savedUser.getId());
                LogUtils.info(logger, "用户注册时创建默认通知设置成功: userId={}", savedUser.getId());
            } catch (Exception e) {
                LogUtils.error(logger, "用户注册时创建通知设置失败: userId={}", savedUser.getId(), e);
                // 不影响注册流程，继续执行
            }
        }
        
        return savedUser;
    }

    /**
     * 用户登录
     */
    public User login(String username, String password) {
        LogUtils.methodStart(logger, "login");
        long startTime = System.currentTimeMillis();

        try {
            // 根据用户名或邮箱查找用户
            Optional<User> userOptional = userRepository.findByEmailOrUsername(username, username);

            if (!userOptional.isPresent()) {
                LogUtils.warn(logger, "登录失败: 用户不存在, username={}", username);
                throw new RuntimeException("用户不存在");
            }

            User user = userOptional.get();
            LogUtils.debug(logger, "找到用户: userId={}, email={}, status={}",
                    user.getId(), user.getEmail(), user.getStatus());

            // 检查密码
            if (!passwordEncoder.matches(password, user.getPassword())) {
                LogUtils.warn(logger, "登录失败: 密码错误, userId={}, email={}", user.getId(), user.getEmail());
                throw new RuntimeException("密码错误");
            }

            // 检查用户状态
            if (user.getStatus() != UserStatus.ACTIVE) {
                LogUtils.warn(logger, "登录失败: 用户状态异常, userId={}, email={}, status={}",
                        user.getId(), user.getEmail(), user.getStatus());
                throw new RuntimeException("用户状态异常");
            }

            // 更新最后登录时间
            LocalDateTime loginTime = LocalDateTime.now();
            user.setLastLoginTime(loginTime);
            userRepository.save(user);

            LogUtils.info(logger, "用户登录成功: userId={}, email={}, role={}, lastLoginTime={}",
                    user.getId(), user.getEmail(), user.getRole(), loginTime);

            return user;
        } finally {
            LogUtils.methodTime(logger, "login", startTime);
            LogUtils.methodEnd(logger, "login");
        }
    }

    /**
     * 根据ID查询用户
     */
    public Optional<User> findById(Long id) {
        // 构建缓存键
        String cacheKey = "user:id:" + id;

        // 尝试从Redis缓存获取用户数据
        Object cachedUser = cacheService.get(cacheKey);
        if (cachedUser != null) {
            System.out.println("从Redis缓存获取用户数据: " + id);
            return Optional.of((User) cachedUser);
        }

        // 如果缓存中没有数据，从数据库获取
        System.out.println("从数据库获取用户数据: " + id);
        Optional<User> user = userRepository.findById(id);

        // 如果找到了用户，将数据存入Redis缓存，设置30分钟过期时间
        if (user.isPresent()) {
            cacheService.set(cacheKey, user.get(), 1800);
        }

        return user;
    }

    /**
     * 根据邮箱查找用户
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * 根据用户名查找用户
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * 获取所有用户
     */
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * 分页获取用户
     */
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * 带分页、排序和搜索关键词的用户查询，并加入Redis缓存逻辑
     */
    public Page<User> findUsersWithPagination(int page, int size, String sortBy, String sortDir, String keyword) {
        // 构建缓存键
        String cacheKey = "users:page:" + page + ":size:" + size + ":sort:" + sortBy + ":dir:" + sortDir + ":keyword:"
                + (keyword != null ? keyword : "null");

        // 尝试从Redis缓存获取分页用户数据
        Object cachedPage = cacheService.get(cacheKey);
        if (cachedPage != null) {
            System.out.println("从Redis缓存获取用户分页数据");
            return (Page<User>) cachedPage;
        }

        // 如果缓存中没有数据，从数据库获取
        System.out.println("从数据库获取用户分页数据");
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<User> userPage;
        if (keyword != null && !keyword.isEmpty()) {
            userPage = userRepository.findByUsernameContainingOrEmailContaining(keyword, keyword, pageable);
        } else {
            userPage = userRepository.findAll(pageable);
        }

        // 将数据存入Redis缓存，设置30分钟过期时间
        cacheService.set(cacheKey, userPage, 1800);

        return userPage;
    }

    /**
     * 带分页、排序、搜索关键词、角色和状态筛选的用户查询
     */
    public Page<User> findUsersWithPaginationAndFilters(int page, int size, String sortBy, String sortDir,
            String keyword, String role, String status) {
        // 构建缓存键
        String cacheKey = "users:page:" + page + ":size:" + size + ":sort:" + sortBy + ":dir:" + sortDir + ":keyword:"
                + (keyword != null ? keyword : "null") + ":role:" + (role != null ? role : "null") + ":status:"
                + (status != null ? status : "null");

        // 尝试从Redis缓存获取分页用户数据
        Object cachedPage = cacheService.get(cacheKey);
        if (cachedPage != null) {
            System.out.println("从Redis缓存获取用户分页数据");
            return (Page<User>) cachedPage;
        }

        // 如果缓存中没有数据，从数据库获取
        System.out.println("从数据库获取用户分页数据");
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<User> userPage = userRepository.findAll(pageable);

        // 应用筛选条件
        if (keyword != null && !keyword.isEmpty()) {
            userPage = userRepository.findByUsernameContainingOrEmailContaining(keyword, keyword, pageable);
        }

        if (role != null && !role.isEmpty()) {
            UserRole userRole = UserRole.valueOf(role.toUpperCase());
            userPage = userRepository.findByRole(userRole, pageable);
        }

        if (status != null && !status.isEmpty()) {
            UserStatus userStatus = UserStatus.valueOf(status.toUpperCase());
            userPage = userRepository.findByStatus(userStatus, pageable);
        }

        // 将数据存入Redis缓存，设置30分钟过期时间
        cacheService.set(cacheKey, userPage, 1800);

        return userPage;
    }

    /**
     * 根据角色查找用户
     */
    public List<User> findByRole(UserRole role) {
        return userRepository.findByRole(role);
    }

    /**
     * 根据状态查找用户
     */
    public List<User> findByStatus(UserStatus status) {
        return userRepository.findByStatus(status);
    }

    /**
     * 更新用户信息
     */
    public User updateUser(Long id, User userDetails) {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            // 只更新非空字段
            if (userDetails.getUsername() != null) {
                user.setUsername(userDetails.getUsername());
            }
            if (userDetails.getEmail() != null) {
                user.setEmail(userDetails.getEmail());
            }
            if (userDetails.getName() != null) {
                user.setName(userDetails.getName());
            }
            if (userDetails.getPhoneNumber() != null) {
                user.setPhoneNumber(userDetails.getPhoneNumber());
            }
            if (userDetails.getAvatar() != null) {
                user.setAvatar(userDetails.getAvatar());
            }
            user.setUpdatedAt(LocalDateTime.now());
            return userRepository.save(user);
        }
        return null;
    }

    /**
     * 修改密码
     */
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (passwordEncoder.matches(oldPassword, user.getPassword())) {
                user.setPassword(passwordEncoder.encode(newPassword));
                user.setUpdatedAt(LocalDateTime.now());
                userRepository.save(user);
                return true;
            }
        }
        return false;
    }

    /**
     * 重置密码
     */
    public boolean resetPassword(String email, String newPassword) {
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);
            return true;
        }
        return false;
    }

    /**
     * 更新用户状态
     */
    public void updateUserStatus(Long userId, UserStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus(status);
        userRepository.save(user);

        // 清除相关的用户缓存
        String userCacheKey = "user:id:" + userId;
        String allUsersCacheKey = "users:all";
        String userCountCacheKey = "users:count";
        String activeUserCountCacheKey = "users:active_count";
        String roleStatsCacheKey = "users:role_stats";

        cacheService.delete(userCacheKey);
        cacheService.delete(allUsersCacheKey);
        cacheService.delete(userCountCacheKey);
        cacheService.delete(activeUserCountCacheKey);
        cacheService.delete(roleStatsCacheKey);

        System.out.println("已清除用户ID " + userId + " 相关的缓存");
    }

    /**
     * 更新用户角色
     */
    public boolean updateUserRole(Long userId, UserRole role) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setRole(role);
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);
            return true;
        }
        return false;
    }

    /**
     * 删除用户
     */
    public boolean deleteUser(Long userId) {
        if (userRepository.existsById(userId)) {
            userRepository.deleteById(userId);

            // 清除相关的用户缓存
            String userCacheKey = "user:id:" + userId;
            String allUsersCacheKey = "users:all";
            String userCountCacheKey = "users:count";
            String activeUserCountCacheKey = "users:active_count";
            String roleStatsCacheKey = "users:role_stats";

            cacheService.delete(userCacheKey);
            cacheService.delete(allUsersCacheKey);
            cacheService.delete(userCountCacheKey);
            cacheService.delete(activeUserCountCacheKey);
            cacheService.delete(roleStatsCacheKey);

            System.out.println("已清除用户ID " + userId + " 相关的缓存");
            return true;
        }
        return false;
    }

    /**
     * 统计用户数量
     */
    public long countUsers() {
        try {
            // 尝试从Redis缓存获取用户数量
            String cacheKey = "users:count";
            Object cachedCount = cacheService.get(cacheKey);

            if (cachedCount != null) {
                // 如果缓存中有数据，直接返回
                System.out.println("从Redis缓存获取用户数量");
                return (Long) cachedCount;
            }

            // 如果缓存中没有数据，从数据库获取
            System.out.println("从数据库获取用户数量");
            long count = userRepository.count();

            // 将数据存入Redis缓存，设置30分钟过期时间
            cacheService.set(cacheKey, count, 1800);

            return count;
        } catch (Exception e) {
            System.err.println("统计用户数量时发生错误: " + e.getMessage());
            throw new RuntimeException("无法统计用户数量", e);
        }
    }

    /**
     * 统计指定角色的用户数量
     */
    public long countUsersByRole(UserRole role) {
        return userRepository.countByRole(role);
    }

    /**
     * 统计指定状态的用户数量
     */
    public long countUsersByStatus(UserStatus status) {
        return userRepository.countByStatus(status);
    }

    /**
     * 搜索用户
     */
    public List<User> searchUsers(String keyword) {
        return userRepository.findByUsernameContainingOrNameContainingOrEmailContaining(keyword, keyword, keyword);
    }

    /**
     * 获取活跃用户列表
     */
    public List<User> getActiveUsers() {
        return userRepository.findByStatus(UserStatus.ACTIVE);
    }

    /**
     * 获取最近注册的用户
     */
    public List<User> getRecentUsers(int limit) {
        return userRepository.findTop5ByOrderByCreatedAtDesc();
    }

    /**
     * 获取所有用户（不包含密码）
     */
    public List<Map<String, Object>> findAllUsers() {
        try {
            // 尝试从Redis缓存获取用户数据
            String cacheKey = "users:all";
            Object cachedUsers = cacheService.get(cacheKey);

            if (cachedUsers != null) {
                // 如果缓存中有数据，直接返回
                System.out.println("从Redis缓存获取用户数据");
                return (List<Map<String, Object>>) cachedUsers;
            }

            // 如果缓存中没有数据，从数据库获取
            System.out.println("从数据库获取用户数据");
            List<User> users = userRepository.findAll();
            List<Map<String, Object>> userList = users.stream().map(user -> {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", user.getId());
                userMap.put("username", user.getUsername());
                userMap.put("email", user.getEmail());
                userMap.put("name", user.getName());
                userMap.put("role", user.getRole());
                userMap.put("status", user.getStatus());
                userMap.put("createdAt", user.getCreatedAt());
                userMap.put("updatedAt", user.getUpdatedAt());
                return userMap;
            }).collect(Collectors.toList());

            // 将数据存入Redis缓存，设置30分钟过期时间
            cacheService.set(cacheKey, userList, 1800);

            return userList;
        } catch (Exception e) {
            System.err.println("获取所有用户时发生错误: " + e.getMessage());
            throw new RuntimeException("无法获取用户列表", e);
        }
    }

    /**
     * 统计活跃用户数量
     */
    public long countActiveUsers() {
        try {
            // 尝试从Redis缓存获取活跃用户数量
            String cacheKey = "users:active_count";
            Object cachedCount = cacheService.get(cacheKey);

            if (cachedCount != null) {
                // 如果缓存中有数据，直接返回
                System.out.println("从Redis缓存获取活跃用户数量");
                return (Long) cachedCount;
            }

            // 如果缓存中没有数据，从数据库获取
            System.out.println("从数据库获取活跃用户数量");
            long count = userRepository.countByStatus(UserStatus.ACTIVE);

            // 将数据存入Redis缓存，设置30分钟过期时间
            cacheService.set(cacheKey, count, 1800);

            return count;
        } catch (Exception e) {
            System.err.println("统计活跃用户数量时发生错误: " + e.getMessage());
            throw new RuntimeException("无法统计活跃用户数量", e);
        }
    }

    /**
     * 按角色统计用户数量
     */
    public Map<String, Long> countUsersByRole() {
        try {
            // 尝试从Redis缓存获取用户角色统计
            String cacheKey = "users:role_stats";
            Object cachedStats = cacheService.get(cacheKey);

            if (cachedStats != null) {
                // 如果缓存中有数据，直接返回
                System.out.println("从Redis缓存获取用户角色统计");
                return (Map<String, Long>) cachedStats;
            }

            // 如果缓存中没有数据，从数据库获取
            System.out.println("从数据库获取用户角色统计");
            Map<String, Long> roleStats = new HashMap<>();
            for (UserRole role : UserRole.values()) {
                roleStats.put(role.name(), userRepository.countByRole(role));
            }

            // 将数据存入Redis缓存，设置30分钟过期时间
            cacheService.set(cacheKey, roleStats, 1800);

            return roleStats;
        } catch (Exception e) {
            System.err.println("按角色统计用户时发生错误: " + e.getMessage());
            throw new RuntimeException("无法按角色统计用户", e);
        }
    }

    /**
     * 查找最近注册的用户
     */
    public List<Map<String, Object>> findRecentUsers(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> userPage = userRepository.findAll(pageable);
        return userPage.getContent().stream().map(user -> {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("username", user.getUsername());
            userMap.put("email", user.getEmail());
            userMap.put("name", user.getName());
            userMap.put("role", user.getRole());
            userMap.put("createdAt", user.getCreatedAt());
            return userMap;
        }).collect(Collectors.toList());
    }

    /**
     * 验证邮箱是否可用
     */
    public boolean isEmailAvailable(String email) {
        return !userRepository.findByEmail(email).isPresent();
    }

    /**
     * 验证用户名是否可用
     */
    public boolean isUsernameAvailable(String username) {
        return !userRepository.findByUsername(username).isPresent();
    }

    /**
     * 按天统计用户增长（最近n天）
     */
    public List<Map<String, Object>> countUserGrowth(int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = now.minusDays(days);

        List<User> users = userRepository.findByCreatedAtAfter(startTime);

        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
        Map<String, Long> growthMap = users.stream()
                .collect(Collectors.groupingBy(u -> u.getCreatedAt().format(formatter), Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            String date = now.minusDays(i).format(formatter);
            Map<String, Object> item = new HashMap<>();
            item.put("label", date);
            item.put("value", growthMap.getOrDefault(date, 0L));
            // 为前端提供一个简单的百分比或高度值
            int val = growthMap.getOrDefault(date, 0L).intValue();
            item.put("height", val > 0 ? Math.min(100, val * 10 + 20) : 0);
            result.add(item);
        }
        return result;
    }
}