package com.platform.interviewprep.controllers;

import com.platform.interviewprep.entities.LearningRoadmap;
import com.platform.interviewprep.entities.User;
import com.platform.interviewprep.repositories.UserRepository;
import com.platform.interviewprep.services.RoadmapService;
import com.platform.interviewprep.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/roadmaps")
@CrossOrigin
public class RoadmapController {

    @Autowired
    private RoadmapService roadmapService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/generate")
    public ResponseEntity<?> generateRoadmap(
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        String resumeIdStr = request.get("resumeId");
        String jobIdStr = request.get("jobId");

        if (resumeIdStr == null || jobIdStr == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error: Resume ID and Job ID are required."));
        }

        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User context not found"));

        try {
            LearningRoadmap roadmap = roadmapService.generateRoadmap(
                    UUID.fromString(resumeIdStr), UUID.fromString(jobIdStr), user);
            return ResponseEntity.ok(roadmap);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/latest")
    public ResponseEntity<?> getLatestRoadmap(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        LearningRoadmap roadmap = roadmapService.getLatestRoadmap(userDetails.getId());
        if (roadmap == null) {
            return ResponseEntity.ok().body(Map.of("message", "No roadmap generated yet."));
        }
        return ResponseEntity.ok(roadmap);
    }
}
