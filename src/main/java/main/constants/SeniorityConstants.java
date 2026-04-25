package main.constants;

/**
 * Constants for seniority-based calculations in performance reports.
 */
public final class SeniorityConstants {

  // Performance bonuses by seniority
  public static final double JUNIOR_BONUS = 5.0;
  public static final double MID_BONUS = 15.0;
  public static final double SENIOR_BONUS = 30.0;

  // Junior performance calculation multipliers
  public static final double JUNIOR_RESOLVED_MULTIPLIER = 0.5;

  // Mid performance calculation multipliers
  public static final double MID_RESOLVED_MULTIPLIER = 0.5;
  public static final double MID_HIGH_PRIORITY_MULTIPLIER = 0.7;
  public static final double MID_RESOLUTION_TIME_MULTIPLIER = 0.3;

  // Senior performance calculation multipliers
  public static final double SENIOR_RESOLVED_MULTIPLIER = 0.5;
  public static final double SENIOR_HIGH_PRIORITY_MULTIPLIER = 1.0;
  public static final double SENIOR_RESOLUTION_TIME_MULTIPLIER = 0.5;

  private SeniorityConstants() {
    throw new AssertionError("Cannot instantiate constants class");
  }
}
