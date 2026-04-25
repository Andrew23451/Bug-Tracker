package main.service;

import java.util.HashMap;
import java.util.Map;

public final class PerformanceScoreRegistry {
    private static PerformanceScoreRegistry instance;
    private final Map<String, Double> scores = new HashMap<>();

    private PerformanceScoreRegistry() { }

    public static PerformanceScoreRegistry getInstance() {
        if (instance == null) {
            instance = new PerformanceScoreRegistry();
        }
        return instance;
    }

    /**
     * Updates the performance score for a user.
     */
    public void updateScore(final String username, final double score) {
        scores.put(username, score);
    }

    /**
     * Retrieves the performance score for a user.
     */
    public double getScore(final String username) {
        return scores.getOrDefault(username, 0.0);
    }

    /**
     * Clears all performance scores.
     */
    public void clear() {
        scores.clear();
    }
}
