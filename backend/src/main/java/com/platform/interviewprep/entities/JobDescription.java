package com.platform.interviewprep.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "job_descriptions")
public class JobDescription {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 100)
    private String company;

    @Column(name = "raw_text", nullable = false, columnDefinition = "TEXT")
    private String rawText;

    @Column(name = "extracted_skills", columnDefinition = "TEXT")
    private String extractedSkillsJson;

    @Column(name = "experience_level", length = 50)
    private String experienceLevel;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public JobDescription() {}

    public JobDescription(UUID id, User user, String title, String company, String rawText, String extractedSkillsJson, String experienceLevel, LocalDateTime createdAt) {
        this.id = id;
        this.user = user;
        this.title = title;
        this.company = company;
        this.rawText = rawText;
        this.extractedSkillsJson = extractedSkillsJson;
        this.experienceLevel = experienceLevel;
        this.createdAt = createdAt;
    }

    public static JobDescriptionBuilder builder() {
        return new JobDescriptionBuilder();
    }

    public static class JobDescriptionBuilder {
        private UUID id;
        private User user;
        private String title;
        private String company;
        private String rawText;
        private String extractedSkillsJson;
        private String experienceLevel;
        private LocalDateTime createdAt;

        public JobDescriptionBuilder id(UUID id) { this.id = id; return this; }
        public JobDescriptionBuilder user(User user) { this.user = user; return this; }
        public JobDescriptionBuilder title(String title) { this.title = title; return this; }
        public JobDescriptionBuilder company(String company) { this.company = company; return this; }
        public JobDescriptionBuilder rawText(String rawText) { this.rawText = rawText; return this; }
        public JobDescriptionBuilder extractedSkillsJson(String extractedSkillsJson) { this.extractedSkillsJson = extractedSkillsJson; return this; }
        public JobDescriptionBuilder experienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; return this; }
        public JobDescriptionBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public JobDescription build() {
            return new JobDescription(id, user, title, company, rawText, extractedSkillsJson, experienceLevel, createdAt);
        }
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getRawText() { return rawText; }
    public void setRawText(String rawText) { this.rawText = rawText; }
    public String getExtractedSkillsJson() { return extractedSkillsJson; }
    public void setExtractedSkillsJson(String extractedSkillsJson) { this.extractedSkillsJson = extractedSkillsJson; }
    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
