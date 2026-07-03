package com.platform.interviewprep.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "coding_progress")
public class CodingProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private CodingProblem problem;

    @Column(length = 20)
    private String status;

    @Column(name = "submitted_code", columnDefinition = "TEXT")
    private String submittedCode;

    @Column(length = 50)
    private String language;

    @Column(name = "solved_at")
    private LocalDateTime solvedAt;

    public CodingProgress() {}

    public CodingProgress(UUID id, User user, CodingProblem problem, String status, String submittedCode, String language, LocalDateTime solvedAt) {
        this.id = id;
        this.user = user;
        this.problem = problem;
        this.status = status;
        this.submittedCode = submittedCode;
        this.language = language;
        this.solvedAt = solvedAt;
    }

    public static CodingProgressBuilder builder() {
        return new CodingProgressBuilder();
    }

    public static class CodingProgressBuilder {
        private UUID id;
        private User user;
        private CodingProblem problem;
        private String status;
        private String submittedCode;
        private String language;
        private LocalDateTime solvedAt;

        public CodingProgressBuilder id(UUID id) { this.id = id; return this; }
        public CodingProgressBuilder user(User user) { this.user = user; return this; }
        public CodingProgressBuilder problem(CodingProblem problem) { this.problem = problem; return this; }
        public CodingProgressBuilder status(String status) { this.status = status; return this; }
        public CodingProgressBuilder submittedCode(String submittedCode) { this.submittedCode = submittedCode; return this; }
        public CodingProgressBuilder language(String language) { this.language = language; return this; }
        public CodingProgressBuilder solvedAt(LocalDateTime solvedAt) { this.solvedAt = solvedAt; return this; }
        public CodingProgress build() {
            return new CodingProgress(id, user, problem, status, submittedCode, language, solvedAt);
        }
    }

    @PrePersist
    protected void onCreate() {
        solvedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public CodingProblem getProblem() { return problem; }
    public void setProblem(CodingProblem problem) { this.problem = problem; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSubmittedCode() { return submittedCode; }
    public void setSubmittedCode(String submittedCode) { this.submittedCode = submittedCode; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public LocalDateTime getSolvedAt() { return solvedAt; }
    public void setSolvedAt(LocalDateTime solvedAt) { this.solvedAt = solvedAt; }
}
