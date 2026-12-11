package com.skillswap.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a skill course with metadata and quiz questions.
 */
public class Course {
    private final String name;
    private String category;
    private String level;
    private String description;
    private final List<Question> questions;

    public Course(String name, String category, String level, String description) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Course name cannot be empty");
        }
        this.name = name.trim();
        this.category = (category == null || category.trim().isEmpty()) ? "General" : category.trim();
        this.level = (level == null || level.trim().isEmpty()) ? "Beginner" : level.trim();
        this.description = description == null ? "" : description.trim();
        this.questions = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category != null && !category.trim().isEmpty()) {
            this.category = category.trim();
        }
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        if (level != null && !level.trim().isEmpty()) {
            this.level = level.trim();
        }
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public void addQuestion(Question question) {
        if (question != null) {
            questions.add(question);
        }
    }

    public List<Question> getQuestions() {
        return Collections.unmodifiableList(questions);
    }
}
