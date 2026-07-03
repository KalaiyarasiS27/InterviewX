package com.platform.interviewprep.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.interviewprep.entities.JobDescription;
import com.platform.interviewprep.entities.Resume;
import com.platform.interviewprep.entities.User;
import com.platform.interviewprep.repositories.JobDescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class JobDescriptionService {

    @Autowired
    private JobDescriptionRepository jobDescriptionRepository;

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private AiService aiService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public JobDescription createJobDescription(String title, String company, String rawText, User user) {
        String prompt = "Act as an ATS parser. Analyze the following Job Description raw text:\n" +
                rawText + "\n\n" +
                "You must respond ONLY with a JSON object of the following format:\n" +
                "{\n" +
                "  \"title\": \"" + title + "\",\n" +
                "  \"company\": \"" + company + "\",\n" +
                "  \"experienceLevel\": \"0-2 years\",\n" +
                "  \"skills\": [\"Java\", \"React\", \"SQL\"],\n" +
                "  \"responsibilities\": [\"Write clean code\", \"Collaborate with designers\"]\n" +
                "}\n" +
                "Do not include any markdown styling like ```json or any other text before/after the JSON.";

        String aiResponse = aiService.generateContent(prompt);
        String experience = "Entry Level";
        try {
            JsonNode rootNode = objectMapper.readTree(aiResponse);
            experience = rootNode.path("experienceLevel").asText("Entry Level");
        } catch (Exception e) {
            // ignore
        }

        JobDescription jobDescription = JobDescription.builder()
                .user(user)
                .title(title)
                .company(company)
                .rawText(rawText)
                .extractedSkillsJson(aiResponse)
                .experienceLevel(experience)
                .build();

        return jobDescriptionRepository.save(jobDescription);
    }

    public List<JobDescription> getJobsForUser(UUID userId) {
        return jobDescriptionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public JobDescription getJobDetails(UUID jobId, UUID userId) {
        JobDescription job = jobDescriptionRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job Description not found"));
        if (!job.getUser().getId().equals(userId)) {
            throw new SecurityException("Unauthorized access to job description");
        }
        return job;
    }

    public String runSkillGapAnalysis(UUID resumeId, UUID jobId, UUID userId) {
        Resume resume = resumeService.getResumeDetails(resumeId, userId);
        JobDescription job = getJobDetails(jobId, userId);

        String prompt = "Compare the candidate's resume text against the target job description to compute a skill gap comparison.\n\n" +
                "Target Job: " + job.getTitle() + " at " + job.getCompany() + "\n\n" +
                "Resume Text:\n" + resume.getExtractedText() + "\n\n" +
                "Job Description:\n" + job.getRawText() + "\n\n" +
                "You must respond ONLY with a JSON object of the following format:\n" +
                "{\n" +
                "  \"matchPercentage\": 75,\n" +
                "  \"matchingSkills\": [\"Java\", \"Spring Boot\", \"REST APIs\"],\n" +
                "  \"missingSkills\": [\"Docker\", \"Kubernetes\"],\n" +
                "  \"recommendations\": [\"Develop a project utilizing containerization\", \"Highlight database tuning experiences\"]\n" +
                "}\n" +
                "Do not include any markdown styling like ```json or any other text before/after the JSON.";

        return aiService.generateContent(prompt);
    }
}
