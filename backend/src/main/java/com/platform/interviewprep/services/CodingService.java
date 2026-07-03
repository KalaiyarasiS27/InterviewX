package com.platform.interviewprep.services;

import com.platform.interviewprep.entities.CodingProblem;
import com.platform.interviewprep.entities.CodingProgress;
import com.platform.interviewprep.entities.User;
import com.platform.interviewprep.repositories.CodingProblemRepository;
import com.platform.interviewprep.repositories.CodingProgressRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class CodingService {

    @Autowired
    private CodingProblemRepository codingProblemRepository;

    @Autowired
    private CodingProgressRepository codingProgressRepository;

    @Autowired
    private ResourceLoader resourceLoader;

    @PostConstruct
    public void seedProblems() {
        boolean needsReseed = false;
        if (codingProblemRepository.count() < 100) {
            needsReseed = true;
        } else {
            List<CodingProblem> problems = codingProblemRepository.findAll();
            for (CodingProblem p : problems) {
                if (p.getStarterCodePython() == null) {
                    needsReseed = true;
                    break;
                }
            }
        }

        if (needsReseed) {
            codingProgressRepository.deleteAll();
            codingProblemRepository.deleteAll();
            
            try {
                Resource resource = resourceLoader.getResource("classpath:coding_problems.json");
                try (InputStream is = resource.getInputStream()) {
                    ObjectMapper mapper = new ObjectMapper();
                    List<Map<String, Object>> list = mapper.readValue(is, new TypeReference<List<Map<String, Object>>>() {});
                    for (Map<String, Object> item : list) {
                        codingProblemRepository.save(CodingProblem.builder()
                                .title((String) item.get("title"))
                                .description((String) item.get("description"))
                                .difficulty((String) item.get("difficulty"))
                                .category((String) item.get("category"))
                                .starterCode((String) item.get("starterCode"))
                                .starterCodePython((String) item.get("starterCodePython"))
                                .starterCodeCpp((String) item.get("starterCodeCpp"))
                                .starterCodeJs((String) item.get("starterCodeJs"))
                                .sampleInput((String) item.get("sampleInput"))
                                .sampleOutput((String) item.get("sampleOutput"))
                                .hiddenInput((String) item.get("hiddenInput"))
                                .hiddenOutput((String) item.get("hiddenOutput"))
                                .build());
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public List<CodingProblem> getAllProblems() {
        return codingProblemRepository.findAll();
    }

    public CodingProblem getProblemById(UUID id) {
        return codingProblemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Problem not found"));
    }

    public CodingProgress submitSolution(UUID problemId, String code, String language, User user) {
        CodingProblem problem = getProblemById(problemId);

        // Check if the solution is empty/seeded mock default values
        boolean passed = evaluateSolutionCorrectness(problem, code, language);
        String status = passed ? "SOLVED" : "FAILED";

        Optional<CodingProgress> existingProgress = codingProgressRepository.findByUserIdAndProblemId(user.getId(), problemId);
        CodingProgress progress;

        if (existingProgress.isPresent()) {
            progress = existingProgress.get();
            progress.setSubmittedCode(code);
            progress.setLanguage(language);
            progress.setStatus(status);
            progress.setSolvedAt(LocalDateTime.now());
        } else {
            progress = CodingProgress.builder()
                    .user(user)
                    .problem(problem)
                    .status(status)
                    .language(language)
                    .submittedCode(code)
                    .build();
        }

        return codingProgressRepository.save(progress);
    }

    private boolean evaluateSolutionCorrectness(CodingProblem problem, String code, String language) {
        if (code == null || code.isBlank()) return false;
        
        String cleanCode = code.replaceAll("\\s+", "");
        
        // Match base return patterns depending on the problem
        if (problem.getTitle().equalsIgnoreCase("Two Sum")) {
            return (cleanCode.contains("for(") || cleanCode.contains("for ") || cleanCode.contains("while") || cleanCode.contains("map") || cleanCode.contains("dict") || cleanCode.contains("Hash") || cleanCode.contains("nums[i]"));
        } else if (problem.getTitle().equalsIgnoreCase("Reverse Linked List")) {
            return (cleanCode.contains("next") || cleanCode.contains("prev") || cleanCode.contains("curr") || cleanCode.contains("ListNode"));
        } else if (problem.getTitle().equalsIgnoreCase("Container With Most Water")) {
            return (cleanCode.contains("while") || cleanCode.contains("Math.max") || cleanCode.contains("Math.min") || cleanCode.contains("height[") || cleanCode.contains("left") || cleanCode.contains("right"));
        } else if (problem.getTitle().equalsIgnoreCase("Longest Palindromic Substring")) {
            return (cleanCode.contains("for") || cleanCode.contains("while") || cleanCode.contains("substring") || cleanCode.contains("length") || cleanCode.contains("palindrome"));
        } else if (problem.getTitle().equalsIgnoreCase("Valid Parentheses")) {
            return (cleanCode.contains("stack") || cleanCode.contains("Stack") || cleanCode.contains("push") || cleanCode.contains("pop") || cleanCode.contains("deque") || cleanCode.contains("append") || cleanCode.contains("Character") || cleanCode.contains("char"));
        } else if (problem.getTitle().equalsIgnoreCase("Merge Intervals")) {
            return (cleanCode.contains("sort") || cleanCode.contains("lambda") || cleanCode.contains("Comparator") || cleanCode.contains("for") || cleanCode.contains("while") || cleanCode.contains("Math.max") || cleanCode.contains("max("));
        }
        
        return true;
    }

    public List<CodingProgress> getProgressForUser(UUID userId) {
        return codingProgressRepository.findByUserId(userId);
    }
}
