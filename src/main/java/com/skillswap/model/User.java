package com.skillswap.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a registered user on the Skill Swap platform.
 */
public class User {
    private final String username;
    private String passwordHash;
    private String passwordSalt;
    private String email;
    private Role role;
    private String fullName;
    private String bio;
    private final Set<String> skillsOffered;
    private final Set<String> skillsWanted;
    private final String createdAt;

    public User(String username, String passwordHash, String passwordSalt, String email, Role role) {
        this(username, passwordHash, passwordSalt, email, role, username, "",
                Collections.emptyList(), Collections.emptyList(), Instant.now().toString());
    }

    public User(String username,
                String passwordHash,
                String passwordSalt,
                String email,
                Role role,
                String fullName,
                String bio,
                List<String> skillsOffered,
                List<String> skillsWanted,
                String createdAt) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
        this.email = email;
        this.role = role;
        this.fullName = (fullName == null || fullName.trim().isEmpty()) ? username : fullName.trim();
        this.bio = bio == null ? "" : bio.trim();
        this.skillsOffered = new LinkedHashSet<>();
        this.skillsWanted = new LinkedHashSet<>();
        setSkillsOffered(skillsOffered);
        setSkillsWanted(skillsWanted);
        this.createdAt = (createdAt == null || createdAt.isEmpty()) ? Instant.now().toString() : createdAt;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getPasswordSalt() {
        return passwordSalt;
    }

    public void setPasswordCredentials(String passwordHash, String passwordSalt) {
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio == null ? "" : bio.trim();
    }

    public List<String> getSkillsOffered() {
        return new ArrayList<>(skillsOffered);
    }

    public void setSkillsOffered(List<String> skills) {
        skillsOffered.clear();
        if (skills != null) {
            for (String skill : skills) {
                if (skill != null && !skill.trim().isEmpty()) {
                    skillsOffered.add(skill.trim());
                }
            }
        }
    }

    public List<String> getSkillsWanted() {
        return new ArrayList<>(skillsWanted);
    }

    public void setSkillsWanted(List<String> skills) {
        skillsWanted.clear();
        if (skills != null) {
            for (String skill : skills) {
                if (skill != null && !skill.trim().isEmpty()) {
                    skillsWanted.add(skill.trim());
                }
            }
        }
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
