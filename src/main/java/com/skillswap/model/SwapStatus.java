package com.skillswap.model;

/**
 * Status of a peer-to-peer skill swap proposal.
 */
public enum SwapStatus {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    DECLINED("Declined"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String label;

    SwapStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static SwapStatus fromString(String value) {
        if (value == null) {
            return PENDING;
        }
        for (SwapStatus status : values()) {
            if (status.name().equalsIgnoreCase(value.trim())) {
                return status;
            }
        }
        return PENDING;
    }
}
