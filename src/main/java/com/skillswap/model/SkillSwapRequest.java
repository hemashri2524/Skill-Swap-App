package com.skillswap.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Represents a peer-to-peer skill exchange session proposal between two users.
 */
public class SkillSwapRequest {
    private final String id;
    private final String requesterUsername;
    private final String recipientUsername;
    private final String offeredSkill;
    private final String requestedSkill;
    private final String proposedSchedule;
    private final String message;
    private SwapStatus status;
    private int rating;
    private String feedback;
    private final String createdAt;

    public SkillSwapRequest(String requesterUsername,
                            String recipientUsername,
                            String offeredSkill,
                            String requestedSkill,
                            String proposedSchedule,
                            String message) {
        this(UUID.randomUUID().toString().substring(0, 8),
                requesterUsername,
                recipientUsername,
                offeredSkill,
                requestedSkill,
                proposedSchedule,
                message,
                SwapStatus.PENDING,
                0,
                "",
                Instant.now().toString());
    }

    public SkillSwapRequest(String id,
                            String requesterUsername,
                            String recipientUsername,
                            String offeredSkill,
                            String requestedSkill,
                            String proposedSchedule,
                            String message,
                            SwapStatus status,
                            int rating,
                            String feedback,
                            String createdAt) {
        this.id = id;
        this.requesterUsername = requesterUsername;
        this.recipientUsername = recipientUsername;
        this.offeredSkill = offeredSkill;
        this.requestedSkill = requestedSkill;
        this.proposedSchedule = proposedSchedule == null ? "" : proposedSchedule.trim();
        this.message = message == null ? "" : message.trim();
        this.status = status == null ? SwapStatus.PENDING : status;
        this.rating = rating;
        this.feedback = feedback == null ? "" : feedback.trim();
        this.createdAt = (createdAt == null || createdAt.isEmpty()) ? Instant.now().toString() : createdAt;
    }

    public String getId() {
        return id;
    }

    public String getRequesterUsername() {
        return requesterUsername;
    }

    public String getRecipientUsername() {
        return recipientUsername;
    }

    public String getOfferedSkill() {
        return offeredSkill;
    }

    public String getRequestedSkill() {
        return requestedSkill;
    }

    public String getProposedSchedule() {
        return proposedSchedule;
    }

    public String getMessage() {
        return message;
    }

    public SwapStatus getStatus() {
        return status;
    }

    public void setStatus(SwapStatus status) {
        this.status = status;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback == null ? "" : feedback.trim();
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
