package com.example.computerscience.encrypt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.UUID;

/**
 * 加密工具类
 * 提供哈希加密、MD5、SHA等常用加密功能
 */
public class EncryptUtils {
    // 单例模式的AES加密服务
    private static final AESEncryptionService AES_SERVICE = new AESEncryptionService();

    /**
     * 获取AES加密服务实例
     */
    public static EncryptionService getAesService() {
        return AES_SERVICE;
    }

    /**
     * AES加密（使用默认服务）
     */
    public static String aesEncrypt(String plainText) {
        return AES_SERVICE.encrypt(plainText);
    }

    /**
     * AES解密（使用默认服务）
     */
    public static String aesDecrypt(String cipherText) {
        return AES_SERVICE.decrypt(cipherText);
    }

    /**
     * 计算MD5哈希值
     */
    public static String md5(String input) {
        return hash(input, "MD5");
    }

    /**
     * 计算SHA-1哈希值
     */
    public static String sha1(String input) {
        return hash(input, "SHA-1");
    }

    /**
     * 计算SHA-256哈希值
     */
    public static String sha256(String input) {
        return hash(input, "SHA-256");
    }

    /**
     * 计算SHA-512哈希值
     */
    public static String sha512(String input) {
        return hash(input, "SHA-512");
    }

    /**
     * 通用哈希计算方法
     */
    private static String hash(String input, String algorithm) {
        if (input == null) {
            return null;
        }

        try {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("哈希计算失败: " + algorithm, e);
        }
    }

    /**
     * 将字节数组转换为十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * Base64编码
     */
    public static String base64Encode(String input) {
        if (input == null) {
            return null;
        }
        return Base64.getEncoder().encodeToString(input.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Base64解码
     */
    public static String base64Decode(String input) {
        if (input == null) {
            return null;
        }
        byte[] decodedBytes = Base64.getDecoder().decode(input);
        return new String(decodedBytes, StandardCharsets.UTF_8);
    }

    /**
     * 生成安全的随机字符串（用于密码重置、邮箱验证等）
     */
    public static String generateSecureToken() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

    /**
     * 加密敏感数据（如手机号、身份证号等），保留部分可见字符
     */
    public static String maskSensitiveData(String data, DataSensitivityType type) {
        if (data == null || data.isEmpty()) {
            return data;
        }

        switch (type) {
            case PHONE:
                // 手机号：保留前3后4
                if (data.length() >= 7) {
                    return data.substring(0, 3) + "****" + data.substring(data.length() - 4);
                }
                break;
            case ID_CARD:
                // 身份证号：保留前6后4
                if (data.length() >= 10) {
                    return data.substring(0, 6) + "********" + data.substring(data.length() - 4);
                }
                break;
            case EMAIL:
                // 邮箱：保留前2位和域名
                int atIndex = data.indexOf('@');
                if (atIndex > 2) {
                    return data.substring(0, 2) + "****" + data.substring(atIndex);
                }
                break;
            case NAME:
                // 姓名：保留姓氏，其他用*代替
                if (data.length() > 1) {
                    StringBuilder masked = new StringBuilder();
                    masked.append(data.charAt(0));
                    for (int i = 1; i < data.length(); i++) {
                        masked.append('*');
                    }
                    return masked.toString();
                }
                break;
        }

        return data;
    }

    /**
     * 敏感数据类型枚举
     */
    public enum DataSensitivityType {
        PHONE,     // 手机号
        ID_CARD,   // 身份证号
        EMAIL,     // 邮箱
        NAME       // 姓名
    }
}