package com.platform.interviewprep.controllers;

import com.platform.interviewprep.entities.*;
import com.platform.interviewprep.repositories.UserRepository;
import com.platform.interviewprep.services.InterviewService;
import com.platform.interviewprep.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/interviews")
@CrossOrigin
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/generate")
    public ResponseEntity<?> generateSession(
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        String resumeIdStr = request.get("resumeId");
        String jobIdStr = request.get("jobId");

        if (resumeIdStr == null || jobIdStr == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error: Resume ID and Job ID are required."));
        }

        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        try {
            InterviewResult session = interviewService.generateInterviewSession(
                    UUID.fromString(resumeIdStr), UUID.fromString(jobIdStr), user);
            return ResponseEntity.ok(session);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{id}/questions")
    public ResponseEntity<?> getQuestions(
            @PathVariable("id") UUID id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            List<InterviewQuestion> questions = interviewService.getQuestionsForSession(id, userDetails.getId());
            return ResponseEntity.ok(questions);
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/submit-answer")
    public ResponseEntity<?> submitAnswer(
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        String questionIdStr = request.get("questionId");
        String answerText = request.get("answerText");

        if (questionIdStr == null || answerText == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error: Question ID and answer text are required."));
        }

        try {
            InterviewQuestion question = interviewService.submitAnswer(
                    UUID.fromString(questionIdStr), answerText, userDetails.getId());
            return ResponseEntity.ok(question);
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<?> completeInterview(
            @PathVariable("id") UUID id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            InterviewResult session = interviewService.completeInterview(id, userDetails.getId());
            return ResponseEntity.ok(session);
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<InterviewResult>> getHistory(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<InterviewResult> history = interviewService.getHistoryForUser(userDetails.getId());
        return ResponseEntity.ok(history);
    }
}
