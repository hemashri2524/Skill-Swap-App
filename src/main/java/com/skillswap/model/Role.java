package com.skillswap.model;

/**
 * User roles supported by the Skill Swap platform.
 */
public enum Role {
    LEARNER("Learner"),
    MENTOR("Mentor"),
    ADMIN("Admin");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Role fromString(String value) {
        if (value == null) {
            return LEARNER;
        }
        String normalized = value.trim().toUpperCase();
        for (Role role : values()) {
            if (role.name().equals(normalized) || role.displayName.equalsIgnoreCase(value.trim())) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + value);
    }
}
