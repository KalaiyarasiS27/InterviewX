package com.platform.interviewprep.controllers;

import com.platform.interviewprep.entities.JobDescription;
import com.platform.interviewprep.entities.User;
import com.platform.interviewprep.repositories.UserRepository;
import com.platform.interviewprep.services.JobDescriptionService;
import com.platform.interviewprep.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin
public class JobDescriptionController {

    @Autowired
    private JobDescriptionService jobDescriptionService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<?> createJob(
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        String title = request.get("title");
        String company = request.get("company");
        String rawText = request.get("rawText");

        if (title == null || title.isBlank() || rawText == null || rawText.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error: Title and raw text are required."));
        }

        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        try {
            JobDescription job = jobDescriptionService.createJobDescription(title, company, rawText, user);
            return ResponseEntity.ok(job);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<JobDescription>> getJobs(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<JobDescription> jobs = jobDescriptionService.getJobsForUser(userDetails.getId());
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getJob(
            @PathVariable("id") UUID id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            JobDescription job = jobDescriptionService.getJobDetails(id, userDetails.getId());
            return ResponseEntity.ok(job);
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/compare")
    public ResponseEntity<?> compareResumeAndJob(
            @RequestParam("resumeId") UUID resumeId,
            @RequestParam("jobId") UUID jobId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            String analysisResult = jobDescriptionService.runSkillGapAnalysis(resumeId, jobId, userDetails.getId());
            // Returned string is JSON string ready to parse by the client directly
            return ResponseEntity.ok(analysisResult);
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }
}
