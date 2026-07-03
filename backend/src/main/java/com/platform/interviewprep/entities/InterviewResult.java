package com.platform.interviewprep.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "interview_results")
public class InterviewResult {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Resume resume;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_description_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JobDescription jobDescription;

    @Column(name = "overall_score")
    private Integer overallScore;

    @Column(name = "evaluation_json", columnDefinition = "TEXT")
    private String evaluationJson;

    @Column(name = "conducted_at", updatable = false)
    private LocalDateTime conductedAt;

    public InterviewResult() {}

    public InterviewResult(UUID id, User user, Resume resume, JobDescription jobDescription, Integer overallScore, String evaluationJson, LocalDateTime conductedAt) {
        this.id = id;
        this.user = user;
        this.resume = resume;
        this.jobDescription = jobDescription;
        this.overallScore = overallScore;
        this.evaluationJson = evaluationJson;
        this.conductedAt = conductedAt;
    }

    public static InterviewResultBuilder builder() {
        return new InterviewResultBuilder();
    }

    public static class InterviewResultBuilder {
        private UUID id;
        private User user;
        private Resume resume;
        private JobDescription jobDescription;
        private Integer overallScore;
        private String evaluationJson;
        private LocalDateTime conductedAt;

        public InterviewResultBuilder id(UUID id) { this.id = id; return this; }
        public InterviewResultBuilder user(User user) { this.user = user; return this; }
        public InterviewResultBuilder resume(Resume resume) { this.resume = resume; return this; }
        public InterviewResultBuilder jobDescription(JobDescription jobDescription) { this.jobDescription = jobDescription; return this; }
        public InterviewResultBuilder overallScore(Integer overallScore) { this.overallScore = overallScore; return this; }
        public InterviewResultBuilder evaluationJson(String evaluationJson) { this.evaluationJson = evaluationJson; return this; }
        public InterviewResultBuilder conductedAt(LocalDateTime conductedAt) { this.conductedAt = conductedAt; return this; }
        public InterviewResult build() {
            return new InterviewResult(id, user, resume, jobDescription, overallScore, evaluationJson, conductedAt);
        }
    }

    @PrePersist
    protected void onCreate() {
        conductedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Resume getResume() { return resume; }
    public void setResume(Resume resume) { this.resume = resume; }
    public JobDescription getJobDescription() { return jobDescription; }
    public void setJobDescription(JobDescription jobDescription) { this.jobDescription = jobDescription; }
    public Integer getOverallScore() { return overallScore; }
    public void setOverallScore(Integer overallScore) { this.overallScore = overallScore; }
    public String getEvaluationJson() { return evaluationJson; }
    public void setEvaluationJson(String evaluationJson) { this.evaluationJson = evaluationJson; }
    public LocalDateTime getConductedAt() { return conductedAt; }
    public void setConductedAt(LocalDateTime conductedAt) { this.conductedAt = conductedAt; }
}
