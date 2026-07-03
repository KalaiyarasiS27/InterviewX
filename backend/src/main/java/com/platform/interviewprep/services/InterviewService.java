package com.platform.interviewprep.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.interviewprep.entities.*;
import com.platform.interviewprep.repositories.InterviewQuestionRepository;
import com.platform.interviewprep.repositories.InterviewResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class InterviewService {

    @Autowired
    private InterviewResultRepository interviewResultRepository;

    @Autowired
    private InterviewQuestionRepository interviewQuestionRepository;

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private JobDescriptionService jobDescriptionService;

    @Autowired
    private AiService aiService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public InterviewResult generateInterviewSession(UUID resumeId, UUID jobId, User user) {
        Resume resume = resumeService.getResumeDetails(resumeId, user.getId());
        JobDescription job = jobDescriptionService.getJobDetails(jobId, user.getId());

        InterviewResult session = InterviewResult.builder()
                .user(user)
                .resume(resume)
                .jobDescription(job)
                .build();
        session = interviewResultRepository.save(session);

        String prompt = "Generate exactly 5 tailored interview questions based on the candidate's resume and target job description.\n\n" +
                "Target Job: " + job.getTitle() + " at " + job.getCompany() + "\n\n" +
                "Resume Text:\n" + resume.getExtractedText() + "\n\n" +
                "Job Description:\n" + job.getRawText() + "\n\n" +
                "Provide one question for each category: Technical, HR, Coding, Project-Based, and Behavioral.\n\n" +
                "You must respond ONLY with a JSON array of the following format:\n" +
                "[\n" +
                "  { \"questionText\": \"Explain how you solved X dynamic problem.\", \"category\": \"Technical\" },\n" +
                "  { \"questionText\": \"Write code to merge two sorted arrays.\", \"category\": \"Coding\" }\n" +
                "]\n" +
                "Do not include any markdown styling like ```json or any other text before/after the JSON.";

        String aiResponse = aiService.generateContent(prompt);
        List<InterviewQuestion> questions = new ArrayList<>();

        try {
            JsonNode arrayNode = objectMapper.readTree(aiResponse);
            if (arrayNode.isArray()) {
                for (JsonNode node : arrayNode) {
                    InterviewQuestion q = InterviewQuestion.builder()
                            .interviewResult(session)
                            .questionText(node.path("questionText").asText())
                            .category(node.path("category").asText("Technical"))
                            .build();
                    questions.add(interviewQuestionRepository.save(q));
                }
            }
        } catch (Exception e) {
            String[] categories = {"Technical", "Coding", "Behavioral", "Project", "HR"};
            String[] fallbacks = {
                "Explain the life cycle of a Spring bean.",
                "Implement a function in Java to reverse a linked list.",
                "Tell me about a project where you collaborated with multiple team members.",
                "How would you optimize a database query with index scans?",
                "What are your long-term career aspirations as a Software Engineer?"
            };
            for (int i = 0; i < fallbacks.length; i++) {
                InterviewQuestion q = InterviewQuestion.builder()
                        .interviewResult(session)
                        .questionText(fallbacks[i])
                        .category(categories[i])
                        .build();
                questions.add(interviewQuestionRepository.save(q));
            }
        }

        return session;
    }

    public List<InterviewQuestion> getQuestionsForSession(UUID interviewId, UUID userId) {
        InterviewResult session = interviewResultRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        if (!session.getUser().getId().equals(userId)) {
            throw new SecurityException("Unauthorized access to interview session");
        }
        return interviewQuestionRepository.findByInterviewResultId(interviewId);
    }

    public InterviewQuestion submitAnswer(UUID questionId, String userAnswer, UUID userId) {
        InterviewQuestion question = interviewQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        if (!question.getInterviewResult().getUser().getId().equals(userId)) {
            throw new SecurityException("Unauthorized answer submission");
        }

        String prompt = "Evaluate the candidate's response to the interview question below.\n\n" +
                "Question:\n" + question.getQuestionText() + "\n\n" +
                "Answer:\n" + userAnswer + "\n\n" +
                "Rate on a scale of 1 to 10 for technical correctness, communication clarity, completeness, and grammar.\n\n" +
                "You must respond ONLY with a JSON object of the format:\n" +
                "{\n" +
                "  \"score\": 8,\n" +
                "  \"feedback\": \"Your response is correct, but you could elaborate more on details. Good clarity and grammar.\"\n" +
                "}\n" +
                "Do not include any markdown styling like ```json or any other text before/after the JSON.";

        String aiResponse = aiService.generateContent(prompt);
        int score = 7;
        String feedback = "Standard evaluation completed.";

        try {
            JsonNode root = objectMapper.readTree(aiResponse);
            score = root.path("score").asInt(7);
            feedback = root.path("feedback").asText("Evaluation completed.");
        } catch (Exception e) {
            // ignore
        }

        question.setUserAnswer(userAnswer);
        question.setScore(score);
        question.setFeedback(feedback);

        return interviewQuestionRepository.save(question);
    }

    public InterviewResult completeInterview(UUID interviewId, UUID userId) {
        InterviewResult session = interviewResultRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        if (!session.getUser().getId().equals(userId)) {
            throw new SecurityException("Unauthorized access");
        }

        List<InterviewQuestion> questions = interviewQuestionRepository.findByInterviewResultId(interviewId);
        int totalScore = 0;
        int count = 0;

        for (InterviewQuestion q : questions) {
            if (q.getScore() != null) {
                totalScore += q.getScore();
                count++;
            }
        }

        int avgScore = count > 0 ? (totalScore * 10) / count : 70;
        session.setOverallScore(avgScore);

        String overallFeedback = "Mock interview completed. Average performance score is " + (avgScore/10.0) + "/10. Review individual feedback panels for key tips.";
        session.setEvaluationJson(overallFeedback);

        return interviewResultRepository.save(session);
    }

    public List<InterviewResult> getHistoryForUser(UUID userId) {
        return interviewResultRepository.findByUserIdOrderByConductedAtDesc(userId);
    }
}
