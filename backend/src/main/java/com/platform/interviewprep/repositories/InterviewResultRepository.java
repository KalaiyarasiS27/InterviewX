package com.platform.interviewprep.repositories;

import com.platform.interviewprep.entities.InterviewResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InterviewResultRepository extends JpaRepository<InterviewResult, UUID> {
    List<InterviewResult> findByUserIdOrderByConductedAtDesc(UUID userId);
}
