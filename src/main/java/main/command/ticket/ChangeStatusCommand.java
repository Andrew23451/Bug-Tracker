package main.command.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.fileio.input.CommandInput;
import main.model.enums.TicketStatus;
import main.model.milestone.Milestone;
import main.model.ticket.Ticket;
import main.repository.MilestoneRepository;
import main.repository.TicketRepository;
import main.repository.UserRepository;
import main.service.TicketHistoryService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ChangeStatusCommand implements Command {
    private final CommandInput commandInput;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final MilestoneRepository milestoneRepository;

    public ChangeStatusCommand(final CommandInput commandInput,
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
        String username = commandInput.getUsername();
        int ticketId = commandInput.getTicketID();

        if (!userRepository.exists(username)) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "The user " + username + " does not exist");
            return output;
        }

        Optional<Ticket> ticketOpt = ticketRepository.findById(ticketId);
        if (ticketOpt.isEmpty()) {
            return null;
        }

        Ticket ticket = ticketOpt.get();
        if (!username.equals(ticket.getAssignedTo())) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "Ticket " + ticketId + " is not assigned to developer "
                + username + ".");
            return output;
        }

        if (ticket.getStatus() == TicketStatus.CLOSED) {
            return null;
        }

        if (ticket.getStatus() == TicketStatus.OPEN) {
            ticket.setStatus(TicketStatus.IN_PROGRESS);
            TicketHistoryService.logStatusChange(
                ticket,
                TicketStatus.OPEN,
                TicketStatus.IN_PROGRESS,
                username,
                LocalDate.parse(commandInput.getTimestamp())
            );
            ticketRepository.update(ticket);
        } else if (ticket.getStatus() == TicketStatus.IN_PROGRESS) {
            ticket.setStatus(TicketStatus.RESOLVED);
            ticket.setSolvedAt(LocalDate.parse(commandInput.getTimestamp()));
            TicketHistoryService.logStatusChange(
                ticket,
                TicketStatus.IN_PROGRESS,
                TicketStatus.RESOLVED,
                username,
                LocalDate.parse(commandInput.getTimestamp())
            );
            ticketRepository.update(ticket);
        } else if (ticket.getStatus() == TicketStatus.RESOLVED) {
            ticket.setStatus(TicketStatus.CLOSED);
            ticket.setSolvedAt(LocalDate.parse(commandInput.getTimestamp()));

            TicketHistoryService.logStatusChange(
                ticket,
                TicketStatus.RESOLVED,
                TicketStatus.CLOSED,
                username,
                LocalDate.parse(commandInput.getTimestamp())
            );

            String milestoneName = ticket.getMilestone();
            if (milestoneName != null && !milestoneName.isEmpty()) {
                Optional<Milestone> milestoneOpt = milestoneRepository
                    .getMilestones().stream()
                    .filter(m -> m.getName().equals(milestoneName))
                    .findFirst();

                if (milestoneOpt.isPresent()) {
                    Milestone milestone = milestoneOpt.get();
                    if (!milestone.getBlockingFor().isEmpty()) {
                        List<String> allNotifiedDevs = new ArrayList<>();
                        for (String blockedMilestoneName : milestone.getBlockingFor()) {
                            Optional<Milestone> blockedMilestoneOpt = milestoneRepository
                                .getMilestones().stream()
                                .filter(m -> m.getName().equals(blockedMilestoneName))
                                .findFirst();
                            if (blockedMilestoneOpt.isPresent()) {
                                Milestone blockedMilestone = blockedMilestoneOpt.get();
                                allNotifiedDevs.addAll(blockedMilestone.getAssignedDevs());

                                blockedMilestone.notifyWasUnblocked(
                                    ticket.getId(),
                                    LocalDate.parse(commandInput.getTimestamp())
                                );
                            }
                        }
                    }
                }
            }

            ticketRepository.update(ticket);
        }
        return null;
    }

    /**
     * Creates a base output node with common command fields.
     *
     * @param mapper ObjectMapper instance for creating JSON nodes
     * @return ObjectNode with command, username, and timestamp fields
     */
    private ObjectNode baseOutput(final ObjectMapper mapper) {
        ObjectNode output = mapper.createObjectNode();
        output.put("command", "changeStatus");
        output.put("username", commandInput.getUsername());
        output.put("timestamp", commandInput.getTimestamp());
        return output;
    }
}
