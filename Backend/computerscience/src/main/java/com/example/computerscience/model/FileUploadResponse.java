package com.example.computerscience.model;

import java.util.List;

public class FileUploadResponse {
    private boolean success;
    private String message;
    private String fileIdentifier;
    private String filePath;
    private String fileUrl; // 文件访问URL
    private UploadProgress progress;

    public static class UploadProgress {
        private List<Integer> uploadedChunks;
        private int totalChunks;
        private double percentage;

        public List<Integer> getUploadedChunks() {
            return uploadedChunks;
        }

        public void setUploadedChunks(List<Integer> uploadedChunks) {
            this.uploadedChunks = uploadedChunks;
        }

        public int getTotalChunks() {
            return totalChunks;
        }

        public void setTotalChunks(int totalChunks) {
            this.totalChunks = totalChunks;
        }

        public double getPercentage() {
            return percentage;
        }

        public void setPercentage(double percentage) {
            this.percentage = percentage;
        }
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFileIdentifier() {
        return fileIdentifier;
    }

    public void setFileIdentifier(String fileIdentifier) {
        this.fileIdentifier = fileIdentifier;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public UploadProgress getProgress() {
        return progress;
    }

    public void setProgress(UploadProgress progress) {
        this.progress = progress;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }
}