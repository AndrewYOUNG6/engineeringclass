package com.example.computerscience.service;

import com.example.computerscience.config.FileUploadConfig;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;

@Service
public class FileStorageService {

    @Autowired
    private FileUploadConfig fileUploadConfig;

    public void saveChunk(String fileIdentifier, int chunkNumber, MultipartFile file) throws IOException {
        // 创建临时目录（如果不存在）
        Path tempDir = Paths.get(fileUploadConfig.getTempDir(), fileIdentifier);
        Files.createDirectories(tempDir);

        // 保存分片文件
        Path chunkPath = tempDir.resolve("chunk-" + chunkNumber);
        try (InputStream inputStream = file.getInputStream();
             OutputStream outputStream = Files.newOutputStream(chunkPath)) {
            IOUtils.copy(inputStream, outputStream);
        }
    }

    public String mergeChunks(String fileIdentifier, String fileName, int totalChunks) throws IOException {
        // 创建存储目录（如果不存在）
        Path storageDir = Paths.get(fileUploadConfig.getStorageDir());
        Files.createDirectories(storageDir);

        // 合并所有分片
        Path mergedFilePath = storageDir.resolve(fileName);
        try (OutputStream outputStream = Files.newOutputStream(mergedFilePath, java.nio.file.StandardOpenOption.CREATE)) {
            for (int i = 1; i <= totalChunks; i++) {
                Path chunkPath = Paths.get(fileUploadConfig.getTempDir(), fileIdentifier, "chunk-" + i);
                try (InputStream inputStream = Files.newInputStream(chunkPath)) {
                    IOUtils.copy(inputStream, outputStream);
                }
            }
        }

        // 清理临时文件
        cleanTempFiles(fileIdentifier);

        return mergedFilePath.toString();
    }

    public void cleanTempFiles(String fileIdentifier) throws IOException {
        Path tempDir = Paths.get(fileUploadConfig.getTempDir(), fileIdentifier);
        if (Files.exists(tempDir)) {
            // 递归删除临时目录及其内容
            Files.walk(tempDir)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        }
    }

    public boolean isChunkExists(String fileIdentifier, int chunkNumber) {
        Path chunkPath = Paths.get(fileUploadConfig.getTempDir(), fileIdentifier, "chunk-" + chunkNumber);
        return Files.exists(chunkPath);
    }

    public String getFileStoragePath(String fileName) {
        Path storageDir = Paths.get(fileUploadConfig.getStorageDir());
        Path filePath = storageDir.resolve(fileName);
        return filePath.toString();
    }
}