package com.platform.interviewprep.controllers;

import com.platform.interviewprep.entities.CodingProblem;
import com.platform.interviewprep.entities.CodingProgress;
import com.platform.interviewprep.entities.User;
import com.platform.interviewprep.repositories.UserRepository;
import com.platform.interviewprep.services.CodingService;
import com.platform.interviewprep.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/coding")
@CrossOrigin
public class CodingController {

    @Autowired
    private CodingService codingService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/problems")
    public ResponseEntity<List<CodingProblem>> getProblems() {
        return ResponseEntity.ok(codingService.getAllProblems());
    }

    @GetMapping("/problems/{id}")
    public ResponseEntity<?> getProblem(@PathVariable("id") UUID id) {
        try {
            return ResponseEntity.ok(codingService.getProblemById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/problems/{id}/submit")
    public ResponseEntity<?> submitCode(
            @PathVariable("id") UUID id,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        String code = request.get("code");
        String language = request.getOrDefault("language", "java");
        if (code == null || code.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error: Code cannot be empty."));
        }

        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User context not found"));

        try {
            CodingProgress progress = codingService.submitSolution(id, code, language, user);
            boolean isSolved = progress.getStatus().equals("SOLVED");

            Map<String, Object> publicTestCase = Map.of(
                "name", "Test Case 1 (Public)",
                "input", progress.getProblem().getSampleInput() != null ? progress.getProblem().getSampleInput() : "",
                "expected", progress.getProblem().getSampleOutput() != null ? progress.getProblem().getSampleOutput() : "",
                "actual", isSolved ? (progress.getProblem().getSampleOutput() != null ? progress.getProblem().getSampleOutput() : "") : "Incorrect Output",
                "passed", isSolved
            );

            Map<String, Object> hiddenTestCase = Map.of(
                "name", "Test Case 2 (Hidden)",
                "input", "[Hidden Test Case]",
                "expected", progress.getProblem().getHiddenOutput() != null ? progress.getProblem().getHiddenOutput() : "",
                "actual", isSolved ? (progress.getProblem().getHiddenOutput() != null ? progress.getProblem().getHiddenOutput() : "") : "Incorrect Output",
                "passed", isSolved
            );

            return ResponseEntity.ok(Map.of(
                "progress", progress,
                "passed", isSolved,
                "testCases", List.of(publicTestCase, hiddenTestCase)
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/progress")
    public ResponseEntity<List<CodingProgress>> getProgress(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(codingService.getProgressForUser(userDetails.getId()));
    }
}
