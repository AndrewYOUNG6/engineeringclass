package com.example.computerscience.controller;

import com.example.computerscience.service.CloudStorageService;
import com.example.computerscience.service.CosMultipartUploadService;
import com.example.computerscience.service.RedisProgressService;
import com.qcloud.cos.model.PartETag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * COS 上传控制器
 * - 小文件：直传 COS（不分片）
 * - 大文件：COS Multipart Upload（init/part/complete），不落本地
 */
@RestController
@RequestMapping("/api/upload")
public class CosUploadController {

    private static final Logger logger = LoggerFactory.getLogger(CosUploadController.class);

    @Autowired
    private CloudStorageService cloudStorageService;

    @Autowired
    private CosMultipartUploadService cosMultipartUploadService;

    @Autowired(required = false)
    private RedisProgressService redisProgressService;

    /**
     * 小文件直传（不分片）
     * 返回：{ success, url, cosKey, filename, size, contentType }
     */
    @PostMapping("/file")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    public Map<String, Object> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> res = new HashMap<>();

        if (file == null || file.isEmpty()) {
            res.put("success", false);
            res.put("message", "文件为空");
            return res;
        }
        if (!cloudStorageService.isCloudStorageEnabled()) {
            res.put("success", false);
            res.put("message", "COS未启用");
            return res;
        }

        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.lastIndexOf('.') != -1) {
            ext = original.substring(original.lastIndexOf('.'));
        }

        // 按需求：不放任何目录，直接存桶根目录（key 不包含 '/')
        String cosKey = System.currentTimeMillis() + "-" + UUID.randomUUID() + ext;

        try (InputStream in = file.getInputStream()) {
            String url = cloudStorageService.uploadFile(cosKey, in);
            if (url == null) {
                res.put("success", false);
                res.put("message", "上传失败");
                return res;
            }

            res.put("success", true);
            res.put("message", "上传成功");
            res.put("url", url);
            res.put("cosKey", cosKey);
            res.put("filename", original);
            res.put("size", file.getSize());
            res.put("contentType", file.getContentType());
            return res;
        } catch (Exception e) {
            logger.error("小文件上传失败", e);
            res.put("success", false);
            res.put("message", "上传失败: " + e.getMessage());
            return res;
        }
    }

    /**
     * 初始化 Multipart Upload
     * 返回：{ success, uploadId, cosKey, url }
     */
    @PostMapping("/multipart/init")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    public Map<String, Object> initMultipart(
            @RequestParam("fileName") String fileName,
            @RequestParam(value = "contentType", required = false) String contentType) {
        Map<String, Object> res = new HashMap<>();

        if (!cloudStorageService.isCloudStorageEnabled()) {
            res.put("success", false);
            res.put("message", "COS未启用");
            return res;
        }
        String ext = "";
        if (fileName != null && fileName.lastIndexOf('.') != -1) {
            ext = fileName.substring(fileName.lastIndexOf('.'));
        }
        // 按需求：不放任何目录，直接存桶根目录（key 不包含 '/')
        String cosKey = System.currentTimeMillis() + "-" + UUID.randomUUID() + ext;

        try {
            String uploadId = cosMultipartUploadService.initMultipartUpload(cosKey, contentType);
            res.put("success", true);
            res.put("message", "初始化成功");
            res.put("uploadId", uploadId);
            res.put("cosKey", cosKey);
            res.put("url", "/api/files/" + cosKey);
            return res;
        } catch (Exception e) {
            logger.error("初始化multipart失败", e);
            res.put("success", false);
            res.put("message", "初始化失败: " + e.getMessage());
            return res;
        }
    }

    /**
     * 上传一个分片
     * partNumber 从 1 开始
     * 返回：{ success, etag }
     */
    @PostMapping("/multipart/part")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    public Map<String, Object> uploadPart(
            @RequestParam("cosKey") String cosKey,
            @RequestParam("uploadId") String uploadId,
            @RequestParam("partNumber") int partNumber,
            @RequestParam("file") MultipartFile file) {
        Map<String, Object> res = new HashMap<>();

        if (file == null || file.isEmpty()) {
            res.put("success", false);
            res.put("message", "分片文件为空");
            return res;
        }

        try (InputStream in = file.getInputStream()) {
            String etag = cosMultipartUploadService.uploadPart(cosKey, uploadId, partNumber, file.getSize(), in);
            res.put("success", true);
            res.put("message", "分片上传成功");
            res.put("etag", etag);
            return res;
        } catch (Exception e) {
            logger.error("分片上传失败", e);
            res.put("success", false);
            res.put("message", "分片上传失败: " + e.getMessage());
            return res;
        }
    }

    /**
     * 完成 Multipart Upload
     * 如果前端不传 parts，则从 Redis 读取（要求 Redis 可用且服务端已记录）
     * 返回：{ success, url }
     */
    @PostMapping("/multipart/complete")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    public Map<String, Object> completeMultipart(
            @RequestParam("cosKey") String cosKey,
            @RequestParam("uploadId") String uploadId,
            @RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> res = new HashMap<>();

        try {
            List<PartETag> partETags = new ArrayList<>();

            if (body != null && body.get("parts") instanceof List) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> parts = (List<Map<String, Object>>) body.get("parts");
                for (Map<String, Object> p : parts) {
                    Object pn = p.get("partNumber");
                    Object et = p.get("etag");
                    if (pn == null || et == null) continue;
                    int partNumber = pn instanceof Number ? ((Number) pn).intValue() : Integer.parseInt(pn.toString());
                    String etag = et.toString();
                    partETags.add(new PartETag(partNumber, etag));
                }
            } else if (redisProgressService != null) {
                Map<Integer, String> map = redisProgressService.getPartETags(cosKey, uploadId);
                for (Map.Entry<Integer, String> e : map.entrySet()) {
                    partETags.add(new PartETag(e.getKey(), e.getValue()));
                }
            }

            if (partETags.isEmpty()) {
                res.put("success", false);
                res.put("message", "缺少分片ETag信息");
                return res;
            }

            // 必须按 partNumber 排序
            partETags = partETags.stream()
                    .sorted(Comparator.comparingInt(PartETag::getPartNumber))
                    .collect(Collectors.toList());

            String url = cosMultipartUploadService.completeMultipartUpload(cosKey, uploadId, partETags);
            res.put("success", true);
            res.put("message", "合并成功");
            res.put("url", url);
            return res;
        } catch (Exception e) {
            logger.error("完成multipart失败", e);
            res.put("success", false);
            res.put("message", "合并失败: " + e.getMessage());
            return res;
        }
    }

    @PostMapping("/multipart/abort")
    @PreAuthorize("hasAnyRole('ROLE_TEACHER', 'ROLE_ADMIN')")
    public Map<String, Object> abortMultipart(
            @RequestParam("cosKey") String cosKey,
            @RequestParam("uploadId") String uploadId) {
        Map<String, Object> res = new HashMap<>();
        try {
            cosMultipartUploadService.abortMultipartUpload(cosKey, uploadId);
            res.put("success", true);
            res.put("message", "取消成功");
            return res;
        } catch (Exception e) {
            logger.error("取消multipart失败", e);
            res.put("success", false);
            res.put("message", "取消失败: " + e.getMessage());
            return res;
        }
    }
}


