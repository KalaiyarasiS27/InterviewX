package com.platform.interviewprep.repositories;

import com.platform.interviewprep.entities.CodingProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CodingProgressRepository extends JpaRepository<CodingProgress, UUID> {
    List<CodingProgress> findByUserId(UUID userId);
    Optional<CodingProgress> findByUserIdAndProblemId(UUID userId, UUID problemId);
}
