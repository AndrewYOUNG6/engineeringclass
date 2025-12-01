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

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private FileUploadConfig fileUploadConfig;

    private static final String UPLOAD_PREFIX = "upload:";
    private static final String CHUNK_PREFIX = "chunk:";

    public void saveUploadProgress(String fileIdentifier, int totalChunks) {
        if (redisTemplate == null) {
            return; // Redis 不可用，静默忽略
        }
        try {
            String key = UPLOAD_PREFIX + fileIdentifier;
            redisTemplate.opsForHash().put(key, "totalChunks", totalChunks);
            redisTemplate.expire(key, fileUploadConfig.getExpireTime(), java.util.concurrent.TimeUnit.SECONDS);
        } catch (Exception e) {
            // Redis 操作失败，静默忽略
        }
    }

    public void markChunkUploaded(String fileIdentifier, int chunkNumber) {
        if (redisTemplate == null) {
            return; // Redis 不可用，静默忽略
        }
        try {
            String key = UPLOAD_PREFIX + fileIdentifier;
            redisTemplate.opsForSet().add(key + ":chunks", chunkNumber);
            redisTemplate.expire(key, fileUploadConfig.getExpireTime(), java.util.concurrent.TimeUnit.SECONDS);
        } catch (Exception e) {
            // Redis 操作失败，静默忽略
        }
    }

    public List<Integer> getUploadedChunks(String fileIdentifier) {
        if (redisTemplate == null) {
            return new java.util.ArrayList<>();
        }
        try {
            String key = UPLOAD_PREFIX + fileIdentifier;
            Set<Object> chunks = redisTemplate.opsForSet().members(key + ":chunks");
            if (chunks == null) {
                return new java.util.ArrayList<>();
            }
            return chunks.stream()
                    .map(chunk -> (Integer) chunk)
                    .sorted()
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return new java.util.ArrayList<>();
        }
    }

    public int getTotalChunks(String fileIdentifier) {
        if (redisTemplate == null) {
            return 0;
        }
        try {
            String key = UPLOAD_PREFIX + fileIdentifier;
            Object total = redisTemplate.opsForHash().get(key, "totalChunks");
            return total != null ? (Integer) total : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    public double getUploadPercentage(String fileIdentifier) {
        if (redisTemplate == null) {
            return 0;
        }
        try {
            int totalChunks = getTotalChunks(fileIdentifier);
            if (totalChunks == 0) {
                return 0;
            }
            long uploadedChunksCount = redisTemplate.opsForSet().size(UPLOAD_PREFIX + fileIdentifier + ":chunks");
            return (double) uploadedChunksCount / totalChunks * 100;
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isChunkUploaded(String fileIdentifier, int chunkNumber) {
        if (redisTemplate == null) {
            return false;
        }
        try {
            String key = UPLOAD_PREFIX + fileIdentifier + ":chunks";
            return redisTemplate.opsForSet().isMember(key, chunkNumber);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isUploadComplete(String fileIdentifier) {
        if (redisTemplate == null) {
            return false;
        }
        try {
            int totalChunks = getTotalChunks(fileIdentifier);
            if (totalChunks == 0) {
                return false;
            }
            long uploadedChunksCount = redisTemplate.opsForSet().size(UPLOAD_PREFIX + fileIdentifier + ":chunks");
            return uploadedChunksCount == totalChunks;
        } catch (Exception e) {
            return false;
        }
    }

    public void clearProgress(String fileIdentifier) {
        if (redisTemplate == null) {
            return; // Redis 不可用，静默忽略
        }
        try {
            String key = UPLOAD_PREFIX + fileIdentifier;
            redisTemplate.delete(key);
            redisTemplate.delete(key + ":chunks");
        } catch (Exception e) {
            // Redis 操作失败，静默忽略
        }
    }
}