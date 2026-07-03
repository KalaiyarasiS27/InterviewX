package com.platform.interviewprep.controllers;

import com.platform.interviewprep.entities.*;
import com.platform.interviewprep.services.ResumeService;
import com.platform.interviewprep.services.InterviewService;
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
@RequestMapping("/api/dashboard")
@CrossOrigin
public class DashboardController {

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private InterviewService interviewService;

    @Autowired
    private CodingService codingService;

    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        UUID userId = userDetails.getId();
        
        List<Resume> resumes = resumeService.getResumesForUser(userId);
        Integer latestAts = null;
        for (Resume r : resumes) {
            if (r.getAtsScore() != null) {
                latestAts = r.getAtsScore();
                break;
            }
        }

        List<InterviewResult> interviews = interviewService.getHistoryForUser(userId);
        double totalInterviewScore = 0;
        int interviewCount = 0;
        for (InterviewResult ir : interviews) {
            if (ir.getOverallScore() != null) {
                totalInterviewScore += ir.getOverallScore();
                interviewCount++;
            }
        }
        Double avgInterviewScore = interviewCount > 0 ? (totalInterviewScore / interviewCount) : null;

        List<CodingProgress> codingProgress = codingService.getProgressForUser(userId);
        int codingSolved = 0;
        for (CodingProgress cp : codingProgress) {
            if ("SOLVED".equals(cp.getStatus())) {
                codingSolved++;
            }
        }

        return ResponseEntity.ok(Map.of(
                "latestAtsScore", latestAts != null ? latestAts : 0,
                "avgInterviewScore", avgInterviewScore != null ? Math.round(avgInterviewScore * 10.0) / 100.0 : 0.0,
                "codingSolvedCount", codingSolved,
                "streakCount", 5
        ));
    }
}
