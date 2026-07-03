package com.platform.interviewprep.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "learning_roadmaps")
public class LearningRoadmap {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Column(name = "roadmap_json", nullable = false, columnDefinition = "TEXT")
    private String roadmapJson;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public LearningRoadmap() {}

    public LearningRoadmap(UUID id, User user, String roadmapJson, LocalDateTime createdAt) {
        this.id = id;
        this.user = user;
        this.roadmapJson = roadmapJson;
        this.createdAt = createdAt;
    }

    public static LearningRoadmapBuilder builder() {
        return new LearningRoadmapBuilder();
    }

    public static class LearningRoadmapBuilder {
        private UUID id;
        private User user;
        private String roadmapJson;
        private LocalDateTime createdAt;

        public LearningRoadmapBuilder id(UUID id) { this.id = id; return this; }
        public LearningRoadmapBuilder user(User user) { this.user = user; return this; }
        public LearningRoadmapBuilder roadmapJson(String roadmapJson) { this.roadmapJson = roadmapJson; return this; }
        public LearningRoadmapBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public LearningRoadmap build() {
            return new LearningRoadmap(id, user, roadmapJson, createdAt);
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
    public String getRoadmapJson() { return roadmapJson; }
    public void setRoadmapJson(String roadmapJson) { this.roadmapJson = roadmapJson; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
