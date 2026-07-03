package com.platform.interviewprep.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "interview_questions")
public class InterviewQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interview_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private InterviewResult interviewResult;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(length = 50)
    private String category;

    @Column(name = "user_answer", columnDefinition = "TEXT")
    private String userAnswer;

    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;

    @Column(name = "score")
    private Integer score;

    public InterviewQuestion() {}

    public InterviewQuestion(UUID id, InterviewResult interviewResult, String questionText, String category, String userAnswer, String feedback, Integer score) {
        this.id = id;
        this.interviewResult = interviewResult;
        this.questionText = questionText;
        this.category = category;
        this.userAnswer = userAnswer;
        this.feedback = feedback;
        this.score = score;
    }

    public static InterviewQuestionBuilder builder() {
        return new InterviewQuestionBuilder();
    }

    public static class InterviewQuestionBuilder {
        private UUID id;
        private InterviewResult interviewResult;
        private String questionText;
        private String category;
        private String userAnswer;
        private String feedback;
        private Integer score;

        public InterviewQuestionBuilder id(UUID id) { this.id = id; return this; }
        public InterviewQuestionBuilder interviewResult(InterviewResult interviewResult) { this.interviewResult = interviewResult; return this; }
        public InterviewQuestionBuilder questionText(String questionText) { this.questionText = questionText; return this; }
        public InterviewQuestionBuilder category(String category) { this.category = category; return this; }
        public InterviewQuestionBuilder userAnswer(String userAnswer) { this.userAnswer = userAnswer; return this; }
        public InterviewQuestionBuilder feedback(String feedback) { this.feedback = feedback; return this; }
        public InterviewQuestionBuilder score(Integer score) { this.score = score; return this; }
        public InterviewQuestion build() {
            return new InterviewQuestion(id, interviewResult, questionText, category, userAnswer, feedback, score);
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public InterviewResult getInterviewResult() { return interviewResult; }
    public void setInterviewResult(InterviewResult interviewResult) { this.interviewResult = interviewResult; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getUserAnswer() { return userAnswer; }
    public void setUserAnswer(String userAnswer) { this.userAnswer = userAnswer; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
}
