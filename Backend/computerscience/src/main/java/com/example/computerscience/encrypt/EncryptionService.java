package com.example.computerscience.encrypt;

/**
 * 加密服务接口
 * 定义加密和解密的通用操作
 */
public interface EncryptionService {
    
    /**
     * 加密数据
     * @param plainText 明文
     * @return 加密后的密文（Base64编码）
     */
    String encrypt(String plainText);
    
    /**
     * 解密数据
     * @param cipherText 密文（Base64编码）
     * @return 解密后的明文
     */
    String decrypt(String cipherText);
    
    /**
     * 获取加密算法名称
     */
    String getAlgorithmName();
    
    /**
     * 生成新的密钥
     */
    void generateKey();
    
    /**
     * 设置密钥（Base64编码）
     */
    void setKey(String keyBase64);
    
    /**
     * 获取密钥（Base64编码）
     */
    String getKeyBase64();
}