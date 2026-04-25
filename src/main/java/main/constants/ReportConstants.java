package main.constants;

/**
 * Centralized constants for all report-related calculations.
 * Contains thresholds, multipliers, and default values used across reports.
 */
public final class ReportConstants {

  // Maximum scores
  public static final double MAX_RISK_SCORE = 100.0;
  public static final double MAX_IMPACT_SCORE = 100.0;
  public static final double MAX_EFFICIENCY_SCORE = 100.0;

  // Calculation multipliers
  public static final double PERCENTAGE_MULTIPLIER = 100.0;
  public static final double ROUNDING_FACTOR = 100.0;
  public static final double DAYS_OFFSET = 1.0;

  // Default values
  public static final double DEFAULT_AVERAGE = 0.0;
  public static final double DEFAULT_MIN_SCORE = 0.0;
  public static final double DEFAULT_PERFORMANCE_SCORE = 0.0;
  public static final double DEFAULT_RESOLUTION_TIME = 0.0;
  public static final double DEFAULT_BONUS = 0.0;

  // Risk qualification thresholds
  public static final double NEGLIGIBLE_THRESHOLD = 24.0;
  public static final double MODERATE_THRESHOLD = 49.0;
  public static final double SIGNIFICANT_THRESHOLD = 74.0;

  // Stability thresholds
  public static final double IMPACT_STABILITY_THRESHOLD = 50.0;

  // Private constructor to prevent instantiation
  private ReportConstants() {
    throw new AssertionError("Cannot instantiate constants class");
  }
}
