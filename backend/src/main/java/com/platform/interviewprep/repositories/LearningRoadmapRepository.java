package com.platform.interviewprep.repositories;

import com.platform.interviewprep.entities.LearningRoadmap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LearningRoadmapRepository extends JpaRepository<LearningRoadmap, UUID> {
    List<LearningRoadmap> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
