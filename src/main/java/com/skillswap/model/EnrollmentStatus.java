package com.skillswap.model;

/**
 * Lifecycle state for a learner's course access request.
 */
public enum EnrollmentStatus {
    PENDING("Pending Approval"),
    APPROVED("Enrolled"),
    REJECTED("Rejected");

    private final String label;

    EnrollmentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static EnrollmentStatus fromString(String value) {
        if (value == null) {
            return PENDING;
        }
        for (EnrollmentStatus status : values()) {
            if (status.name().equalsIgnoreCase(value.trim())) {
                return status;
            }
        }
        return PENDING;
    }
}
