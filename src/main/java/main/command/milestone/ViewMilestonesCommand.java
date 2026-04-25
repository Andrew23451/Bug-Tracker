package main.command.milestone;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.fileio.input.CommandInput;
import main.model.milestone.Milestone;
import main.model.ticket.Ticket;
import main.model.user.User;
import main.repository.MilestoneRepository;
import main.repository.TicketRepository;
import main.repository.UserRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public final class ViewMilestonesCommand implements Command {
    private final CommandInput commandInput;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final MilestoneRepository milestoneRepository;

    private static final double ROUNDING_FACTOR = 100.0;

    public ViewMilestonesCommand(final CommandInput commandInput,
                                 final UserRepository userRepository,
                                 final TicketRepository ticketRepository,
                                 final MilestoneRepository milestoneRepository) {
        this.commandInput = commandInput;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.milestoneRepository = milestoneRepository;
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = mapper.createObjectNode();
        String username = commandInput.getUsername();
        LocalDate currentDate = LocalDate.parse(commandInput.getTimestamp());

        root.put("command", "viewMilestones");
        root.put("username", username);
        root.put("timestamp", currentDate.toString());

        if (!userRepository.exists(username)) {
            root.put("error", "User " + username + " does not exist.");
            return root;
        }

        User user = userRepository.get(username);
        List<Milestone> visibleMilestones = getVisibleMilestones(user, username);
        ArrayNode milestonesNode = createMilestonesNode(mapper, visibleMilestones, currentDate);

        root.set("milestones", milestonesNode);
        return root;
    }

    private List<Milestone> getVisibleMilestones(final User user, final String username) {
        return milestoneRepository.getMilestones().stream()
            .filter(m -> {
                if ("MANAGER".equals(user.getRole())) {
                    return username.equals(m.getCreatedBy());
                } else if ("DEVELOPER".equals(user.getRole())) {
                    return m.getAssignedDevs().contains(username);
                }
                return false;
            })
            .sorted(Comparator.comparing(Milestone::getDueDate)
                .thenComparing(Milestone::getName))
            .collect(Collectors.toList());
    }

    private ArrayNode createMilestonesNode(final ObjectMapper mapper,
                                           final List<Milestone> milestones,
                                           final LocalDate currentDate) {
        ArrayNode milestonesNode = mapper.createArrayNode();

        for (Milestone milestone : milestones) {
            ObjectNode milestoneNode = createMilestoneNode(mapper, milestone, currentDate);
            milestonesNode.add(milestoneNode);
        }

        return milestonesNode;
    }

    private ObjectNode createMilestoneNode(final ObjectMapper mapper,
                                           final Milestone milestone,
                                           final LocalDate currentDate) {
        List<Ticket> milestoneTickets = getMilestoneTickets(milestone);
        List<Ticket> openTickets = filterOpenTickets(milestoneTickets);
        List<Ticket> closedTickets = filterClosedTickets(milestoneTickets);
        boolean allClosed = areAllTicketsClosed(milestoneTickets);

        LocalDate referenceDate = getReferenceDate(milestoneTickets, allClosed, currentDate);
        DueDateInfo dueDateInfo = calculateDueDateInfo(referenceDate, milestone.getDueDate(),
            allClosed, currentDate);
        double completion = calculateCompletion(milestoneTickets, closedTickets);

        ObjectNode milestoneNode = mapper.createObjectNode();
        milestoneNode.put("name", milestone.getName());
        milestoneNode.set("blockingFor", createBlockingNode(mapper, milestone));
        milestoneNode.put("dueDate", milestone.getDueDate().toString());
        milestoneNode.put("createdAt", milestone.getCreatedAt().toString());
        milestoneNode.set("tickets", createTicketsNode(mapper, milestone));
        milestoneNode.set("assignedDevs", createAssignedDevsNode(mapper, milestone));
        milestoneNode.put("createdBy", milestone.getCreatedBy());
        milestoneNode.put("status", openTickets.isEmpty() ? "COMPLETED" : "ACTIVE");
        milestoneNode.put("isBlocked", milestone.isBlocked());
        milestoneNode.put("daysUntilDue", dueDateInfo.getDaysUntilDue());
        milestoneNode.put("overdueBy", dueDateInfo.getOverdueBy());
        milestoneNode.set("openTickets", createOpenTicketsNode(mapper, openTickets));
        milestoneNode.set("closedTickets", createClosedTicketsNode(mapper, closedTickets));
        milestoneNode.put("completionPercentage",
            Math.round(completion * ROUNDING_FACTOR) / ROUNDING_FACTOR);
        milestoneNode.set("repartition",
            createRepartitionNode(mapper, milestone, milestoneTickets));

        return milestoneNode;
    }

    private List<Ticket> getMilestoneTickets(final Milestone milestone) {
        return milestone.getTickets().stream()
            .map(ticketRepository::findById)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    private List<Ticket> filterOpenTickets(final List<Ticket> tickets) {
        return tickets.stream()
            .filter(t -> !"CLOSED".equals(t.getStatus().toString()))
            .collect(Collectors.toList());
    }

    private List<Ticket> filterClosedTickets(final List<Ticket> tickets) {
        return tickets.stream()
            .filter(t -> "CLOSED".equals(t.getStatus().toString()))
            .collect(Collectors.toList());
    }

    private boolean areAllTicketsClosed(final List<Ticket> tickets) {
        return tickets.stream()
            .allMatch(ticket -> "CLOSED".equals(ticket.getStatus().toString()));
    }

    private LocalDate getReferenceDate(final List<Ticket> tickets,
                                       final boolean allClosed,
                                       final LocalDate currentDate) {
        if (allClosed) {
            return tickets.stream()
                .filter(ticket -> "CLOSED".equals(ticket.getStatus().toString()))
                .map(Ticket::getSolvedAt)
                .filter(date -> date != null)
                .max(LocalDate::compareTo)
                .orElse(currentDate);
        } else {
            return currentDate;
        }
    }

    private DueDateInfo calculateDueDateInfo(final LocalDate referenceDate,
                                             final LocalDate dueDate,
                                             final boolean allClosed,
                                             final LocalDate currentDate) {
        int daysUntilDue = 0;
        int overdueBy = 0;

        if (allClosed) {
            if (referenceDate.isBefore(dueDate)) {
                daysUntilDue = (int) ChronoUnit.DAYS.between(referenceDate, dueDate) + 1;
                overdueBy = 0;
            } else if (referenceDate.isAfter(dueDate)) {
                daysUntilDue = 0;
                overdueBy = (int) ChronoUnit.DAYS.between(dueDate, referenceDate) + 1;
            } else {
                daysUntilDue = 0;
                overdueBy = 0;
            }
        } else {
            if (currentDate.isAfter(dueDate)) {
                overdueBy = (int) ChronoUnit.DAYS.between(dueDate, currentDate) + 1;
                daysUntilDue = 0;
            } else if (currentDate.isBefore(dueDate)) {
                daysUntilDue = (int) ChronoUnit.DAYS.between(currentDate, dueDate) + 1;
                overdueBy = 0;
            } else {
                daysUntilDue = 0;
                overdueBy = 0;
            }
        }

        return new DueDateInfo(daysUntilDue, overdueBy);
    }

    private double calculateCompletion(final List<Ticket> allTickets,
                                       final List<Ticket> closedTickets) {
        return allTickets.isEmpty() ? 0.0
            : (double) closedTickets.size() / allTickets.size();
    }

    private ArrayNode createBlockingNode(final ObjectMapper mapper, final Milestone milestone) {
        ArrayNode blockingNode = mapper.createArrayNode();
        milestone.getBlockingFor().forEach(blockingNode::add);
        return blockingNode;
    }

    private ArrayNode createTicketsNode(final ObjectMapper mapper, final Milestone milestone) {
        ArrayNode ticketsNode = mapper.createArrayNode();
        milestone.getTickets().stream()
            .sorted()
            .forEach(ticketsNode::add);
        return ticketsNode;
    }

    private ArrayNode createAssignedDevsNode(final ObjectMapper mapper, final Milestone milestone) {
        ArrayNode assignedDevsNode = mapper.createArrayNode();
        milestone.getAssignedDevs().forEach(assignedDevsNode::add);
        return assignedDevsNode;
    }

    private ArrayNode createOpenTicketsNode(final ObjectMapper mapper,
                                            final List<Ticket> openTickets) {
        ArrayNode openTicketsNode = mapper.createArrayNode();
        openTickets.stream()
            .map(Ticket::getId)
            .sorted()
            .forEach(openTicketsNode::add);
        return openTicketsNode;
    }

    private ArrayNode createClosedTicketsNode(final ObjectMapper mapper,
                                              final List<Ticket> closedTickets) {
        ArrayNode closedTicketsNode = mapper.createArrayNode();
        closedTickets.stream()
            .map(Ticket::getId)
            .sorted()
            .forEach(closedTicketsNode::add);
        return closedTicketsNode;
    }

    private ArrayNode createRepartitionNode(final ObjectMapper mapper,
                                            final Milestone milestone,
                                            final List<Ticket> milestoneTickets) {
        ArrayNode repartitionNode = mapper.createArrayNode();
        milestone.getAssignedDevs().forEach(dev -> {
            ArrayNode devTicketsNode = mapper.createArrayNode();
            milestoneTickets.stream()
                .filter(t -> dev.equals(t.getAssignedTo()))
                .map(Ticket::getId)
                .sorted()
                .forEach(devTicketsNode::add);

            ObjectNode devNode = mapper.createObjectNode();
            devNode.put("developer", dev);
            devNode.set("assignedTickets", devTicketsNode);
            repartitionNode.add(devNode);
        });
        return repartitionNode;
    }

    /**
     * Helper class to store due date calculation results.
     */
    private static final class DueDateInfo {
        private final int daysUntilDue;
        private final int overdueBy;

        DueDateInfo(final int daysUntilDue, final int overdueBy) {
            this.daysUntilDue = daysUntilDue;
            this.overdueBy = overdueBy;
        }

        public int getDaysUntilDue() {
            return daysUntilDue;
        }

        public int getOverdueBy() {
            return overdueBy;
        }
    }
}
