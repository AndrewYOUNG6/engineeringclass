package com.example.computerscience.encrypt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * AES加密服务测试类
 * 演示如何使用和调试AES加密服务
 */
public class AESEncryptionServiceTest {

    private AESEncryptionService encryptionService;
    private static final String TEST_KEY = "your-secret-key-here-32-bytes-long!"; // 32字节密钥
    private static final String TEST_PLAINTEXT = "Hello, World! 这是一个测试消息。";

    @BeforeEach
    void setUp() {
        encryptionService = new AESEncryptionService();
    }

    @Test
    @DisplayName("测试基本加密解密功能")
    void testBasicEncryptionDecryption() {
        System.out.println("=== 测试基本加密解密功能 ===");
        
        // 1. 生成密钥
        String key = encryptionService.getKeyBase64();
        System.out.println("生成的密钥 (Base64): " + key);
        System.out.println("密钥长度: " + key.length() + " 字符");
        
        // 2. 加密数据
        String encrypted = encryptionService.encrypt(TEST_PLAINTEXT);
        System.out.println("原始文本: " + TEST_PLAINTEXT);
        System.out.println("加密后 (Base64): " + encrypted);
        System.out.println("加密后长度: " + encrypted.length() + " 字符");
        
        // 3. 解密数据
        String decrypted = encryptionService.decrypt(encrypted);
        System.out.println("解密后: " + decrypted);
        
        // 4. 验证解密结果
        assertEquals(TEST_PLAINTEXT, decrypted);
        System.out.println("✅ 加密解密测试通过！");
    }

    @Test
    @DisplayName("测试自定义密钥加密解密")
    void testCustomKeyEncryption() {
        System.out.println("\n=== 测试自定义密钥加密解密 ===");
        
        // 设置自定义密钥 - 使用32字节（256位）密钥
        byte[] keyBytes = new byte[32];
        for (int i = 0; i < 32; i++) {
            keyBytes[i] = (byte) (i + 1); // 简单的测试密钥
        }
        String base64Key = java.util.Base64.getEncoder().encodeToString(keyBytes);
        encryptionService.setKey(base64Key);
        
        System.out.println("Base64编码密钥: " + base64Key);
        System.out.println("密钥字节长度: " + keyBytes.length + " 字节");
        
        // 加密
        String encrypted = encryptionService.encrypt("敏感数据测试");
        System.out.println("加密结果: " + encrypted);
        
        // 解密验证
        String decrypted = encryptionService.decrypt(encrypted);
        assertEquals("敏感数据测试", decrypted);
        System.out.println("✅ 自定义密钥测试通过！");
    }

    @Test
    @DisplayName("测试空值和边界情况")
    void testEdgeCases() {
        System.out.println("\n=== 测试边界情况 ===");
        
        // 测试空字符串
        String emptyResult = encryptionService.encrypt("");
        assertEquals("", emptyResult);
        System.out.println("✅ 空字符串测试通过");
        
        // 测试null值
        String nullResult = encryptionService.encrypt(null);
        assertNull(nullResult);
        System.out.println("✅ null值测试通过");
        
        // 测试特殊字符
        String specialChars = "!@#$%^&*()_+-=[]{}|;':\",./<>?";
        String encrypted = encryptionService.encrypt(specialChars);
        String decrypted = encryptionService.decrypt(encrypted);
        assertEquals(specialChars, decrypted);
        System.out.println("✅ 特殊字符测试通过");
        
        // 测试中文
        String chinese = "你好，世界！这是一个中文测试。";
        encrypted = encryptionService.encrypt(chinese);
        decrypted = encryptionService.decrypt(encrypted);
        assertEquals(chinese, decrypted);
        System.out.println("✅ 中文测试通过");
    }

    @Test
    @DisplayName("测试加密结果唯一性（IV随机性）")
    void testEncryptionUniqueness() {
        System.out.println("\n=== 测试加密结果唯一性 ===");
        
        String text = "测试唯一性";
        
        // 多次加密相同文本，结果应该不同（因为IV是随机的）
        String encrypted1 = encryptionService.encrypt(text);
        String encrypted2 = encryptionService.encrypt(text);
        String encrypted3 = encryptionService.encrypt(text);
        
        System.out.println("第一次加密: " + encrypted1);
        System.out.println("第二次加密: " + encrypted2);
        System.out.println("第三次加密: " + encrypted3);
        
        // 验证三次加密结果都不同
        assertNotEquals(encrypted1, encrypted2);
        assertNotEquals(encrypted2, encrypted3);
        assertNotEquals(encrypted1, encrypted3);
        
        // 但解密结果应该相同
        assertEquals(text, encryptionService.decrypt(encrypted1));
        assertEquals(text, encryptionService.decrypt(encrypted2));
        assertEquals(text, encryptionService.decrypt(encrypted3));
        
        System.out.println("✅ 加密唯一性测试通过！");
    }

    @Test
    @DisplayName("测试错误处理")
    void testErrorHandling() {
        System.out.println("\n=== 测试错误处理 ===");
        
        // 测试无效密钥
        assertThrows(RuntimeException.class, () -> {
            encryptionService.setKey("invalid-key");
        });
        System.out.println("✅ 无效密钥错误处理测试通过");
        
        // 测试无效密文
        assertThrows(RuntimeException.class, () -> {
            encryptionService.decrypt("invalid-ciphertext");
        });
        System.out.println("✅ 无效密文错误处理测试通过");
    }

    @Test
    @DisplayName("性能测试")
    void testPerformance() {
        System.out.println("\n=== 性能测试 ===");
        
        String testData = "性能测试数据";
        int iterations = 1000;
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < iterations; i++) {
            String encrypted = encryptionService.encrypt(testData);
            String decrypted = encryptionService.decrypt(encrypted);
            assertEquals(testData, decrypted);
        }
        
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        
        System.out.println("加密解密 " + iterations + " 次，耗时: " + totalTime + "ms");
        System.out.println("平均每次: " + (totalTime / iterations) + "ms");
        System.out.println("✅ 性能测试通过！");
    }

    /**
     * 调试助手：打印加密过程详细信息
     */
    @Test
    @DisplayName("调试助手：详细加密过程")
    void debugEncryptionProcess() {
        System.out.println("\n=== 调试助手：详细加密过程 ===");
        
        String plaintext = "调试测试";
        System.out.println("原始文本: " + plaintext);
        System.out.println("原始文本字节数: " + plaintext.getBytes().length);
        
        // 获取当前密钥
        String key = encryptionService.getKeyBase64();
        System.out.println("当前密钥 (Base64): " + key);
        
        // 加密
        String encrypted = encryptionService.encrypt(plaintext);
        System.out.println("加密结果 (Base64): " + encrypted);
        
        // 解码查看内部结构
        byte[] encryptedBytes = java.util.Base64.getDecoder().decode(encrypted);
        System.out.println("加密数据总字节数: " + encryptedBytes.length);
        
        // AES-GCM格式：IV (12字节) + 密文 + 认证标签 (16字节)
        System.out.println("IV长度: 12 字节");
        System.out.println("认证标签长度: 16 字节");
        System.out.println("密文长度: " + (encryptedBytes.length - 12 - 16) + " 字节");
        
        // 解密验证
        String decrypted = encryptionService.decrypt(encrypted);
        System.out.println("解密结果: " + decrypted);
        assertEquals(plaintext, decrypted);
        
        System.out.println("✅ 调试完成！");
    }
}