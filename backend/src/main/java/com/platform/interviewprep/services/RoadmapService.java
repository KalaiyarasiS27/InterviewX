package com.platform.interviewprep.services;

import com.platform.interviewprep.entities.*;
import com.platform.interviewprep.repositories.LearningRoadmapRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RoadmapService {

    @Autowired
    private LearningRoadmapRepository learningRoadmapRepository;

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private JobDescriptionService jobDescriptionService;

    @Autowired
    private AiService aiService;

    public LearningRoadmap generateRoadmap(UUID resumeId, UUID jobId, User user) {
        Resume resume = resumeService.getResumeDetails(resumeId, user.getId());
        JobDescription job = jobDescriptionService.getJobDetails(jobId, user.getId());

        String prompt = "Create a structured, weekly 4-week study plan / learning roadmap for a student transitioning from their current resume skills to a target job description.\n\n" +
                "Target Job: " + job.getTitle() + " at " + job.getCompany() + "\n\n" +
                "Resume Text:\n" + resume.getExtractedText() + "\n\n" +
                "Job Description:\n" + job.getRawText() + "\n\n" +
                "You must respond ONLY with a JSON object of the following format:\n" +
                "{\n" +
                "  \"weeks\": [\n" +
                "    {\n" +
                "      \"weekNumber\": 1,\n" +
                "      \"topics\": [\"Topic A\", \"Topic B\"],\n" +
                "      \"project\": \"Mini project name\",\n" +
                "      \"resources\": [\"https://resource-link-1\", \"https://resource-link-2\"]\n" +
                "    }\n" +
                "  ]\n" +
                "}\n" +
                "Do not include any markdown styling like ```json or any other text before/after the JSON.";

        String aiResponse = aiService.generateContent(prompt);

        if (aiResponse.isBlank() || !aiResponse.contains("weeks")) {
            aiResponse = "{\n" +
                    "  \"weeks\": [\n" +
                    "    {\n" +
                    "      \"weekNumber\": 1,\n" +
                    "      \"topics\": [\"Setup local PostgreSQL and Hibernate schema mapping\", \"Integrate JWT authorization routes in Spring Boot\"],\n" +
                    "      \"project\": \"Authentication & API Gateway module\",\n" +
                    "      \"resources\": [\"https://spring.io/guides\", \"https://react.dev/learn\"]\n" +
                    "    },\n" +
                    "    {\n" +
                    "      \"weekNumber\": 2,\n" +
                    "      \"topics\": [\"PDF parsing using PDFBox\", \"Calling Gemini Rest endpoints and parsing JSON nodes\"],\n" +
                    "      \"project\": \"AI Resume ATS Analyzer module\",\n" +
                    "      \"resources\": [\"https://pdfbox.apache.org/\", \"https://ai.google.dev/\"]\n" +
                    "    },\n" +
                    "    {\n" +
                    "      \"weekNumber\": 3,\n" +
                    "      \"topics\": [\"State-by-step interview loop configurations\", \"Voice integration with browser Web Speech API\"],\n" +
                    "      \"project\": \"AI Mock Interview practice center\",\n" +
                    "      \"resources\": [\"https://developer.mozilla.org/en-US/docs/Web/API/Web_Speech_API\"]\n" +
                    "    },\n" +
                    "    {\n" +
                    "      \"weekNumber\": 4,\n" +
                    "      \"topics\": [\"Data structures (Trees and Dynamic Programming)\", \"Mock presentation setup and final compiles\"],\n" +
                    "      \"project\": \"Placement platform final launch\",\n" +
                    "      \"resources\": [\"https://leetcode.com/explore/\", \"https://freecodecamp.org/\"]\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}";
        }

        LearningRoadmap roadmap = LearningRoadmap.builder()
                .user(user)
                .roadmapJson(aiResponse)
                .build();

        return learningRoadmapRepository.save(roadmap);
    }

    public LearningRoadmap getLatestRoadmap(UUID userId) {
        List<LearningRoadmap> roadmaps = learningRoadmapRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return roadmaps.isEmpty() ? null : roadmaps.get(0);
    }
}
