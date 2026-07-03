package com.platform.interviewprep.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "resumes")
public class Resume {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "extracted_text", columnDefinition = "TEXT")
    private String extractedText;

    @Column(name = "ats_score")
    private Integer atsScore;

    @Column(name = "analysis_json", columnDefinition = "TEXT")
    private String analysisJson;

    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;

    public Resume() {}

    public Resume(UUID id, User user, String fileName, String filePath, String extractedText, Integer atsScore, String analysisJson, LocalDateTime uploadedAt) {
        this.id = id;
        this.user = user;
        this.fileName = fileName;
        this.filePath = filePath;
        this.extractedText = extractedText;
        this.atsScore = atsScore;
        this.analysisJson = analysisJson;
        this.uploadedAt = uploadedAt;
    }

    public static ResumeBuilder builder() {
        return new ResumeBuilder();
    }

    public static class ResumeBuilder {
        private UUID id;
        private User user;
        private String fileName;
        private String filePath;
        private String extractedText;
        private Integer atsScore;
        private String analysisJson;
        private LocalDateTime uploadedAt;

        public ResumeBuilder id(UUID id) { this.id = id; return this; }
        public ResumeBuilder user(User user) { this.user = user; return this; }
        public ResumeBuilder fileName(String fileName) { this.fileName = fileName; return this; }
        public ResumeBuilder filePath(String filePath) { this.filePath = filePath; return this; }
        public ResumeBuilder extractedText(String extractedText) { this.extractedText = extractedText; return this; }
        public ResumeBuilder atsScore(Integer atsScore) { this.atsScore = atsScore; return this; }
        public ResumeBuilder analysisJson(String analysisJson) { this.analysisJson = analysisJson; return this; }
        public ResumeBuilder uploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; return this; }
        public Resume build() {
            return new Resume(id, user, fileName, filePath, extractedText, atsScore, analysisJson, uploadedAt);
        }
    }

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public String getExtractedText() { return extractedText; }
    public void setExtractedText(String extractedText) { this.extractedText = extractedText; }
    public Integer getAtsScore() { return atsScore; }
    public void setAtsScore(Integer atsScore) { this.atsScore = atsScore; }
    public String getAnalysisJson() { return analysisJson; }
    public void setAnalysisJson(String analysisJson) { this.analysisJson = analysisJson; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
}
