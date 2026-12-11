package com.skillswap.model;

import java.time.Instant;

/**
 * Stores the result of a completed course quiz attempt.
 */
public class QuizAttempt {
    private final String username;
    private final String courseName;
    private final int score;
    private final int totalQuestions;
    private final boolean passed;
    private final long durationSeconds;
    private final String completedAt;

    public QuizAttempt(String username, String courseName, int score, int totalQuestions, long durationSeconds) {
        this(username,
                courseName,
                score,
                totalQuestions,
                totalQuestions > 0 && ((score * 100.0) / totalQuestions) >= 70.0,
                durationSeconds,
                Instant.now().toString());
    }

    public QuizAttempt(String username,
                       String courseName,
                       int score,
                       int totalQuestions,
                       boolean passed,
                       long durationSeconds,
                       String completedAt) {
        this.username = username;
        this.courseName = courseName;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.passed = passed;
        this.durationSeconds = durationSeconds;
        this.completedAt = (completedAt == null || completedAt.isEmpty()) ? Instant.now().toString() : completedAt;
    }

    public String getUsername() {
        return username;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getScore() {
        return score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public double getPercentage() {
        if (totalQuestions == 0) {
            return 0.0;
        }
        return (score * 100.0) / totalQuestions;
    }

    public boolean isPassed() {
        return passed;
    }

    public long getDurationSeconds() {
        return durationSeconds;
    }

    public String getCompletedAt() {
        return completedAt;
    }
}
