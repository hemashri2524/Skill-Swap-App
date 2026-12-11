package com.skillswap.service;

import com.skillswap.model.User;
import java.util.Collections;
import java.util.List;

/**
 * Represents a compatibility match between the active user and a peer for skill swapping.
 */
public final class PeerMatch {
    private final User partner;
    private final List<String> theyOfferYouWant;
    private final List<String> youOfferTheyWant;
    private final int matchScore;
    private final double averageRating;
    private final int completedSwaps;

    public PeerMatch(User partner,
                     List<String> theyOfferYouWant,
                     List<String> youOfferTheyWant,
                     int matchScore,
                     double averageRating,
                     int completedSwaps) {
        this.partner = partner;
        this.theyOfferYouWant = Collections.unmodifiableList(theyOfferYouWant);
        this.youOfferTheyWant = Collections.unmodifiableList(youOfferTheyWant);
        this.matchScore = matchScore;
        this.averageRating = averageRating;
        this.completedSwaps = completedSwaps;
    }

    public User getPartner() {
        return partner;
    }

    public List<String> getTheyOfferYouWant() {
        return theyOfferYouWant;
    }

    public List<String> getYouOfferTheyWant() {
        return youOfferTheyWant;
    }

    public int getMatchScore() {
        return matchScore;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public int getCompletedSwaps() {
        return completedSwaps;
    }

    public boolean isMutualMatch() {
        return !theyOfferYouWant.isEmpty() && !youOfferTheyWant.isEmpty();
    }
}
