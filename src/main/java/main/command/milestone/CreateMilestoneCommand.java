package main.command.milestone;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.fileio.input.CommandInput;
import main.model.milestone.Milestone;
import main.model.ticket.Ticket;
import main.model.user.User;
import main.repository.MilestoneRepository;
import main.repository.TicketRepository;
import main.repository.UserRepository;
import main.service.TicketHistoryService;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

public final class CreateMilestoneCommand implements Command {
    private final CommandInput commandInput;
    private final MilestoneRepository milestoneRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public CreateMilestoneCommand(final CommandInput commandInput,
                                  final MilestoneRepository milestoneRepository,
                                  final UserRepository userRepository,
                                  final TicketRepository ticketRepository) {
        this.commandInput = commandInput;
        this.milestoneRepository = milestoneRepository;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();
        User user = userRepository.get(commandInput.getUsername());

        if (user == null || !user.isManager()) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "The user does not have permission to execute this "
                + "command: required role MANAGER; user role " + user.getRole() + ".");
            return output;
        }

        Set<Integer> alreadyAssignedTickets = milestoneRepository.getMilestones().stream()
                .flatMap(m -> m.getTickets().stream())
                .collect(Collectors.toSet());

        boolean conflict = commandInput.getTickets().stream()
                .anyMatch(alreadyAssignedTickets::contains);

        if (conflict) {
            Integer conflictingTicketId = commandInput.getTickets().stream()
                    .filter(alreadyAssignedTickets::contains)
                    .findFirst().orElse(null);

            Milestone existingMilestone = milestoneRepository.getMilestones().stream()
                    .filter(m -> m.getTickets().contains(conflictingTicketId))
                    .findFirst().orElse(null);

            ObjectNode output = baseOutput(mapper);
            output.put("error", "Tickets " + conflictingTicketId
                + " already assigned to milestone " + existingMilestone.getName() + ".");
            return output;
        }

        for (Integer ticketId : commandInput.getTickets()) {
            if (ticketRepository.findById(ticketId).isEmpty()) {
                ObjectNode output = baseOutput(mapper);
                output.put("error", "Ticket " + ticketId + " does not exist.");
                return output;
            }
        }

        Milestone milestone = new Milestone(
                commandInput.getName(),
                commandInput.getBlockingFor(),
                LocalDate.parse(commandInput.getDueDate()),
                commandInput.getTickets(),
                commandInput.getAssignedDevs(),
                LocalDate.parse(commandInput.getTimestamp()),
                commandInput.getUsername()
        );

        for (Integer ticketId : commandInput.getTickets()) {
            Ticket ticket = ticketRepository.findById(ticketId).get();
            ticket.setMilestone(milestone.getName());
            TicketHistoryService.logAddedToMilestone(
                    ticket,
                    milestone.getName(),
                    commandInput.getUsername(),
                    LocalDate.parse(commandInput.getTimestamp())
            );
            ticketRepository.update(ticket);
        }

        for (String devUsername : commandInput.getAssignedDevs()) {
            User dev = userRepository.get(devUsername);
            if (dev != null) {
                dev.getAssignedMilestones().add(milestone.getName());
                userRepository.update(dev);
            }
        }

        milestoneRepository.addMilestone(milestone);
        return null;
    }

    private ObjectNode baseOutput(final ObjectMapper mapper) {
        ObjectNode output = mapper.createObjectNode();
        output.put("command", "createMilestone");
        output.put("username", commandInput.getUsername());
        output.put("timestamp", commandInput.getTimestamp());
        return output;
    }
}
