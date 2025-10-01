package com.example.computerscience.encrypt;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * 加密服务抽象基类
 * 实现通用的加密功能，供具体加密算法实现类继承
 */
public abstract class AbstractEncryptionService implements EncryptionService {
    protected SecretKey secretKey;
    protected final String algorithmName;
    protected final int keySize;

    /**
     * 构造方法
     * @param algorithmName 算法名称
     * @param keySize 密钥大小（位）
     */
    protected AbstractEncryptionService(String algorithmName, int keySize) {
        this.algorithmName = algorithmName;
        this.keySize = keySize;
        // 初始化时生成默认密钥
        generateKey();
    }

    @Override
    public String getAlgorithmName() {
        return algorithmName;
    }

    @Override
    public synchronized void generateKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance(algorithmName);
            keyGen.init(keySize);
            this.secretKey = keyGen.generateKey();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("生成密钥失败: " + e.getMessage(), e);
        }
    }

    @Override
    public synchronized String getKeyBase64() {
        if (secretKey == null) {
            generateKey();
        }
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }

    @Override
    public abstract String encrypt(String plainText);

    @Override
    public abstract String decrypt(String cipherText);
}