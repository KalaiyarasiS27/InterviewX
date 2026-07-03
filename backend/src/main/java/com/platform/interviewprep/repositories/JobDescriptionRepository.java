package com.platform.interviewprep.repositories;

import com.platform.interviewprep.entities.JobDescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JobDescriptionRepository extends JpaRepository<JobDescription, UUID> {
    List<JobDescription> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
