package com.platform.interviewprep.services;

import com.platform.interviewprep.entities.Resume;
import com.platform.interviewprep.entities.User;
import com.platform.interviewprep.repositories.ResumeRepository;
import com.platform.interviewprep.utils.DocumentParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class ResumeService {

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private DocumentParser documentParser;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public Resume saveResume(MultipartFile file, User user) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new IllegalArgumentException("Invalid file name");
        }
        
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
        Path targetPath = uploadPath.resolve(uniqueFilename);

        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        String extractedText = documentParser.parseDocument(file);

        Resume resume = Resume.builder()
                .user(user)
                .fileName(originalFilename)
                .filePath(targetPath.toAbsolutePath().toString())
                .extractedText(extractedText)
                .build();

        return resumeRepository.save(resume);
    }

    public List<Resume> getResumesForUser(UUID userId) {
        return resumeRepository.findByUserIdOrderByUploadedAtDesc(userId);
    }

    public Resume getResumeDetails(UUID resumeId, UUID userId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("Resume not found"));
        if (!resume.getUser().getId().equals(userId)) {
            throw new SecurityException("Unauthorized access to resume");
        }
        return resume;
    }

    public void deleteResume(UUID resumeId, UUID userId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("Resume not found"));
        if (!resume.getUser().getId().equals(userId)) {
            throw new SecurityException("Unauthorized access to resume");
        }

        try {
            Files.deleteIfExists(Paths.get(resume.getFilePath()));
        } catch (IOException e) {
            // Fail silently or log
        }

        resumeRepository.delete(resume);
    }

    @Autowired
    private AiService aiService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Resume analyzeResume(UUID resumeId, UUID userId) {
        Resume resume = getResumeDetails(resumeId, userId);
        
        String prompt = "Act as a professional recruiter and ATS parsing engine. Analyze the following resume text:\n" +
                resume.getExtractedText() + "\n\n" +
                "You must respond ONLY with a JSON object of the following format:\n" +
                "{\n" +
                "  \"atsScore\": 85,\n" +
                "  \"skills\": [\"Java\", \"Spring Boot\", \"REST APIs\"],\n" +
                "  \"strengths\": [\"Strong backend experience\", \"Good cloud integration\"],\n" +
                "  \"weaknesses\": [\"Lacks unit testing projects\", \"No DevOps experience\"],\n" +
                "  \"missingSkills\": [\"Docker\", \"JUnit\", \"AWS\"],\n" +
                "  \"recommendations\": [\"Add a section on JUnit tests\", \"Highlight cloud projects\"]\n" +
                "}\n" +
                "Do not include any markdown styling like ```json or any other text before/after the JSON.";

        String aiResponse = aiService.generateContent(prompt);

        try {
            JsonNode rootNode = objectMapper.readTree(aiResponse);
            int score = rootNode.path("atsScore").asInt(75);
            resume.setAtsScore(score);
            resume.setAnalysisJson(aiResponse);
        } catch (Exception e) {
            resume.setAtsScore(70);
            resume.setAnalysisJson(aiResponse);
        }

        return resumeRepository.save(resume);
    }
}
