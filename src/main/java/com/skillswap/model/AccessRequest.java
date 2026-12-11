package com.skillswap.model;

import java.time.Instant;

/**
 * Tracks a learner's request for access to a specific course.
 */
public class AccessRequest {
    private final String learnerUsername;
    private final String courseName;
    private EnrollmentStatus status;
    private final String requestedAt;
    private String reviewedBy;
    private String reviewedAt;

    public AccessRequest(String learnerUsername, String courseName) {
        this(learnerUsername, courseName, EnrollmentStatus.PENDING, Instant.now().toString(), "", "");
    }

    public AccessRequest(String learnerUsername,
                         String courseName,
                         EnrollmentStatus status,
                         String requestedAt,
                         String reviewedBy,
                         String reviewedAt) {
        this.learnerUsername = learnerUsername;
        this.courseName = courseName;
        this.status = status == null ? EnrollmentStatus.PENDING : status;
        this.requestedAt = (requestedAt == null || requestedAt.isEmpty()) ? Instant.now().toString() : requestedAt;
        this.reviewedBy = reviewedBy == null ? "" : reviewedBy;
        this.reviewedAt = reviewedAt == null ? "" : reviewedAt;
    }

    public String getLearnerUsername() {
        return learnerUsername;
    }

    public String getCourseName() {
        return courseName;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status, String reviewedBy) {
        this.status = status;
        this.reviewedBy = reviewedBy == null ? "" : reviewedBy;
        this.reviewedAt = Instant.now().toString();
    }

    public String getRequestedAt() {
        return requestedAt;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public String getReviewedAt() {
        return reviewedAt;
    }
}
