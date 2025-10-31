package com.example.computerscience.encrypt;

/**
 * AES加密服务使用示例
 * 演示如何在实际应用中使用AES加密服务
 */
public class AESUsageExample {

    public static void main(String[] args) {
        System.out.println("=== AES加密服务使用示例 ===\n");

        // 方式1：使用工具类（推荐）
        System.out.println("方式1：使用EncryptUtils工具类");
        String plaintext1 = "用户密码123";
        String encrypted1 = EncryptUtils.aesEncrypt(plaintext1);
        String decrypted1 = EncryptUtils.aesDecrypt(encrypted1);
        
        System.out.println("原始文本: " + plaintext1);
        System.out.println("加密后: " + encrypted1);
        System.out.println("解密后: " + decrypted1);
        System.out.println("是否一致: " + plaintext1.equals(decrypted1));
        System.out.println();

        // 方式2：直接创建服务实例
        System.out.println("方式2：直接创建AESEncryptionService实例");
        AESEncryptionService aesService = new AESEncryptionService();
        
        // 设置自定义密钥 - 使用32字节（256位）密钥
        byte[] keyBytes = new byte[32];
        for (int i = 0; i < 32; i++) {
            keyBytes[i] = (byte) ((i % 10) + 48); // 使用数字0-9
        }
        String base64Key = java.util.Base64.getEncoder().encodeToString(keyBytes);
        aesService.setKey(base64Key);
        
        String plaintext2 = "敏感数据：用户身份证号";
        String encrypted2 = aesService.encrypt(plaintext2);
        String decrypted2 = aesService.decrypt(encrypted2);
        
        System.out.println("原始文本: " + plaintext2);
        System.out.println("加密后: " + encrypted2);
        System.out.println("解密后: " + decrypted2);
        System.out.println("是否一致: " + plaintext2.equals(decrypted2));
        System.out.println();

        // 实际应用场景示例
        System.out.println("=== 实际应用场景示例 ===");
        
        // 场景1：加密用户邮箱
        String userEmail = "user@example.com";
        String encryptedEmail = EncryptUtils.aesEncrypt(userEmail);
        System.out.println("用户邮箱加密: " + userEmail + " -> " + encryptedEmail);
        
        // 场景2：加密手机号
        String phoneNumber = "13800138000";
        String encryptedPhone = EncryptUtils.aesEncrypt(phoneNumber);
        System.out.println("手机号加密: " + phoneNumber + " -> " + encryptedPhone);
        
        // 场景3：数据脱敏（部分加密）
        String idCard = "110101199001011234";
        String maskedIdCard = EncryptUtils.maskSensitiveData(idCard, EncryptUtils.DataSensitivityType.ID_CARD);
        System.out.println("身份证号脱敏: " + idCard + " -> " + maskedIdCard);
        
        // 场景4：生成安全令牌
        String token = EncryptUtils.generateSecureToken();
        System.out.println("生成安全令牌: " + token);
        
        // 场景5：哈希计算
        String password = "userPassword123";
        String md5Hash = EncryptUtils.md5(password);
        String sha256Hash = EncryptUtils.sha256(password);
        System.out.println("MD5哈希: " + password + " -> " + md5Hash);
        System.out.println("SHA256哈希: " + password + " -> " + sha256Hash);
    }

    /**
     * 调试技巧：
     * 1. 加密结果每次不同是正常的（因为IV随机）
     * 2. 密钥必须是32字节（256位）
     * 3. 加密失败通常是因为密钥格式错误
     * 4. 解密失败通常是因为密文被篡改或密钥不匹配
     */
}