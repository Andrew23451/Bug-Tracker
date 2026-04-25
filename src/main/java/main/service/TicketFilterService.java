package main.service;

import main.model.history.TicketAction;
import main.model.ticket.Ticket;
import main.model.user.User;
import main.repository.MilestoneRepository;
import main.repository.TicketRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for filtering tickets based on user roles and permissions.
 * Provides static methods for retrieving tickets visible to different user types.
 * This class cannot be instantiated.
 */
public final class TicketFilterService {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private TicketFilterService() {
        throw new UnsupportedOperationException("Utility class should not be instantiated");
    }

    /**
     * Gets tickets visible to a user for history viewing.
     *
     * @param userParam the user requesting history
     * @param ticketRepositoryParam the ticket repository
     * @param milestoneRepositoryParam the milestone repository
     * @return list of tickets visible to the user
     */
    public static List<Ticket> getTicketsForHistory(final User userParam,
                                                    final TicketRepository ticketRepositoryParam,
                                                    final MilestoneRepository
                                                        milestoneRepositoryParam) {
        if ("DEVELOPER".equals(userParam.getRole())) {
            return getDeveloperTickets(userParam.getUsername(), ticketRepositoryParam);
        } else if ("MANAGER".equals(userParam.getRole())) {
            return getManagerTickets(userParam.getUsername(),
                ticketRepositoryParam, milestoneRepositoryParam);
        }
        return List.of();
    }

    private static List<Ticket> getDeveloperTickets(final String username,
                                                    final TicketRepository ticketRepository) {
        return ticketRepository.getTickets().stream()
            .filter(ticket ->
                username.equals(ticket.getAssignedTo())
                    || wasAssignedTo(ticket, username)
                    || hasDeAssignedAction(ticket, username)
            )
            .collect(Collectors.toList());
    }

    private static List<Ticket> getManagerTickets(final String managerUsername,
                                                  final TicketRepository ticketRepository,
                                                  final MilestoneRepository milestoneRepository) {
        List<Integer> managerMilestoneTicketIds = milestoneRepository.getMilestones().stream()
            .filter(m -> managerUsername.equals(m.getCreatedBy()))
            .flatMap(m -> m.getTickets().stream())
            .collect(Collectors.toList());

        return ticketRepository.getTickets().stream()
            .filter(ticket -> managerMilestoneTicketIds.contains(ticket.getId()))
            .collect(Collectors.toList());
    }

    private static boolean wasAssignedTo(final Ticket ticket, final String username) {
        if (ticket.getHistory() == null) {
            return false;
        }

        return ticket.getHistory().stream()
            .anyMatch(action -> "ASSIGNED".equals(action.getAction())
                && username.equals(action.getBy()));
    }

    private static boolean hasDeAssignedAction(final Ticket ticket, final String username) {
        if (ticket.getHistory() == null) {
            return false;
        }

        return ticket.getHistory().stream()
            .anyMatch(action -> "DE-ASSIGNED".equals(action.getAction())
                && username.equals(action.getBy()));
    }

    /**
     * Filters ticket actions to show only those relevant to a specific developer.
     *
     * @param ticketParam the ticket to filter actions for
     * @param usernameParam the developer username
     * @return list of filtered ticket actions
     */
    public static List<TicketAction> filterActionsForDeveloper(final Ticket ticketParam,
                                                               final String usernameParam) {
        List<TicketAction> allActions = ticketParam.getHistory();
        if (allActions == null) {
            return List.of();
        }

        int lastDeAssignedIndex = -1;
        for (int i = allActions.size() - 1; i >= 0; i--) {
            TicketAction action = allActions.get(i);
            if ("DE-ASSIGNED".equals(action.getAction())
                && usernameParam.equals(action.getBy())) {
                lastDeAssignedIndex = i;
                break;
            }
        }

        if (lastDeAssignedIndex != -1) {
            return allActions.subList(0, lastDeAssignedIndex + 1);
        }

        return allActions;
    }
}
