package com.platform.interviewprep.controllers;

import com.platform.interviewprep.entities.Resume;
import com.platform.interviewprep.entities.User;
import com.platform.interviewprep.repositories.UserRepository;
import com.platform.interviewprep.services.ResumeService;
import com.platform.interviewprep.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/resumes")
@CrossOrigin
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error: Uploaded file is empty."));
        }

        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User context not found"));

        try {
            Resume resume = resumeService.saveResume(file, user);
            return ResponseEntity.ok(Map.of(
                    "id", resume.getId(),
                    "fileName", resume.getFileName(),
                    "message", "Resume uploaded and parsed successfully!"
            ));
        } catch (IOException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Resume>> getResumes(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<Resume> resumes = resumeService.getResumesForUser(userDetails.getId());
        return ResponseEntity.ok(resumes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getResume(@PathVariable("id") UUID id, @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            Resume resume = resumeService.getResumeDetails(id, userDetails.getId());
            return ResponseEntity.ok(resume);
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<?> analyzeResume(@PathVariable("id") UUID id, @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            Resume resume = resumeService.analyzeResume(id, userDetails.getId());
            return ResponseEntity.ok(resume);
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteResume(@PathVariable("id") UUID id, @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            resumeService.deleteResume(id, userDetails.getId());
            return ResponseEntity.ok(Map.of("message", "Resume deleted successfully!"));
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }
}
