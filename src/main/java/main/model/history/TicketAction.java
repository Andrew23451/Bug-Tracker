package main.model.history;

import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents an action performed on a ticket in the system.
 * Records the type of action, who performed it, when, and any relevant details.
 * This class is designed as a data carrier and should not be extended.
 */
@Getter
@Setter
@NoArgsConstructor
public final class TicketAction {
    private String action;
    private String by;
    private LocalDate timestamp;
    private String from;
    private String to;
    private String milestone;
    private String developer;

    /**
     * Constructs a new TicketAction with all fields.
     *
     * @param actionType the type of action performed
     * @param performedBy who performed the action
     * @param actionTimestamp when the action was performed
     * @param fromState the previous state (for state transitions)
     * @param toState the new state (for state transitions)
     * @param milestoneName the milestone involved (if any)
     * @param developerName the developer involved (if any)
     */
    public TicketAction(final String actionType,
                        final String performedBy,
                        final LocalDate actionTimestamp,
                        final String fromState,
                        final String toState,
                        final String milestoneName,
                        final String developerName) {
        this.action = actionType;
        this.by = performedBy;
        this.timestamp = actionTimestamp;
        this.from = fromState;
        this.to = toState;
        this.milestone = milestoneName;
        this.developer = developerName;
    }

    /**
     * Creates an ASSIGNED ticket action.
     *
     * @param performedBy who performed the assignment
     * @param actionTimestamp when the assignment occurred
     * @return a new TicketAction representing an assignment
     */
    public static TicketAction createAssigned(final String performedBy,
                                              final LocalDate actionTimestamp) {
        return new TicketAction("ASSIGNED", performedBy, actionTimestamp,
            null, null, null, null);
    }

    /**
     * Creates a DE-ASSIGNED ticket action.
     *
     * @param performedBy who performed the de-assignment
     * @param actionTimestamp when the de-assignment occurred
     * @return a new TicketAction representing a de-assignment
     */
    public static TicketAction createDeAssigned(final String performedBy,
                                                final LocalDate actionTimestamp) {
        return new TicketAction("DE-ASSIGNED", performedBy, actionTimestamp,
            null, null, null, null);
    }

    /**
     * Creates a STATUS_CHANGED ticket action.
     *
     * @param performedBy who performed the status change
     * @param actionTimestamp when the status change occurred
     * @param fromState the previous status
     * @param toState the new status
     * @return a new TicketAction representing a status change
     */
    public static TicketAction createStatusChanged(final String performedBy,
                                                   final LocalDate actionTimestamp,
                                                   final String fromState,
                                                   final String toState) {
        return new TicketAction("STATUS_CHANGED", performedBy, actionTimestamp,
            fromState, toState, null, null);
    }

    /**
     * Creates an ADDED_TO_MILESTONE ticket action.
     *
     * @param performedBy who added the ticket to the milestone
     * @param actionTimestamp when the addition occurred
     * @param milestoneName the name of the milestone
     * @return a new TicketAction representing addition to a milestone
     */
    public static TicketAction createAddedToMilestone(final String performedBy,
                                                      final LocalDate actionTimestamp,
                                                      final String milestoneName) {
        return new TicketAction("ADDED_TO_MILESTONE", performedBy, actionTimestamp,
            null, null, milestoneName, null);
    }

    /**
     * Creates a REMOVED_FROM_DEV ticket action.
     *
     * @param developerName the developer from whom the ticket was removed
     * @param actionTimestamp when the removal occurred
     * @return a new TicketAction representing removal from a developer
     */
    public static TicketAction createRemovedFromDev(final String developerName,
                                                    final LocalDate actionTimestamp) {
        return new TicketAction("REMOVED_FROM_DEV", "system", actionTimestamp,
            null, null, null, developerName);
    }
}
