package com.example.computerscience.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FileUploadConfig {

    @Value("${upload.file.chunk-size}")
    private long chunkSize;

    @Value("${upload.file.temp-dir}")
    private String tempDir;

    @Value("${upload.file.storage-dir}")
    private String storageDir;

    @Value("${upload.file.expire-time}")
    private long expireTime;

    public long getChunkSize() {
        return chunkSize;
    }

    public String getTempDir() {
        return tempDir;
    }

    public String getStorageDir() {
        return storageDir;
    }

    public long getExpireTime() {
        return expireTime;
    }
}