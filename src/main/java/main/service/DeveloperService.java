package main.service;

import main.model.enums.BussinesPriority;
import main.model.enums.ExpertiseArea;
import main.model.enums.Seniority;

import java.util.EnumSet;
import java.util.Set;

/**
 * Utility class for developer-related business logic.
 * Provides static methods for determining allowed expertise areas
 * and business priorities based on seniority levels.
 * This class cannot be instantiated.
 */
public final class DeveloperService {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private DeveloperService() {
        throw new UnsupportedOperationException("Utility class should not be instantiated");
    }

    /**
     * Gets the set of expertise areas allowed for a given expertise area.
     *
     * @param areaParam the expertise area to check
     * @return set of allowed expertise areas
     */
    public static Set<String> allowedExpertise(final ExpertiseArea areaParam) {
        switch (areaParam) {
            case FRONTEND:
                return Set.of("FRONTEND", "DESIGN");
            case BACKEND:
                return Set.of("BACKEND", "DB");
            case FULLSTACK:
                return Set.of("FRONTEND", "BACKEND", "DEVOPS", "DESIGN", "DB");
            case DEVOPS:
                return Set.of("DEVOPS");
            case DESIGN:
                return Set.of("DESIGN", "FRONTEND");
            case DB:
                return Set.of("DB");
            default:
                return Set.of();
        }
    }

    /**
     * Gets the set of business priorities allowed for a given seniority level.
     *
     * @param levelParam the seniority level to check
     * @return set of allowed business priorities
     */
    public static Set<BussinesPriority> allowedProperties(final Seniority levelParam) {
        switch (levelParam) {
            case JUNIOR:
                return EnumSet.of(BussinesPriority.LOW, BussinesPriority.MEDIUM);
            case MID:
                return EnumSet.of(BussinesPriority.LOW, BussinesPriority.MEDIUM,
                    BussinesPriority.HIGH);
            case SENIOR:
                return EnumSet.of(BussinesPriority.LOW, BussinesPriority.MEDIUM,
                    BussinesPriority.HIGH, BussinesPriority.CRITICAL);
            default:
                return EnumSet.noneOf(BussinesPriority.class);
        }
    }
}
