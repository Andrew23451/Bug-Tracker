package main.service;

import main.model.enums.TicketStatus;
import main.model.history.TicketAction;
import main.model.ticket.Ticket;

import java.time.LocalDate;

/**
 * Utility class for logging ticket history actions.
 * Provides static methods to record various ticket lifecycle events.
 * This class cannot be instantiated.
 */
public final class TicketHistoryService {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private TicketHistoryService() {
        throw new UnsupportedOperationException("Utility class should not be instantiated");
    }

    /**
     * Logs when a ticket is added to a milestone.
     *
     * @param ticketParam the ticket being modified
     * @param milestoneNameParam the name of the milestone
     * @param managerUsernameParam the manager performing the action
     * @param timestampParam when the action occurred
     */
    public static void logAddedToMilestone(final Ticket ticketParam,
                                           final String milestoneNameParam,
                                           final String managerUsernameParam,
                                           final LocalDate timestampParam) {
        TicketAction ticketAction = TicketAction.createAddedToMilestone(managerUsernameParam,
            timestampParam, milestoneNameParam);
        ticketParam.addAction(ticketAction);
    }

    /**
     * Logs when a ticket is assigned to a developer.
     *
     * @param ticketParam the ticket being assigned
     * @param developerUsernameParam the developer receiving the assignment
     * @param timestampParam when the assignment occurred
     */
    public static void logAssigned(final Ticket ticketParam,
                                   final String developerUsernameParam,
                                   final LocalDate timestampParam) {
        ticketParam.addAction(TicketAction.createAssigned(developerUsernameParam,
            timestampParam));
        logStatusChange(ticketParam, TicketStatus.OPEN, TicketStatus.IN_PROGRESS,
            developerUsernameParam, timestampParam);
    }

    /**
     * Logs when a ticket is de-assigned from a developer.
     *
     * @param ticketParam the ticket being de-assigned
     * @param developerUsernameParam the developer being de-assigned
     * @param timestampParam when the de-assignment occurred
     */
    public static void logDeAssigned(final Ticket ticketParam,
                                     final String developerUsernameParam,
                                     final LocalDate timestampParam) {
        ticketParam.addAction(TicketAction.createDeAssigned(developerUsernameParam,
            timestampParam));
        logStatusChange(ticketParam, TicketStatus.IN_PROGRESS, TicketStatus.OPEN,
            developerUsernameParam, timestampParam);
    }

    /**
     * Logs when a ticket's status changes.
     *
     * @param ticketParam the ticket whose status is changing
     * @param fromParam the previous status
     * @param toParam the new status
     * @param developerUsernameParam the developer performing the change
     * @param timestampParam when the change occurred
     */
    public static void logStatusChange(final Ticket ticketParam,
                                       final TicketStatus fromParam,
                                       final TicketStatus toParam,
                                       final String developerUsernameParam,
                                       final LocalDate timestampParam) {
        TicketAction action = TicketAction.createStatusChanged(developerUsernameParam,
            timestampParam, fromParam.toString(), toParam.toString());
        ticketParam.addAction(action);
    }
}
