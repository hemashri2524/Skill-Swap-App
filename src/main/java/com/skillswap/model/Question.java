package com.skillswap.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Multiple-choice quiz question belonging to a course.
 */
public class Question {
    private final String prompt;
    private final List<String> options;
    private final int correctIndex;
    private final String explanation;

    public Question(String prompt, List<String> options, int correctIndex, String explanation) {
        if (prompt == null || prompt.trim().isEmpty()) {
            throw new IllegalArgumentException("Question prompt cannot be empty");
        }
        if (options == null || options.size() != 4) {
            throw new IllegalArgumentException("Exactly 4 answer options are required");
        }
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new IllegalArgumentException("Correct index out of range: " + correctIndex);
        }
        this.prompt = prompt.trim();
        this.options = Collections.unmodifiableList(new ArrayList<>(options));
        this.correctIndex = correctIndex;
        this.explanation = explanation == null ? "" : explanation.trim();
    }

    public String getPrompt() {
        return prompt;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    public String getExplanation() {
        return explanation;
    }
}
