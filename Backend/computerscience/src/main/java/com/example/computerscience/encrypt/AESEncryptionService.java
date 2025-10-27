package com.example.computerscience.encrypt;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AES加密服务实现类
 * 使用AES-GCM模式进行加密，提供较高的安全性
 * AbstractEncryptionService 的具体实现
 */
public class AESEncryptionService extends AbstractEncryptionService {
    private static final String AES_ALGORITHM = "AES";
    private static final String AES_GCM_ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128; // 128位认证标签
    private static final int IV_LENGTH = 12;       // 12字节初始化向量
    private static final int DEFAULT_KEY_SIZE = 256; // 默认密钥大小

    private final SecureRandom secureRandom;

    /**
     * 构造方法
     */
    public AESEncryptionService() {
        super(AES_ALGORITHM, DEFAULT_KEY_SIZE);
        this.secureRandom = new SecureRandom();
    }
//将Base64编码的密钥字符串转换为实际的SecretKey对象
    @Override
    public synchronized void setKey(String keyBase64) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(keyBase64);
            // 使用AES密钥规范创建密钥
            javax.crypto.spec.SecretKeySpec keySpec = new javax.crypto.spec.SecretKeySpec(
                    keyBytes, AES_ALGORITHM
            );
            this.secretKey = keySpec;
        } catch (Exception e) {
            throw new RuntimeException("设置密钥失败: " + e.getMessage(), e);
        }
    }
//加密过程
    @Override
    public synchronized String encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty()) {
            return plainText;
        }

        try {
            // 生成随机IV
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);

            // 创建GCM参数规范
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);

            // 初始化加密器
            Cipher cipher = Cipher.getInstance(AES_GCM_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);

            // 加密数据
            byte[] encryptedData = cipher.doFinal(plainText.getBytes());

            // 组合IV和加密数据
            byte[] result = new byte[iv.length + encryptedData.length];
            System.arraycopy(iv, 0, result, 0, iv.length);
            System.arraycopy(encryptedData, 0, result, iv.length, encryptedData.length);

            // 返回Base64编码的密文
            return Base64.getEncoder().encodeToString(result);
        } catch (Exception e) {
            throw new RuntimeException("加密失败: " + e.getMessage(), e);
        }
    }
//解密过程
    @Override
    public synchronized String decrypt(String cipherText) {
        if (cipherText == null || cipherText.isEmpty()) {
            return cipherText;
        }

        try {
            // 解码Base64密文
            byte[] encryptedDataWithIv = Base64.getDecoder().decode(cipherText);

            // 提取IV
            byte[] iv = new byte[IV_LENGTH];
            System.arraycopy(encryptedDataWithIv, 0, iv, 0, iv.length);

            // 提取实际加密数据
            byte[] encryptedData = new byte[encryptedDataWithIv.length - iv.length];
            System.arraycopy(encryptedDataWithIv, iv.length, encryptedData, 0, encryptedData.length);

            // 创建GCM参数规范
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);

            // 初始化解密器
            Cipher cipher = Cipher.getInstance(AES_GCM_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);

            // 解密数据
            byte[] decryptedData = cipher.doFinal(encryptedData);

            // 返回解密后的明文
            return new String(decryptedData);
        } catch (Exception e) {
            throw new RuntimeException("解密失败: " + e.getMessage(), e);
        }
    }
}