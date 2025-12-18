package com.example.computerscience.service;

import com.example.computerscience.config.FileUploadConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    private static final String MULTIPART_PREFIX = "multipart:";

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
    
    // ========== COS Multipart Upload 相关方法 ==========
    
    /**
     * 保存 multipart upload 的 uploadId
     */
    public void saveMultipartUploadId(String cosKey, String uploadId) {
        if (redisTemplate == null) {
            return;
        }
        try {
            String key = MULTIPART_PREFIX + cosKey;
            redisTemplate.opsForHash().put(key, "uploadId", uploadId);
            redisTemplate.expire(key, fileUploadConfig.getExpireTime(), java.util.concurrent.TimeUnit.SECONDS);
        } catch (Exception e) {
            // Redis 操作失败，静默忽略
        }
    }
    
    /**
     * 获取 multipart upload 的 uploadId
     */
    public String getMultipartUploadId(String cosKey) {
        if (redisTemplate == null) {
            return null;
        }
        try {
            String key = MULTIPART_PREFIX + cosKey;
            Object uploadId = redisTemplate.opsForHash().get(key, "uploadId");
            return uploadId != null ? uploadId.toString() : null;
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 保存分片的 ETag
     */
    public void savePartEtag(String cosKey, String uploadId, int partNumber, String etag) {
        if (redisTemplate == null) {
            return;
        }
        try {
            String key = MULTIPART_PREFIX + cosKey + ":" + uploadId;
            redisTemplate.opsForHash().put(key, "part:" + partNumber, etag);
            redisTemplate.expire(key, fileUploadConfig.getExpireTime(), java.util.concurrent.TimeUnit.SECONDS);
        } catch (Exception e) {
            // Redis 操作失败，静默忽略
        }
    }
    
    /**
     * 获取所有已上传分片的 ETag 映射
     */
    public Map<Integer, String> getPartETags(String cosKey, String uploadId) {
        Map<Integer, String> result = new HashMap<>();
        if (redisTemplate == null) {
            return result;
        }
        try {
            String key = MULTIPART_PREFIX + cosKey + ":" + uploadId;
            Map<Object, Object> hash = redisTemplate.opsForHash().entries(key);
            if (hash != null) {
                for (Map.Entry<Object, Object> entry : hash.entrySet()) {
                    String hashKey = entry.getKey().toString();
                    if (hashKey.startsWith("part:")) {
                        int partNumber = Integer.parseInt(hashKey.substring(5));
                        result.put(partNumber, entry.getValue().toString());
                    }
                }
            }
        } catch (Exception e) {
            // Redis 操作失败，返回空映射
        }
        return result;
    }
    
    /**
     * 清理 multipart upload 记录
     */
    public void clearMultipartUpload(String cosKey, String uploadId) {
        if (redisTemplate == null) {
            return;
        }
        try {
            String key = MULTIPART_PREFIX + cosKey;
            String partKey = MULTIPART_PREFIX + cosKey + ":" + uploadId;
            redisTemplate.delete(key);
            redisTemplate.delete(partKey);
        } catch (Exception e) {
            // Redis 操作失败，静默忽略
        }
    }
}