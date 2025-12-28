package com.example.computerscience.controller;

import com.example.computerscience.annotation.RequiresPermission;
import com.example.computerscience.entity.User;
import com.example.computerscience.entity.UserRole;
import com.example.computerscience.entity.UserStatus;
import com.example.computerscience.service.UserService;
import com.example.computerscience.service.CloudStorageService;
import com.example.computerscience.service.RoleService;
import com.example.computerscience.config.FileUploadConfig;
import com.example.computerscience.log.LogUtils;
import com.example.computerscience.util.XssSanitizer;
import com.example.computerscience.exception.InputLengthExceededException;
import com.example.computerscience.exception.ResourceConflictException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import com.example.computerscience.util.XssUtils;
import javax.servlet.http.HttpServletRequest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/auth")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired(required = false)
    private CloudStorageService cloudStorageService;

    @Autowired
    private FileUploadConfig fileUploadConfig;

    @Autowired
    private RoleService roleService;

    @Autowired
    private com.example.computerscience.service.LoginLogService loginLogService;

    @Autowired(required = false)
    private com.example.computerscience.service.CacheService cacheService;

    private static final Logger logger = LogUtils.getLogger(UserController.class);

    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 如果是多级代理，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 登录接口
     */
    @PostMapping(value = "/login", consumes = "application/json")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest,
            HttpServletRequest request) {
        String email = loginRequest.get("email");
        String password = loginRequest.get("password");
        String clientIp = getClientIpAddress(request);

        Map<String, Object> response = new HashMap<>();

        // 记录登录尝试
        LogUtils.info(logger, "用户尝试登录: email={}, ip={}", email, clientIp);

        // 参数验证 1: 基本非空验证
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            LogUtils.warn(logger, "登录失败: 参数为空, email={}, ip={}", email, clientIp);
            response.put("success", false);
            response.put("message", "邮箱和密码不能为空");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        // 去除首尾空格
        email = email.trim();
        password = password.trim();

        // 验证密码非空（trim后）
        if (password.isEmpty()) {
            LogUtils.warn(logger, "登录失败: 密码为空, email={}, ip={}", email, clientIp);
            response.put("success", false);
            response.put("message", "密码不能为空");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        // 验证邮箱格式
        String emailRegex = "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$";
        if (!email.matches(emailRegex)) {
            LogUtils.warn(logger, "登录失败: 邮箱格式无效, email={}, ip={}", email, clientIp);
            response.put("success", false);
            response.put("message", "邮箱格式无效");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        // 参数验证 2: 长度限制
        if (email.length() > 256) {
            LogUtils.warn(logger, "登录失败: 邮箱长度超限, emailLen={}, ip={}", email.length(), clientIp);
            response.put("success", false);
            response.put("message", "邮箱长度不能超过256字符");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        if (password.length() > 1000) {
            LogUtils.warn(logger, "登录失败: 密码长度超限, ip={}", clientIp);
            response.put("success", false);
            response.put("message", "密码长度不能超过1000字符");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        // 输入长度验证（防止缓冲区溢出）
        try {
            XssSanitizer.validateLength(email, XssSanitizer.MAX_EMAIL_LENGTH, "邮箱地址");
            XssSanitizer.validateLength(password, XssSanitizer.MAX_PASSWORD_LENGTH, "密码");
        } catch (InputLengthExceededException e) {
            LogUtils.warn(logger, "登录失败: 输入长度超过限制, email={}, ip={}, 错误={}", email, clientIp, e.getMessage());
            response.put("success", false);
            response.put("message", e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        User user = null;
        String errorMessage = null;
        String userAgent = request.getHeader("User-Agent");
        try {
            user = userService.login(email, password);
            // 登录成功日志
            LogUtils.info(logger, "用户登录成功: userId={}, email={}, role={}, ip={}",
                    user.getId(), email, user.getRole(), clientIp);
            // 记录登录成功日志到数据库
            loginLogService.logLoginSuccess(user.getId(), user.getUsername(), user.getEmail(),
                    clientIp, userAgent);
        } catch (RuntimeException e) {
            // 记录登录失败日志
            errorMessage = e.getMessage();
            LogUtils.warn(logger, "用户登录失败: email={}, 原因={}, ip={}", email, errorMessage, clientIp);
            // 记录登录失败日志到数据库
            loginLogService.logLoginFailure(email, clientIp, userAgent, errorMessage);
            // 登录失败，user保持为null
        } catch (Exception e) {
            // 记录系统异常日志
            errorMessage = e.getMessage();
            LogUtils.error(logger, "用户登录异常: email={}, 错误={}, ip={}", email, errorMessage, clientIp, e);
            // 记录登录失败日志到数据库
            loginLogService.logLoginFailure(email, clientIp, userAgent, errorMessage);
        }

        if (user != null) {
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("user", user);

            // 根据角色确定跳转页面 - 简化逻辑，直接根据角色代码判断
            String redirectPage = "/model";
            UserRole userRole = user.getRole();
            Set<String> permissionCodes = new java.util.HashSet<>();

            // 优先使用User实体中保存的原始角色代码
            String roleCode = user.getRoleCode();
            logger.info("用户 {} 登录，UserRole: {}, roleCode: {}", user.getEmail(), userRole, roleCode);

            if (roleCode == null || roleCode.isEmpty()) {
                // 如果没有保存原始角色代码，使用UserRole枚举值
                roleCode = userRole.name();
                logger.info("用户 {} 没有保存roleCode，使用UserRole枚举值: {}", user.getEmail(), roleCode);
            }

            // 查找对应的Role实体
            java.util.Optional<com.example.computerscience.entity.Role> roleOpt = roleService.getRoleByCode(roleCode);

            if (roleOpt.isPresent()) {
                com.example.computerscience.entity.Role roleEntity = roleOpt.get();
                // 获取权限（已通过 @EntityGraph 预加载）
                Set<com.example.computerscience.entity.PermissionEntity> permissions = roleEntity.getPermissions();
                if (permissions != null && !permissions.isEmpty()) {
                    permissionCodes = permissions.stream()
                            .map(com.example.computerscience.entity.PermissionEntity::getCode)
                            .collect(java.util.stream.Collectors.toSet());
                    logger.info("用户 {} 使用角色 {} 登录，找到权限: {}", user.getEmail(), roleCode, permissionCodes);
                } else {
                    logger.info("用户 {} 使用角色 {} 登录，但该角色没有权限", user.getEmail(), roleCode);
                }
            } else {
                logger.warn("用户 {} 使用角色代码 {} 登录，但在数据库中找不到该角色", user.getEmail(), roleCode);
            }

            // 根据角色代码直接判断跳转页面
            switch (roleCode) {
                case "STUDENT":
                    redirectPage = "/model";
                    break;
                case "TEACHER":
                    redirectPage = "/instructor";
                    break;
                case "ADMIN":
                    redirectPage = "/admin";
                    break;
                default:
                    // 自定义角色：如果有权限，跳转到管理页面；否则跳转到学生页面
                    if (!permissionCodes.isEmpty()) {
                        redirectPage = "/admin";
                        logger.info("用户 {} 是自定义角色 {}，有权限，跳转到管理页面", user.getEmail(), roleCode);
                    } else {
                        redirectPage = "/model";
                        logger.info("用户 {} 是自定义角色 {}，无权限，跳转到学生页面", user.getEmail(), roleCode);
                    }
                    break;
            }

            response.put("redirectPage", redirectPage);

            // 返回用户权限列表（用于前端菜单过滤）
            // 将Set转换为List，确保前端能正确解析
            List<String> permissionList = new java.util.ArrayList<>(permissionCodes);
            response.put("permissions", permissionList);
            logger.info("返回用户权限列表: {}", permissionList);

            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            // 根据错误信息返回更具体的提示和状态码
            HttpStatus statusCode = HttpStatus.UNAUTHORIZED; // 默认401

            if (errorMessage != null && errorMessage.contains("不存在")) {
                response.put("message", "用户不存在");
                statusCode = HttpStatus.UNAUTHORIZED; // 用户不存在返回401
            } else if (errorMessage != null && errorMessage.contains("密码")) {
                response.put("message", "密码错误");
                statusCode = HttpStatus.UNAUTHORIZED; // 密码错误返回401
            } else if (errorMessage != null && errorMessage.contains("状态")) {
                response.put("message", "用户状态异常，无法登录");
                statusCode = HttpStatus.UNAUTHORIZED; // 状态异常返回401
            } else {
                response.put("message", "邮箱或密码错误");
                statusCode = HttpStatus.UNAUTHORIZED; // 默认返回401
            }

            return new ResponseEntity<>(response, statusCode);
        }
    }

    /**
     * 注册接口
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> registerRequest) {
        String email = registerRequest.get("email");
        String password = registerRequest.get("password");
        String name = registerRequest.get("name");
        String role = registerRequest.get("role");

        Map<String, Object> response = new HashMap<>();

        try {
            // 1. 基本字段非空验证（逐个验证，提供明确的错误消息）
            if (email == null || email.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "邮箱地址不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (password == null || password.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "密码不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (name == null || name.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "姓名不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (role == null || role.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "角色不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            // 去除首尾空格
            email = email.trim();
            password = password.trim();
            name = name.trim();
            role = role.trim();

            // 2. 输入长度验证（防止缓冲区溢出）
            try {
                XssSanitizer.validateLength(email, XssSanitizer.MAX_EMAIL_LENGTH, "邮箱地址");
                XssSanitizer.validateLength(password, XssSanitizer.MAX_PASSWORD_LENGTH, "密码");
                XssSanitizer.validateLength(name, XssSanitizer.MAX_NAME_LENGTH, "用户名");
                XssSanitizer.validateLength(role, 20, "角色");
            } catch (InputLengthExceededException e) {
                logger.warn("输入长度超过限制: {}", e.getMessage());
                response.put("success", false);
                response.put("message", e.getMessage());
                return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(response);
            }

            // 3. XSS攻击检测和防护（严格模式：检测到XSS直接拒绝，不进行清理）
            // 对于姓名字段，不允许包含任何HTML标签或脚本
            if (XssSanitizer.containsXss(email)) {
                logger.warn("检测到XSS攻击尝试: email={}", email);
                response.put("success", false);
                response.put("message", "邮箱地址包含非法字符，请检查后重试");
                return ResponseEntity.badRequest().body(response);
            }

            if (XssSanitizer.containsXss(name)) {
                logger.warn("检测到XSS攻击尝试: name={}", name);
                response.put("success", false);
                response.put("message", "姓名包含非法字符，不允许包含HTML标签或脚本，请检查后重试");
                return ResponseEntity.badRequest().body(response);
            }

            if (XssSanitizer.containsXss(role)) {
                logger.warn("检测到XSS攻击尝试: role={}", role);
                response.put("success", false);
                response.put("message", "角色包含非法字符，请检查后重试");
                return ResponseEntity.badRequest().body(response);
            }

            // 额外检查：姓名字段不允许包含任何HTML标签（更严格的检查）
            if (name.matches(".*<[^>]+>.*")) {
                logger.warn("检测到姓名包含HTML标签: name={}", name);
                response.put("success", false);
                response.put("message", "姓名不允许包含HTML标签");
                return ResponseEntity.badRequest().body(response);
            }

            // 4. 清理输入数据（移除恶意脚本和转义特殊字符）
            // 注意：email、name、role已经在步骤1中trim过了
            // 即使通过了XSS检测，也要进行清理以确保安全
            email = XssSanitizer.sanitizeEmail(email);
            name = XssSanitizer.sanitizeName(name);

            // 5. 邮箱格式严格验证（使用正则表达式）
            String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
            Pattern emailPattern = Pattern.compile(emailRegex);
            if (!emailPattern.matcher(email).matches()) {
                response.put("success", false);
                response.put("message", "邮箱格式不正确，请输入有效的邮箱地址");
                return ResponseEntity.badRequest().body(response);
            }

            // 6. 密码强度验证
            // 6.1 密码长度验证（最小长度）
            if (password == null || password.length() < XssSanitizer.MIN_PASSWORD_LENGTH) {
                response.put("success", false);
                response.put("message", String.format("密码长度不足，至少需要%d个字符", XssSanitizer.MIN_PASSWORD_LENGTH));
                return ResponseEntity.badRequest().body(response);
            }

            // 6.2 密码长度验证（最大长度）
            if (password.length() > XssSanitizer.MAX_PASSWORD_LENGTH) {
                response.put("success", false);
                response.put("message", String.format("密码长度过长，最多允许%d个字符", XssSanitizer.MAX_PASSWORD_LENGTH));
                return ResponseEntity.badRequest().body(response);
            }

            // 6.3 密码格式验证：应包含字母和数字，长度6-20位
            String passwordRegex = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,20}$";
            if (!password.matches(passwordRegex)) {
                response.put("success", false);
                response.put("message", "密码应包含字母和数字，长度6-20位");
                return ResponseEntity.badRequest().body(response);
            }

            // 7. 用户名长度验证（1-50个字符）
            if (name.length() < 1) {
                response.put("success", false);
                response.put("message", "用户名不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            // XSS 过滤：对用户输入的姓名进行净化
            String cleanName = XssUtils.stripXss(name);
            if (!name.equals(cleanName)) {
                logger.warn("检测到恶意脚本注入注册姓名: {}", name);
            }
            name = cleanName;

            logger.info("尝试注册用户: email={}, role={}", email, role);

            // 创建用户对象
            User user = new User();
            user.setEmail(email);
            user.setPassword(password);
            user.setName(name);
            user.setUsername(email); // 使用邮箱作为用户名

            // 设置角色 - 支持动态角色
            String roleUpper = role.trim().toUpperCase();
            try {

                // 首先尝试从数据库查找角色
                java.util.Optional<com.example.computerscience.entity.Role> dbRole = roleService
                        .getRoleByCode(roleUpper);

                if (dbRole.isPresent()) {
                    // 如果找到数据库中的角色，映射到UserRole枚举
                    String roleCode = dbRole.get().getCode();
                    com.example.computerscience.entity.Role dbRoleEntity = dbRole.get();

                    // 检查该角色是否有任何管理权限
                    // 强制触发懒加载：调用 size() 会触发数据库查询
                    Set<com.example.computerscience.entity.PermissionEntity> permissions = dbRoleEntity
                            .getPermissions();
                    boolean hasPermission = false;
                    if (permissions != null) {
                        // 强制触发懒加载：调用 size() 会触发数据库查询
                        int permissionCount = permissions.size();
                        hasPermission = permissionCount > 0;
                        logger.info("角色 {} 的权限数量: {}", roleCode, permissionCount);
                        if (permissionCount > 0) {
                            // 打印权限列表用于调试
                            permissions.forEach(p -> logger.info("  - 权限: {} ({})", p.getCode(), p.getName()));
                        }
                    } else {
                        logger.warn("角色 {} 的权限集合为 null", roleCode);
                    }

                    boolean isDefaultRole = dbRoleEntity.getIsDefault() != null && dbRoleEntity.getIsDefault();

                    switch (roleCode) {
                        case "STUDENT":
                            user.setRole(UserRole.STUDENT);
                            break;
                        case "TEACHER":
                            user.setRole(UserRole.TEACHER);
                            break;
                        case "ADMIN":
                            user.setRole(UserRole.ADMIN);
                            break;
                        default:
                            // 对于自定义角色，如果有管理权限，映射到ADMIN；否则映射到STUDENT
                            if (hasPermission) {
                                logger.info("自定义角色: {} 有管理权限, 映射到ADMIN", roleCode);
                                user.setRole(UserRole.ADMIN);
                            } else {
                                logger.info("自定义角色: {} 无管理权限, 映射到STUDENT", roleCode);
                                user.setRole(UserRole.STUDENT);
                            }
                    }

                    // 保存原始角色代码到User实体和响应中，用于登录时判断
                    // 无论是否默认角色，都保存角色代码
                    user.setRoleCode(roleCode);
                    logger.info("用户 {} 注册，保存角色代码: {}, UserRole: {}", email, roleCode, user.getRole());
                    if (!isDefaultRole) {
                        // 自定义角色，也在响应中返回原始角色代码
                        response.put("originalRoleCode", roleCode);
                    }
                } else {
                    // 如果数据库中没有找到，使用旧的映射逻辑（向后兼容）
                    // 但仍然保存原始角色代码
                    user.setRoleCode(roleUpper);
                    switch (roleUpper) {
                        case "LEARNER":
                            user.setRole(UserRole.STUDENT);
                            break;
                        case "INSTRUCTOR":
                            user.setRole(UserRole.TEACHER);
                            break;
                        case "ADMIN":
                            user.setRole(UserRole.ADMIN);
                            break;
                        default:
                            try {
                                user.setRole(UserRole.valueOf(roleUpper));
                            } catch (IllegalArgumentException e) {
                                logger.warn("无效的角色: {}, 默认为STUDENT", role);
                                user.setRole(UserRole.STUDENT);
                            }
                    }
                }
            } catch (Exception e) {
                logger.warn("设置角色失败: {}, 默认为STUDENT, 错误: {}", role, e.getMessage());
                user.setRole(UserRole.STUDENT);
            }

            userService.registerUser(user);
            logger.info("用户注册成功: {}", email);

            response.put("success", true);
            response.put("message", "注册成功");
            // 返回原始角色代码，用于登录时判断
            response.put("originalRoleCode", roleUpper);
            return ResponseEntity.ok(response);

        } catch (ResourceConflictException e) {
            // 资源冲突异常（重复邮箱、用户名等）- 返回409状态码
            logger.warn("用户注册失败 (资源冲突): {}, 错误: {}", email, e.getMessage());
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        } catch (RuntimeException e) {
            String errorMessage = e.getMessage();
            logger.error("用户注册失败 (Runtime): {}, 错误: {}", email, errorMessage, e);
            response.put("success", false);
            response.put("message", "注册失败：" + errorMessage);
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("用户注册异常 (System): {}, 错误: {}", email, e.getMessage(), e);
            response.put("success", false);
            response.put("message", "系统错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 发送验证码接口（忘记密码第一步）
     */
    @PostMapping("/forgot-password/send-code")
    public Map<String, Object> sendVerificationCode(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        Map<String, Object> response = new HashMap<>();

        // 验证邮箱格式
        if (email == null || email.isEmpty()) {
            response.put("success", false);
            response.put("message", "邮箱不能为空");
            return response;
        }

        // 输入长度验证（防止缓冲区溢出）
        try {
            XssSanitizer.validateLength(email, XssSanitizer.MAX_EMAIL_LENGTH, "邮箱地址");
        } catch (InputLengthExceededException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }

        // 验证邮箱是否存在
        try {
            java.util.Optional<User> userOpt = userService.findByEmail(email);
            if (!userOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "该邮箱未注册");
                return response;
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "验证邮箱失败");
            return response;
        }

        // 模拟发送验证码（实际不发送，接受任意4位数字）
        response.put("success", true);
        response.put("message", "验证码已发送（请输入任意4位数字）");
        return response;
    }

    /**
     * 验证验证码接口（忘记密码第二步）
     */
    @PostMapping("/forgot-password/verify-code")
    public Map<String, Object> verifyCode(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String verificationCode = request.get("verificationCode");

        Map<String, Object> response = new HashMap<>();

        // 验证参数
        if (email == null || email.isEmpty()) {
            response.put("success", false);
            response.put("message", "邮箱不能为空");
            return response;
        }

        if (verificationCode == null || verificationCode.isEmpty()) {
            response.put("success", false);
            response.put("message", "验证码不能为空");
            return response;
        }

        // 输入长度验证（防止缓冲区溢出）
        try {
            XssSanitizer.validateLength(email, XssSanitizer.MAX_EMAIL_LENGTH, "邮箱地址");
            XssSanitizer.validateLength(verificationCode, 10, "验证码");
        } catch (InputLengthExceededException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }

        // 验证验证码格式：必须是4位数字
        if (!verificationCode.matches("^\\d{4}$")) {
            response.put("success", false);
            response.put("message", "验证码必须是4位数字");
            return response;
        }

        // 验证邮箱是否存在
        try {
            java.util.Optional<User> userOpt = userService.findByEmail(email);
            if (!userOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "该邮箱未注册");
                return response;
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "验证邮箱失败");
            return response;
        }

        // 接受任意4位数字作为验证码
        response.put("success", true);
        response.put("message", "验证码验证成功");
        return response;
    }

    /**
     * 重置密码接口（忘记密码第三步）
     */
    @PostMapping("/forgot-password/reset")
    public Map<String, Object> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String verificationCode = request.get("verificationCode");
        String newPassword = request.get("newPassword");

        Map<String, Object> response = new HashMap<>();

        // 验证必填字段
        if (email == null || email.isEmpty()) {
            response.put("success", false);
            response.put("message", "邮箱不能为空");
            return response;
        }

        if (verificationCode == null || verificationCode.isEmpty()) {
            response.put("success", false);
            response.put("message", "验证码不能为空");
            return response;
        }

        if (newPassword == null || newPassword.isEmpty()) {
            response.put("success", false);
            response.put("message", "新密码不能为空");
            return response;
        }

        // 输入长度验证（防止缓冲区溢出）
        try {
            XssSanitizer.validateLength(email, XssSanitizer.MAX_EMAIL_LENGTH, "邮箱地址");
            XssSanitizer.validateLength(verificationCode, 10, "验证码");
            XssSanitizer.validateLength(newPassword, XssSanitizer.MAX_PASSWORD_LENGTH, "新密码");
        } catch (InputLengthExceededException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }

        // 验证验证码格式：必须是4位数字
        if (!verificationCode.matches("^\\d{4}$")) {
            response.put("success", false);
            response.put("message", "验证码必须是4位数字");
            return response;
        }

        // 验证密码强度
        // 密码长度验证（最小长度）
        if (newPassword == null || newPassword.length() < XssSanitizer.MIN_PASSWORD_LENGTH) {
            response.put("success", false);
            response.put("message", String.format("密码长度不足，至少需要%d个字符", XssSanitizer.MIN_PASSWORD_LENGTH));
            return response;
        }

        // 密码长度验证（最大长度）
        if (newPassword.length() > XssSanitizer.MAX_PASSWORD_LENGTH) {
            response.put("success", false);
            response.put("message", String.format("密码长度过长，最多允许%d个字符", XssSanitizer.MAX_PASSWORD_LENGTH));
            return response;
        }

        // 密码格式验证：应包含字母和数字，长度6-20位
        String passwordRegex = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,20}$";
        if (!newPassword.matches(passwordRegex)) {
            response.put("success", false);
            response.put("message", "密码应包含字母和数字，长度6-20位");
            return response;
        }

        // 重置密码
        boolean result = false;
        try {
            result = userService.resetPassword(email, newPassword);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }

        if (result) {
            response.put("success", true);
            response.put("message", "密码重置成功");
        } else {
            response.put("success", false);
            response.put("message", "该邮箱未注册");
        }

        return response;
    }

    /**
     * 获取所有用户信息（管理员功能）
     * 支持分页、搜索和筛选
     */
    @GetMapping("/users")
    @RequiresPermission(resource = "/api/auth/users", action = "READ")
    public Map<String, Object> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 获取分页用户数据（不包含密码）
            Page<User> userPage = userService.findUsersWithPaginationAndFilters(page, size, sortBy, sortDir, search,
                    role, status);

            response.put("success", true);
            response.put("data", userPage);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户列表失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 获取用户统计信息（使用Redis缓存）
     */
    @GetMapping("/users/stats")
    @RequiresPermission(resource = "/api/auth/users/stats", action = "READ")
    public ResponseEntity<Map<String, Object>> getUserStats() {
        Map<String, Object> response = new HashMap<>();
        String cacheKey = "system:stats:users";

        try {
            // 先尝试从Redis缓存获取
            Map<String, Object> cachedStats = null;
            if (cacheService != null) {
                cachedStats = (Map<String, Object>) cacheService.get(cacheKey);
            }

            if (cachedStats != null) {
                logger.info("从Redis缓存获取用户统计数据");
                response.put("success", true);
                response.put("data", cachedStats);
                return ResponseEntity.ok(response);
            }

            // 缓存不存在，重新计算
            logger.info("缓存不存在，重新计算用户统计数据");
            Map<String, Long> usersByRole = userService.countUsersByRole();
            Map<String, Object> stats = new HashMap<>();
            stats.put("total", userService.countUsers());
            stats.put("active", userService.countActiveUsers());
            stats.put("studentUsers", usersByRole.getOrDefault("STUDENT", 0L));
            stats.put("teacherUsers", usersByRole.getOrDefault("TEACHER", 0L));

            // 存入Redis缓存（不设置过期时间）
            if (cacheService != null) {
                cacheService.set(cacheKey, stats);
                logger.info("用户统计数据已缓存到Redis");
            }

            response.put("success", true);
            response.put("data", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取用户统计失败", e);
            response.put("success", false);
            response.put("message", "获取用户统计失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 刷新用户统计信息（管理员手动触发）
     */
    @PostMapping("/users/stats/refresh")
    @RequiresPermission(resource = "/api/auth/users/stats", action = "UPDATE")
    public ResponseEntity<Map<String, Object>> refreshUserStats() {
        Map<String, Object> response = new HashMap<>();
        String cacheKey = "system:stats:users";

        try {
            logger.info("手动刷新用户统计数据");
            // 重新计算统计数据
            Map<String, Long> usersByRole = userService.countUsersByRole();
            Map<String, Object> stats = new HashMap<>();
            stats.put("total", userService.countUsers());
            stats.put("active", userService.countActiveUsers());
            stats.put("studentUsers", usersByRole.getOrDefault("STUDENT", 0L));
            stats.put("teacherUsers", usersByRole.getOrDefault("TEACHER", 0L));

            // 更新Redis缓存
            if (cacheService != null) {
                cacheService.set(cacheKey, stats);
                logger.info("用户统计数据已刷新并更新到Redis");
            }

            response.put("success", true);
            response.put("message", "统计数据已刷新");
            response.put("data", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("刷新用户统计失败", e);
            response.put("success", false);
            response.put("message", "刷新统计数据失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取用户增长统计信息
     */
    @GetMapping("/users/growth")
    @RequiresPermission(resource = "/api/auth/users/stats", action = "READ")
    public ResponseEntity<Map<String, Object>> getUserGrowth(@RequestParam(defaultValue = "7") int period) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Map<String, Object>> growthData = userService.countUserGrowth(period);
            response.put("success", true);
            response.put("data", growthData);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户增长统计失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 更新用户状态（管理员功能）
     */
    @PutMapping("/users/{userId}/status")
    @RequiresPermission(resource = "/api/auth/users/status", action = "UPDATE")
    public Map<String, Object> updateUserStatus(@PathVariable Long userId,
            @RequestBody Map<String, String> statusRequest) {
        Map<String, Object> response = new HashMap<>();

        try {
            String statusStr = statusRequest.get("status");
            if (statusStr == null || statusStr.isEmpty()) {
                response.put("success", false);
                response.put("message", "状态不能为空");
                return response;
            }

            // 将前端状态值映射到后端枚举值
            UserStatus status;
            switch (statusStr.toLowerCase()) {
                case "active":
                    status = UserStatus.ACTIVE;
                    break;
                case "inactive":
                    status = UserStatus.INACTIVE;
                    break;
                case "banned":
                case "suspended":
                    status = UserStatus.SUSPENDED;
                    break;
                default:
                    response.put("success", false);
                    response.put("message", "无效的状态值");
                    return response;
            }

            userService.updateUserStatus(userId, status);
            response.put("success", true);
            response.put("message", "用户状态更新成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新用户状态失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 删除用户（管理员功能）
     */
    @DeleteMapping("/users/{userId}")
    @RequiresPermission(resource = "/api/auth/users", action = "DELETE")
    public Map<String, Object> deleteUser(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();

        try {
            boolean result = userService.deleteUser(userId);
            if (result) {
                response.put("success", true);
                response.put("message", "用户删除成功");
            } else {
                response.put("success", false);
                response.put("message", "用户不存在");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除用户失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 编辑用户信息（管理员功能）
     */
    @PutMapping("/users/{userId}")
    @RequiresPermission(resource = "/api/auth/users", action = "UPDATE")
    public ResponseEntity<Map<String, Object>> updateUser(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> updateRequest) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 验证用户是否存在
            java.util.Optional<User> userOpt = userService.findById(userId);
            if (!userOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            User user = userOpt.get();

            // 更新字段
            if (updateRequest.containsKey("name")) {
                String name = (String) updateRequest.get("name");
                if (name == null || name.trim().isEmpty()) {
                    response.put("success", false);
                    response.put("message", "姓名不能为空");
                    return ResponseEntity.badRequest().body(response);
                }
                user.setName(name.trim());
            }

            if (updateRequest.containsKey("email")) {
                String email = (String) updateRequest.get("email");
                if (email == null || email.trim().isEmpty()) {
                    response.put("success", false);
                    response.put("message", "邮箱不能为空");
                    return ResponseEntity.badRequest().body(response);
                }

                email = email.trim();

                // 验证邮箱格式
                String emailRegex = "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$";
                if (!email.matches(emailRegex)) {
                    response.put("success", false);
                    response.put("message", "邮箱格式无效");
                    return ResponseEntity.badRequest().body(response);
                }

                // 检查邮箱唯一性（排除当前用户）
                java.util.Optional<User> existingUser = userService.findByEmail(email);
                if (existingUser.isPresent() && !existingUser.get().getId().equals(userId)) {
                    response.put("success", false);
                    response.put("message", "该邮箱已被其他用户使用");
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
                }

                user.setEmail(email);
                user.setUsername(email); // 同步更新username
            }

            if (updateRequest.containsKey("phoneNumber")) {
                String phoneNumber = (String) updateRequest.get("phoneNumber");
                user.setPhoneNumber(phoneNumber != null ? phoneNumber.trim() : null);
            }

            if (updateRequest.containsKey("role")) {
                String roleStr = (String) updateRequest.get("role");
                if (roleStr != null && !roleStr.trim().isEmpty()) {
                    try {
                        UserRole role = UserRole.valueOf(roleStr.trim().toUpperCase());
                        user.setRole(role);
                    } catch (IllegalArgumentException e) {
                        response.put("success", false);
                        response.put("message", "无效的角色值");
                        return ResponseEntity.badRequest().body(response);
                    }
                }
            }

            // 保存更新
            userService.updateUser(userId, user);

            // 清除相关缓存
            if (cacheService != null) {
                cacheService.delete("system:stats:users");
                logger.info("用户信息已更新，清除统计缓存");
            }

            logger.info("用户信息已更新: userId={}", userId);

            response.put("success", true);
            response.put("message", "用户信息更新成功");
            response.put("data", user);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("更新用户信息失败: userId={}", userId, e);
            response.put("success", false);
            response.put("message", "更新用户信息失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取当前用户信息（个人中心）
     */
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getCurrentUserProfile(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 检查认证
            if (userIdStr == null || userIdStr.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "请先登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            // 解析用户ID
            Long userId = null;
            try {
                userId = Long.parseLong(userIdStr.trim());
            } catch (NumberFormatException e) {
                response.put("success", false);
                response.put("message", "无效的用户ID");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            // 获取用户信息
            java.util.Optional<User> userOptional = userService.findById(userId);
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                // 构建用户信息（不包含密码）
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", user.getId());
                userMap.put("username", user.getUsername());
                userMap.put("email", user.getEmail());
                userMap.put("name", user.getName());
                userMap.put("phoneNumber", user.getPhoneNumber());
                userMap.put("avatar", user.getAvatar());
                userMap.put("role", user.getRole());
                userMap.put("status", user.getStatus());
                userMap.put("createdAt", user.getCreatedAt());
                userMap.put("updatedAt", user.getUpdatedAt());

                response.put("success", true);
                response.put("data", userMap);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户信息失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 更新当前用户信息（个人中心）
     */
    @PutMapping("/profile")
    public Map<String, Object> updateCurrentUserProfile(
            @RequestBody Map<String, Object> profileData,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 解析用户ID
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    response.put("success", false);
                    response.put("message", "无效的用户ID");
                    return response;
                }
            } else {
                response.put("success", false);
                response.put("message", "请先登录");
                return response;
            }

            // 获取用户信息
            java.util.Optional<User> userOptional = userService.findById(userId);
            if (!userOptional.isPresent()) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return response;
            }

            // 创建更新对象
            User userDetails = new User();

            // 更新字段（只更新提供的字段）
            if (profileData.containsKey("username")) {
                Object username = profileData.get("username");
                userDetails.setUsername(username != null ? username.toString() : null);
            }
            if (profileData.containsKey("email")) {
                Object email = profileData.get("email");
                userDetails.setEmail(email != null ? email.toString() : null);
            }
            if (profileData.containsKey("name")) {
                Object name = profileData.get("name");
                userDetails.setName(name != null ? name.toString() : null);
            }
            if (profileData.containsKey("phoneNumber")) {
                Object phoneNumber = profileData.get("phoneNumber");
                userDetails.setPhoneNumber(phoneNumber != null ? phoneNumber.toString() : null);
            }
            if (profileData.containsKey("avatar")) {
                Object avatar = profileData.get("avatar");
                userDetails.setAvatar(avatar != null ? avatar.toString() : null);
            }

            // 更新用户信息
            User updatedUser = userService.updateUser(userId, userDetails);
            if (updatedUser != null) {
                // 构建返回的用户信息
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", updatedUser.getId());
                userMap.put("username", updatedUser.getUsername());
                userMap.put("email", updatedUser.getEmail());
                userMap.put("name", updatedUser.getName());
                userMap.put("phoneNumber", updatedUser.getPhoneNumber());
                userMap.put("avatar", updatedUser.getAvatar());
                userMap.put("role", updatedUser.getRole());
                userMap.put("status", updatedUser.getStatus());
                userMap.put("createdAt", updatedUser.getCreatedAt());
                userMap.put("updatedAt", updatedUser.getUpdatedAt());

                response.put("success", true);
                response.put("message", "更新成功");
                response.put("data", userMap);
            } else {
                response.put("success", false);
                response.put("message", "更新失败");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新用户信息失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 上传头像（个人中心）
     */
    @PostMapping("/profile/avatar")
    public Map<String, Object> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 解析用户ID
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    response.put("success", false);
                    response.put("message", "无效的用户ID");
                    return response;
                }
            } else {
                response.put("success", false);
                response.put("message", "请先登录");
                return response;
            }

            // 验证文件
            if (file == null || file.isEmpty()) {
                response.put("success", false);
                response.put("message", "请选择文件");
                return response;
            }

            // 验证文件类型（只允许图片）
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                response.put("success", false);
                response.put("message", "只支持图片格式（jpg, png, gif等）");
                return response;
            }

            // 验证文件大小（限制2MB）
            long maxSize = 2 * 1024 * 1024; // 2MB
            if (file.getSize() > maxSize) {
                response.put("success", false);
                response.put("message", "图片大小不能超过2MB");
                return response;
            }

            // 生成文件名：avatar_{userId}_{timestamp}.{ext}
            // 直接上传到COS根目录，不放在avatars文件夹
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = "avatar_" + userId + "_" + System.currentTimeMillis() + extension;

            // 上传文件到云存储或本地
            String fileUrl;
            if (cloudStorageService != null && cloudStorageService.isCloudStorageEnabled()) {
                // 使用云存储
                try (InputStream inputStream = file.getInputStream()) {
                    fileUrl = cloudStorageService.uploadFile(fileName, inputStream);
                    if (fileUrl == null) {
                        throw new RuntimeException("云存储上传失败");
                    }
                }
            } else {
                // 使用本地存储
                Path storageDir = Paths.get(fileUploadConfig.getStorageDir(), "avatars");
                Files.createDirectories(storageDir);
                String localFileName = "avatar_" + userId + "_" + System.currentTimeMillis() + extension;
                Path filePath = storageDir.resolve(localFileName);
                try (InputStream inputStream = file.getInputStream();
                        OutputStream outputStream = Files.newOutputStream(filePath)) {
                    IOUtils.copy(inputStream, outputStream);
                }
                fileUrl = "/api/files/avatars/" + filePath.getFileName().toString();
            }

            // 更新用户头像
            User userDetails = new User();
            userDetails.setAvatar(fileUrl);
            User updatedUser = userService.updateUser(userId, userDetails);

            if (updatedUser != null) {
                Map<String, String> dataMap = new HashMap<>();
                dataMap.put("avatar", fileUrl);
                response.put("success", true);
                response.put("message", "头像上传成功");
                response.put("data", dataMap);
            } else {
                response.put("success", false);
                response.put("message", "更新头像失败");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "上传头像失败: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }

    /**
     * 修改密码（个人中心）
     */
    @PostMapping("/profile/password")
    public Map<String, Object> changePassword(
            @RequestBody Map<String, String> passwordData,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 解析用户ID
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    response.put("success", false);
                    response.put("message", "无效的用户ID");
                    return response;
                }
            } else {
                response.put("success", false);
                response.put("message", "请先登录");
                return response;
            }

            // 获取密码数据
            String oldPassword = passwordData.get("oldPassword");
            String newPassword = passwordData.get("newPassword");
            String confirmPassword = passwordData.get("confirmPassword");

            // 参数验证
            if (oldPassword == null || oldPassword.isEmpty()) {
                response.put("success", false);
                response.put("message", "请输入旧密码");
                return response;
            }

            if (newPassword == null || newPassword.isEmpty()) {
                response.put("success", false);
                response.put("message", "请输入新密码");
                return response;
            }

            if (confirmPassword == null || confirmPassword.isEmpty()) {
                response.put("success", false);
                response.put("message", "请确认新密码");
                return response;
            }

            // 输入长度验证（防止缓冲区溢出）
            try {
                XssSanitizer.validateLength(oldPassword, XssSanitizer.MAX_PASSWORD_LENGTH, "旧密码");
                XssSanitizer.validateLength(newPassword, XssSanitizer.MAX_PASSWORD_LENGTH, "新密码");
                XssSanitizer.validateLength(confirmPassword, XssSanitizer.MAX_PASSWORD_LENGTH, "确认密码");
            } catch (InputLengthExceededException e) {
                response.put("success", false);
                response.put("message", e.getMessage());
                return response;
            }

            // 验证新密码和确认密码是否一致
            if (!newPassword.equals(confirmPassword)) {
                response.put("success", false);
                response.put("message", "新密码和确认密码不一致");
                return response;
            }

            // 验证密码强度
            // 密码长度验证（最小长度）
            if (newPassword == null || newPassword.length() < XssSanitizer.MIN_PASSWORD_LENGTH) {
                response.put("success", false);
                response.put("message", String.format("密码长度不足，至少需要%d个字符", XssSanitizer.MIN_PASSWORD_LENGTH));
                return response;
            }

            // 密码长度验证（最大长度）
            if (newPassword.length() > XssSanitizer.MAX_PASSWORD_LENGTH) {
                response.put("success", false);
                response.put("message", String.format("密码长度过长，最多允许%d个字符", XssSanitizer.MAX_PASSWORD_LENGTH));
                return response;
            }

            // 密码格式验证：应包含字母和数字，长度6-20位
            String passwordRegex = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,20}$";
            if (!newPassword.matches(passwordRegex)) {
                response.put("success", false);
                response.put("message", "密码应包含字母和数字，长度6-20位");
                return response;
            }

            // 验证新密码不能与旧密码相同
            if (oldPassword.equals(newPassword)) {
                response.put("success", false);
                response.put("message", "新密码不能与旧密码相同");
                return response;
            }

            // 调用服务层修改密码
            boolean result = userService.changePassword(userId, oldPassword, newPassword);
            if (result) {
                response.put("success", true);
                response.put("message", "密码修改成功");
            } else {
                response.put("success", false);
                response.put("message", "旧密码错误或用户不存在");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "修改密码失败: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }

    /**
     * 调试接口：检查用户头像URL和COS文件对应关系
     */
    @GetMapping("/profile/debug-avatar")
    public Map<String, Object> debugAvatar(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long userId = null;
            if (userIdStr != null && !userIdStr.isEmpty()) {
                userId = Long.parseLong(userIdStr);
            } else {
                response.put("success", false);
                response.put("message", "请先登录");
                return response;
            }

            java.util.Optional<User> userOptional = userService.findById(userId);
            if (!userOptional.isPresent()) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return response;
            }

            User user = userOptional.get();
            String avatarUrl = user.getAvatar();

            Map<String, Object> debugInfo = new HashMap<>();
            debugInfo.put("userId", userId);
            debugInfo.put("databaseAvatarUrl", avatarUrl);

            // 如果使用云存储，检查文件是否存在
            if (cloudStorageService != null && cloudStorageService.isCloudStorageEnabled() && avatarUrl != null) {
                // 从URL中提取文件名
                String filename = avatarUrl;
                if (filename.startsWith("/api/files/")) {
                    filename = filename.substring("/api/files/".length());
                }

                debugInfo.put("extractedFilename", filename);
                debugInfo.put("fileExistsInCOS", cloudStorageService.fileExists(filename));

                // 尝试生成临时URL
                try {
                    String tempUrl = cloudStorageService.getFileUrl(filename, 3600000);
                    debugInfo.put("canGenerateTempUrl", tempUrl != null);
                    if (tempUrl != null) {
                        debugInfo.put("tempUrlPreview",
                                tempUrl.length() > 100 ? tempUrl.substring(0, 100) + "..." : tempUrl);
                    }
                } catch (Exception e) {
                    debugInfo.put("generateUrlError", e.getMessage());
                }
            }

            response.put("success", true);
            response.put("data", debugInfo);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "调试失败: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }
}
