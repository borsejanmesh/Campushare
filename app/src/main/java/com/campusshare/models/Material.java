package com.campusshare.models;

import java.util.Date;

/**
 * Model class representing a study material uploaded by a student.
 */
public class Material {

    private String id;
    private String title;
    private String description;
    private String branch;
    private String semester;
    private String subject;
    private String category;
    private String uploadedBy;
    private String uploadedByName;
    private String fileURL;
    private Date timestamp;
    private long fileSize;

    public Material() {
        this.timestamp = new Date();
    }

    public Material(String title, String description, String branch, String semester,
                    String subject, String category, String uploadedBy,
                    String uploadedByName, String fileURL, long fileSize) {
        this.title = title;
        this.description = description;
        this.branch = branch;
        this.semester = semester;
        this.subject = subject;
        this.category = category;
        this.uploadedBy = uploadedBy;
        this.uploadedByName = uploadedByName;
        this.fileURL = fileURL;
        this.timestamp = new Date();
        this.fileSize = fileSize;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(String uploadedBy) { this.uploadedBy = uploadedBy; }

    public String getUploadedByName() { return uploadedByName; }
    public void setUploadedByName(String uploadedByName) { this.uploadedByName = uploadedByName; }

    public String getFileURL() { return fileURL; }
    public void setFileURL(String fileURL) { this.fileURL = fileURL; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    /**
     * Returns a formatted file size string (e.g., "1.2 MB")
     */
    public String getFormattedSize() {
        if (fileSize <= 0) return "Unknown size";
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        return String.format("%.1f MB", fileSize / (1024.0 * 1024));
    }
}
