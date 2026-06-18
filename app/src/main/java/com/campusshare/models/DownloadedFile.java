package com.campusshare.models;

/**
 * Model class representing a locally downloaded PDF file.
 */
public class DownloadedFile {

    private String fileName;
    private String filePath;
    private String category;
    private String subject;
    private long fileSize;
    private long downloadedAt;

    public DownloadedFile() {}

    public DownloadedFile(String fileName, String filePath, String category,
                          String subject, long fileSize) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.category = category;
        this.subject = subject;
        this.fileSize = fileSize;
        this.downloadedAt = System.currentTimeMillis();
    }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public long getDownloadedAt() { return downloadedAt; }
    public void setDownloadedAt(long downloadedAt) { this.downloadedAt = downloadedAt; }

    /**
     * Returns formatted file size string
     */
    public String getFormattedSize() {
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        return String.format("%.1f MB", fileSize / (1024.0 * 1024));
    }
}
