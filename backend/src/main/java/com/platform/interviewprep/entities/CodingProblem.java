package com.platform.interviewprep.entities;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "coding_problems")
public class CodingProblem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 20)
    private String difficulty;

    @Column(length = 50)
    private String category;

    @Column(name = "starter_code", columnDefinition = "TEXT")
    private String starterCode;

    @Column(name = "starter_code_python", columnDefinition = "TEXT")
    private String starterCodePython;

    @Column(name = "starter_code_cpp", columnDefinition = "TEXT")
    private String starterCodeCpp;

    @Column(name = "starter_code_js", columnDefinition = "TEXT")
    private String starterCodeJs;

    @Column(name = "sample_input", columnDefinition = "TEXT")
    private String sampleInput;

    @Column(name = "sample_output", columnDefinition = "TEXT")
    private String sampleOutput;

    @Column(name = "hidden_input", columnDefinition = "TEXT")
    private String hiddenInput;

    @Column(name = "hidden_output", columnDefinition = "TEXT")
    private String hiddenOutput;

    public CodingProblem() {}

    public CodingProblem(UUID id, String title, String description, String difficulty, String category, String starterCode,
                         String starterCodePython, String starterCodeCpp, String starterCodeJs,
                         String sampleInput, String sampleOutput, String hiddenInput, String hiddenOutput) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.category = category;
        this.starterCode = starterCode;
        this.starterCodePython = starterCodePython;
        this.starterCodeCpp = starterCodeCpp;
        this.starterCodeJs = starterCodeJs;
        this.sampleInput = sampleInput;
        this.sampleOutput = sampleOutput;
        this.hiddenInput = hiddenInput;
        this.hiddenOutput = hiddenOutput;
    }

    public static CodingProblemBuilder builder() {
        return new CodingProblemBuilder();
    }

    public static class CodingProblemBuilder {
        private UUID id;
        private String title;
        private String description;
        private String difficulty;
        private String category;
        private String starterCode;
        private String starterCodePython;
        private String starterCodeCpp;
        private String starterCodeJs;
        private String sampleInput;
        private String sampleOutput;
        private String hiddenInput;
        private String hiddenOutput;

        public CodingProblemBuilder id(UUID id) { this.id = id; return this; }
        public CodingProblemBuilder title(String title) { this.title = title; return this; }
        public CodingProblemBuilder description(String description) { this.description = description; return this; }
        public CodingProblemBuilder difficulty(String difficulty) { this.difficulty = difficulty; return this; }
        public CodingProblemBuilder category(String category) { this.category = category; return this; }
        public CodingProblemBuilder starterCode(String starterCode) { this.starterCode = starterCode; return this; }
        public CodingProblemBuilder starterCodePython(String starterCodePython) { this.starterCodePython = starterCodePython; return this; }
        public CodingProblemBuilder starterCodeCpp(String starterCodeCpp) { this.starterCodeCpp = starterCodeCpp; return this; }
        public CodingProblemBuilder starterCodeJs(String starterCodeJs) { this.starterCodeJs = starterCodeJs; return this; }
        public CodingProblemBuilder sampleInput(String sampleInput) { this.sampleInput = sampleInput; return this; }
        public CodingProblemBuilder sampleOutput(String sampleOutput) { this.sampleOutput = sampleOutput; return this; }
        public CodingProblemBuilder hiddenInput(String hiddenInput) { this.hiddenInput = hiddenInput; return this; }
        public CodingProblemBuilder hiddenOutput(String hiddenOutput) { this.hiddenOutput = hiddenOutput; return this; }

        public CodingProblem build() {
            return new CodingProblem(id, title, description, difficulty, category, starterCode,
                    starterCodePython, starterCodeCpp, starterCodeJs,
                    sampleInput, sampleOutput, hiddenInput, hiddenOutput);
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getStarterCode() { return starterCode; }
    public void setStarterCode(String starterCode) { this.starterCode = starterCode; }
    public String getStarterCodePython() { return starterCodePython; }
    public void setStarterCodePython(String starterCodePython) { this.starterCodePython = starterCodePython; }
    public String getStarterCodeCpp() { return starterCodeCpp; }
    public void setStarterCodeCpp(String starterCodeCpp) { this.starterCodeCpp = starterCodeCpp; }
    public String getStarterCodeJs() { return starterCodeJs; }
    public void setStarterCodeJs(String starterCodeJs) { this.starterCodeJs = starterCodeJs; }

    public String getSampleInput() { return sampleInput; }
    public void setSampleInput(String sampleInput) { this.sampleInput = sampleInput; }
    public String getSampleOutput() { return sampleOutput; }
    public void setSampleOutput(String sampleOutput) { this.sampleOutput = sampleOutput; }
    public String getHiddenInput() { return hiddenInput; }
    public void setHiddenInput(String hiddenInput) { this.hiddenInput = hiddenInput; }
    public String getHiddenOutput() { return hiddenOutput; }
    public void setHiddenOutput(String hiddenOutput) { this.hiddenOutput = hiddenOutput; }
}
