package com.example.computerscience.util;

import com.example.computerscience.exception.InputLengthExceededException;
import java.net.URLDecoder;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

/**
 * XSS防护工具类
 * 用于清理用户输入中的恶意脚本和HTML标签
 */
public class XssSanitizer {
    
    // 默认最大输入长度（5000字符）
    public static final int DEFAULT_MAX_INPUT_LENGTH = 5000;
    
    // 邮箱最大长度（RFC 5321规定）
    public static final int MAX_EMAIL_LENGTH = 320;
    
    // 用户名最大长度
    public static final int MAX_NAME_LENGTH = 50;
    
    // 密码最小长度
    public static final int MIN_PASSWORD_LENGTH = 6;
    
    // 密码最大长度
    public static final int MAX_PASSWORD_LENGTH = 20;
    
    // 匹配常见的XSS攻击模式
    private static final Pattern[] XSS_PATTERNS = {
        // 脚本标签（包括各种变体）
        Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
        Pattern.compile("<script[^>]*>", Pattern.CASE_INSENSITIVE),
        Pattern.compile("</script>", Pattern.CASE_INSENSITIVE),
        // JavaScript事件处理器
        Pattern.compile("on\\w+\\s*=", Pattern.CASE_INSENSITIVE),
        // JavaScript伪协议
        Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
        Pattern.compile("javascript\\s*:", Pattern.CASE_INSENSITIVE),
        // VBScript
        Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
        // 数据URI中的脚本
        Pattern.compile("data:text/html", Pattern.CASE_INSENSITIVE),
        Pattern.compile("data:text/javascript", Pattern.CASE_INSENSITIVE),
        // iframe标签
        Pattern.compile("<iframe[^>]*>.*?</iframe>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
        Pattern.compile("<iframe[^>]*>", Pattern.CASE_INSENSITIVE),
        // object标签
        Pattern.compile("<object[^>]*>.*?</object>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
        Pattern.compile("<object[^>]*>", Pattern.CASE_INSENSITIVE),
        // embed标签
        Pattern.compile("<embed[^>]*>", Pattern.CASE_INSENSITIVE),
        // link标签（可能包含恶意脚本）
        Pattern.compile("<link[^>]*>", Pattern.CASE_INSENSITIVE),
        // style标签
        Pattern.compile("<style[^>]*>.*?</style>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
        Pattern.compile("<style[^>]*>", Pattern.CASE_INSENSITIVE),
        // 表达式（IE特有）
        Pattern.compile("expression\\s*\\(", Pattern.CASE_INSENSITIVE),
        // 编码的脚本标签（HTML实体编码）
        Pattern.compile("&lt;script", Pattern.CASE_INSENSITIVE),
        Pattern.compile("&lt;/script", Pattern.CASE_INSENSITIVE),
        // URL编码
        Pattern.compile("%3Cscript", Pattern.CASE_INSENSITIVE),
        Pattern.compile("%3C/script", Pattern.CASE_INSENSITIVE),
        Pattern.compile("%3cscript", Pattern.CASE_INSENSITIVE),
        // 数字实体编码
        Pattern.compile("&#60;script", Pattern.CASE_INSENSITIVE),
        Pattern.compile("&#x3C;script", Pattern.CASE_INSENSITIVE),
        Pattern.compile("&#x3c;script", Pattern.CASE_INSENSITIVE),
        // 其他危险标签
        Pattern.compile("<img[^>]*onerror", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<svg[^>]*onload", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<body[^>]*onload", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<input[^>]*onfocus", Pattern.CASE_INSENSITIVE),
        // eval函数
        Pattern.compile("eval\\s*\\(", Pattern.CASE_INSENSITIVE),
        // alert函数（常用于XSS测试）
        Pattern.compile("alert\\s*\\(", Pattern.CASE_INSENSITIVE),
        // document.cookie
        Pattern.compile("document\\.cookie", Pattern.CASE_INSENSITIVE),
        // document.write
        Pattern.compile("document\\.write", Pattern.CASE_INSENSITIVE),
        // innerHTML
        Pattern.compile("innerHTML", Pattern.CASE_INSENSITIVE),
        // 任何HTML标签（在姓名字段中不应该出现）
        Pattern.compile("<[^>]+>", Pattern.CASE_INSENSITIVE),
    };
    
    /**
     * 验证输入长度
     * 
     * @param input 用户输入
     * @param maxLength 最大允许长度
     * @param fieldName 字段名称（用于错误消息）
     * @throws InputLengthExceededException 如果输入长度超过限制
     */
    public static void validateLength(String input, int maxLength, String fieldName) {
        if (input != null && input.length() > maxLength) {
            throw new InputLengthExceededException(
                String.format("%s长度超过限制，最大允许%d个字符，实际%d个字符", 
                    fieldName, maxLength, input.length()),
                maxLength,
                input.length()
            );
        }
    }
    
    /**
     * 验证输入长度（使用默认最大长度）
     * 
     * @param input 用户输入
     * @param fieldName 字段名称（用于错误消息）
     * @throws InputLengthExceededException 如果输入长度超过限制
     */
    public static void validateLength(String input, String fieldName) {
        validateLength(input, DEFAULT_MAX_INPUT_LENGTH, fieldName);
    }
    
    /**
     * 清理输入字符串，移除XSS攻击代码
     * 
     * @param input 用户输入
     * @return 清理后的安全字符串
     */
    public static String sanitize(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        
        // 验证输入长度
        validateLength(input, "输入");
        
        String sanitized = input;
        
        // 移除所有XSS攻击模式
        for (Pattern pattern : XSS_PATTERNS) {
            sanitized = pattern.matcher(sanitized).replaceAll("");
        }
        
        // 转义HTML特殊字符
        sanitized = escapeHtml(sanitized);
        
        return sanitized.trim();
    }
    
    /**
     * 转义HTML特殊字符
     * 
     * @param input 输入字符串
     * @return 转义后的字符串
     */
    private static String escapeHtml(String input) {
        if (input == null) {
            return null;
        }
        
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
            .replace("/", "&#x2F;");
    }
    
    /**
     * 检查输入是否包含XSS攻击代码
     * 
     * @param input 用户输入
     * @return 如果包含XSS代码返回true，否则返回false
     */
    public static boolean containsXss(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        
        for (Pattern pattern : XSS_PATTERNS) {
            if (pattern.matcher(input).find()) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 检查输入是否包含命令注入相关的危险字符
     * 
     * @param input 用户输入
     * @return 如果包含危险字符返回true，否则返回false
     */
    public static boolean containsCommandInjection(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        
        // 命令注入相关的危险字符模式
        String[] dangerousPatterns = {
            "\\$\\(",           // $(command) - 命令替换
            "`",                // `command` - 反引号命令替换
            ";",                // 命令分隔符
            "\\|",              // 管道符
            "&",                // 后台执行
            "&&",               // 逻辑与
            "\\|\\|",           // 逻辑或
            ">",                // 重定向输出
            "<",                // 重定向输入
            "\n",               // 换行符
            "\r",               // 回车符
            "\\$\\{",           // ${variable} - 变量替换
            "exec\\s*\\(",      // exec()函数
            "system\\s*\\(",    // system()函数
            "Runtime\\.getRuntime", // Java Runtime执行
            "ProcessBuilder",   // ProcessBuilder执行
        };
        
        for (String pattern : dangerousPatterns) {
            if (Pattern.compile(pattern, Pattern.CASE_INSENSITIVE).matcher(input).find()) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 验证搜索关键词是否安全（白名单策略）
     * 只允许：中文、英文、数字、空格、常见标点符号
     * 
     * @param keyword 搜索关键词
     * @return 如果关键词安全返回true，否则返回false
     */
    public static boolean isValidSearchKeyword(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return true; // 空关键词视为安全
        }
        
        // 白名单：允许中文、英文、数字、空格、常见标点
        // 允许的标点：，。、；：？！""''（）【】《》-_
        Pattern safePattern = Pattern.compile("^[\\u4e00-\\u9fa5a-zA-Z0-9\\s，。、；：？！\"\"''（）【】《》\\-_]+$");
        
        if (!safePattern.matcher(keyword).find()) {
            return false;
        }
        
        // 检查是否包含SQL注入相关的关键字（即使字符在白名单中）
        String[] sqlKeywords = {
            "union", "select", "insert", "update", "delete", "drop", 
            "create", "alter", "exec", "execute", "script", "javascript"
        };
        
        String lowerKeyword = keyword.toLowerCase();
        for (String sqlKeyword : sqlKeywords) {
            // 检查是否作为独立单词出现（前后是空格或标点）
            Pattern keywordPattern = Pattern.compile("\\b" + Pattern.quote(sqlKeyword) + "\\b", Pattern.CASE_INSENSITIVE);
            if (keywordPattern.matcher(lowerKeyword).find()) {
                return false;
            }
        }
        
        // 检查是否包含命令注入相关的危险字符
        if (containsCommandInjection(keyword)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * 验证并清理搜索关键词
     * 如果关键词不安全，抛出异常
     * 
     * @param keyword 搜索关键词
     * @throws IllegalArgumentException 如果关键词包含不安全字符
     */
    public static void validateSearchKeyword(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return; // 空关键词视为安全
        }
        
        if (!isValidSearchKeyword(keyword)) {
            throw new IllegalArgumentException("搜索关键词包含不允许的字符，请使用中文、英文、数字进行搜索");
        }
    }
    
    /**
     * 清理搜索关键词，移除命令注入相关的危险字符
     * 
     * @param keyword 搜索关键词
     * @return 清理后的安全关键词
     */
    public static String sanitizeSearchKeyword(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return keyword;
        }
        
        // 移除命令注入相关的危险字符
        String sanitized = keyword
            .replaceAll("\\$\\(", "")      // 移除 $(command)
            .replaceAll("`", "")           // 移除反引号
            .replaceAll(";", "")           // 移除分号
            .replaceAll("\\|", "")         // 移除管道符
            .replaceAll("&", "")           // 移除&
            .replaceAll(">", "")           // 移除>
            .replaceAll("<", "")           // 移除<
            .replaceAll("\n", "")          // 移除换行符
            .replaceAll("\r", "")          // 移除回车符
            .replaceAll("\\$\\{", "")      // 移除 ${variable}
            .trim();
        
        return sanitized;
    }
    
    /**
     * 清理邮箱地址（移除脚本但保留邮箱格式）
     * 
     * @param email 邮箱地址
     * @return 清理后的邮箱地址
     */
    public static String sanitizeEmail(String email) {
        if (email == null || email.isEmpty()) {
            return email;
        }
        
        // 验证邮箱长度
        validateLength(email, MAX_EMAIL_LENGTH, "邮箱地址");
        
        // 移除所有脚本标签和事件处理器
        String sanitized = email;
        for (Pattern pattern : XSS_PATTERNS) {
            sanitized = pattern.matcher(sanitized).replaceAll("");
        }
        
        // 移除HTML标签但保留邮箱格式字符
        sanitized = sanitized.replaceAll("<[^>]+>", "");
        
        return sanitized.trim();
    }
    
    /**
     * 清理用户名（移除脚本和HTML标签）
     * 
     * @param name 用户名
     * @return 清理后的用户名
     */
    public static String sanitizeName(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        
        // 验证用户名长度
        validateLength(name, MAX_NAME_LENGTH, "用户名");
        
        // 移除所有XSS攻击模式
        String sanitized = sanitize(name);
        
        // 移除所有HTML标签
        sanitized = sanitized.replaceAll("<[^>]+>", "");
        
        return sanitized.trim();
    }
    
    /**
     * 检查路径是否包含路径遍历攻击（如 ../ 或 ..\\）
     * 
     * @param path 要检查的路径字符串
     * @return 如果包含路径遍历攻击返回true，否则返回false
     */
    public static boolean containsPathTraversal(String path) {
        if (path == null || path.isEmpty()) {
            return false;
        }
        
        // 检查常见的路径遍历模式
        String normalized = path.replace('\\', '/');
        
        // 检查 ../ 或 ../
        if (normalized.contains("../") || normalized.contains("..\\")) {
            return true;
        }
        
        // 检查 .. 在路径开头或结尾
        if (normalized.startsWith("../") || normalized.endsWith("/..") || 
            normalized.equals("..") || normalized.startsWith("..\\") || 
            normalized.endsWith("\\..")) {
            return true;
        }
        
        // 检查编码的路径遍历
        if (normalized.contains("%2e%2e") || normalized.contains("%2E%2E") ||
            normalized.contains("%2e%2E") || normalized.contains("%2E%2e")) {
            return true;
        }
        
        // 检查绝对路径（Windows和Unix）
        if (normalized.startsWith("/") || 
            (normalized.length() > 1 && normalized.charAt(1) == ':')) {
            // 允许以 / 开头（相对路径），但不允许绝对路径
            // Windows绝对路径如 C:\ 或 C:/
            if (normalized.length() > 2 && normalized.charAt(1) == ':') {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 清理文件名，移除路径遍历攻击并确保文件名安全
     * 
     * @param filename 原始文件名
     * @param baseDir 基础目录路径
     * @return 清理后的安全文件名，如果文件名无效返回null
     */
    public static String sanitizeFilename(String filename, String baseDir) {
        if (filename == null || filename.isEmpty()) {
            return null;
        }
        
        // 检查路径遍历攻击
        if (containsPathTraversal(filename)) {
            return null;
        }
        
        try {
            // 解码URL编码（如果存在）
            String decoded = URLDecoder.decode(filename, "UTF-8");
            
            // 再次检查解码后的路径
            if (containsPathTraversal(decoded)) {
                return null;
            }
            
            // 移除路径分隔符，只保留文件名部分
            String sanitized = decoded.replace('\\', '/');
            int lastSlash = sanitized.lastIndexOf('/');
            if (lastSlash >= 0) {
                sanitized = sanitized.substring(lastSlash + 1);
            }
            
            // 移除危险字符
            sanitized = sanitized.replaceAll("[<>:\"|?*]", "");
            
            // 移除控制字符
            sanitized = sanitized.replaceAll("[\\x00-\\x1F\\x7F]", "");
            
            // 移除前导和尾随空格和点
            sanitized = sanitized.trim();
            while (sanitized.startsWith(".")) {
                sanitized = sanitized.substring(1);
            }
            sanitized = sanitized.trim();
            
            // 检查结果是否为空
            if (sanitized.isEmpty()) {
                return null;
            }
            
            // 验证最终路径是否安全
            if (baseDir != null && !baseDir.isEmpty()) {
                Path basePath = Paths.get(baseDir).toAbsolutePath().normalize();
                Path filePath = basePath.resolve(sanitized).normalize();
                if (!isPathSafe(filePath, basePath)) {
                    return null;
                }
            }
            
            return sanitized;
            
        } catch (Exception e) {
            // URL解码失败或其他错误
            return null;
        }
    }
    
    /**
     * 检查文件路径是否在允许的基础目录内（防止路径遍历攻击）
     * 
     * @param filePath 要检查的文件路径
     * @param basePath 允许的基础目录路径
     * @return 如果路径安全（在基础目录内）返回true，否则返回false
     */
    public static boolean isPathSafe(Path filePath, Path basePath) {
        if (filePath == null || basePath == null) {
            return false;
        }
        
        try {
            // 规范化路径
            Path normalizedFilePath = filePath.toAbsolutePath().normalize();
            Path normalizedBasePath = basePath.toAbsolutePath().normalize();
            
            // 检查文件路径是否以基础路径开头
            return normalizedFilePath.startsWith(normalizedBasePath);
            
        } catch (Exception e) {
            // 路径处理失败，认为不安全
            return false;
        }
    }
}

