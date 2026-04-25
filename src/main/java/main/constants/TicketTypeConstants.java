package main.constants;

/**
 * Constants specific to ticket type calculations.
 * Contains maximum values and multipliers for different ticket types.
 */
public final class TicketTypeConstants {

  // Risk calculation max values
  public static final double BUG_RISK_MAX_VALUE = 12.0;
  public static final double FEATURE_REQUEST_RISK_MAX_VALUE = 20.0;
  public static final double UI_FEEDBACK_RISK_MAX_VALUE = 100.0;
  public static final double DEFAULT_RISK_MAX_VALUE = 100.0;

  // Impact calculation max values
  public static final double BUG_IMPACT_MAX_VALUE = 48.0;
  public static final double DEFAULT_IMPACT_MAX_VALUE = 100.0;

  // Efficiency calculation max values
  public static final double BUG_EFFICIENCY_MAX_VALUE = 70.0;
  public static final double FEATURE_REQUEST_EFFICIENCY_MAX_VALUE = 20.0;
  public static final double UI_FEEDBACK_EFFICIENCY_MAX_VALUE = 20.0;
  public static final double DEFAULT_EFFICIENCY_MAX_VALUE = 100.0;

  // Ticket type counting
  public static final double TICKET_TYPE_COUNT = 3.0;

  private TicketTypeConstants() {
    throw new AssertionError("Cannot instantiate constants class");
  }
}
