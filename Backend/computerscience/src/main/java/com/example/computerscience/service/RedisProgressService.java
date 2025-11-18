package com.example.computerscience.service;

import com.example.computerscience.config.FileUploadConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class RedisProgressService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private FileUploadConfig fileUploadConfig;

    private static final String UPLOAD_PREFIX = "upload:";
    private static final String CHUNK_PREFIX = "chunk:";

    public void saveUploadProgress(String fileIdentifier, int totalChunks) {
        String key = UPLOAD_PREFIX + fileIdentifier;
        redisTemplate.opsForHash().put(key, "totalChunks", totalChunks);
        redisTemplate.expire(key, fileUploadConfig.getExpireTime(), java.util.concurrent.TimeUnit.SECONDS);
    }

    public void markChunkUploaded(String fileIdentifier, int chunkNumber) {
        String key = UPLOAD_PREFIX + fileIdentifier;
        redisTemplate.opsForSet().add(key + ":chunks", chunkNumber);
        redisTemplate.expire(key, fileUploadConfig.getExpireTime(), java.util.concurrent.TimeUnit.SECONDS);
    }

    public List<Integer> getUploadedChunks(String fileIdentifier) {
        String key = UPLOAD_PREFIX + fileIdentifier;
        Set<Object> chunks = redisTemplate.opsForSet().members(key + ":chunks");
        if (chunks == null) {
            return new java.util.ArrayList<>();
        }
        return chunks.stream()
                .map(chunk -> (Integer) chunk)
                .sorted()
                .collect(Collectors.toList());
    }

    public int getTotalChunks(String fileIdentifier) {
        String key = UPLOAD_PREFIX + fileIdentifier;
        Object total = redisTemplate.opsForHash().get(key, "totalChunks");
        return total != null ? (Integer) total : 0;
    }

    public double getUploadPercentage(String fileIdentifier) {
        int totalChunks = getTotalChunks(fileIdentifier);
        if (totalChunks == 0) {
            return 0;
        }
        long uploadedChunksCount = redisTemplate.opsForSet().size(UPLOAD_PREFIX + fileIdentifier + ":chunks");
        return (double) uploadedChunksCount / totalChunks * 100;
    }

    public boolean isChunkUploaded(String fileIdentifier, int chunkNumber) {
        String key = UPLOAD_PREFIX + fileIdentifier + ":chunks";
        return redisTemplate.opsForSet().isMember(key, chunkNumber);
    }

    public boolean isUploadComplete(String fileIdentifier) {
        int totalChunks = getTotalChunks(fileIdentifier);
        if (totalChunks == 0) {
            return false;
        }
        long uploadedChunksCount = redisTemplate.opsForSet().size(UPLOAD_PREFIX + fileIdentifier + ":chunks");
        return uploadedChunksCount == totalChunks;
    }

    public void clearProgress(String fileIdentifier) {
        String key = UPLOAD_PREFIX + fileIdentifier;
        redisTemplate.delete(key);
        redisTemplate.delete(key + ":chunks");
    }
}