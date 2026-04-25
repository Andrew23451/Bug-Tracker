package main.command.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.fileio.input.CommandInput;
import main.model.enums.BussinesPriority;
import main.model.enums.ExpertiseArea;
import main.model.enums.Seniority;
import main.model.enums.TicketStatus;
import main.model.milestone.Milestone;
import main.model.ticket.Ticket;
import main.model.user.Developer;
import main.model.user.User;
import main.repository.MilestoneRepository;
import main.repository.TicketRepository;
import main.repository.UserRepository;
import main.command.Command;
import main.service.DeveloperService;
import main.service.TicketHistoryService;


import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class AssignTicketCommand implements Command {

    private final CommandInput input;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final MilestoneRepository milestoneRepository;

    public AssignTicketCommand(final CommandInput input,
                               final UserRepository userRepository,
                               final TicketRepository ticketRepository,
                               final MilestoneRepository milestoneRepository) {
        this.input = input;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.milestoneRepository = milestoneRepository;
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();
        User user = userRepository.get(input.getUsername());
        if (user == null || !user.isDeveloper()) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "The user does not have permission to execute this command: "
                + "required role DEVELOPER; user role "
                + (user == null ? "UNKNOWN" : user.getRole()) + ".");
            return output;
        }

        Developer dev = (Developer) user;
        Optional<Ticket> ticketOpt = ticketRepository.findById(input.getTicketID());
        if (ticketOpt.isEmpty()) {
            return null;
        }
        Ticket ticket = ticketOpt.get();

        if (ticket.getStatus() != TicketStatus.OPEN) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "Only OPEN tickets can be assigned.");
            return output;
        }

        Optional<Milestone> milestoneOpt = milestoneRepository.getMilestones().stream()
            .filter(m -> m.getTickets().contains(ticket.getId()))
            .findFirst();

        if (milestoneOpt.isEmpty()
            || !milestoneOpt.get().getAssignedDevs().contains(dev.getUsername())) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "Developer " + dev.getUsername()
                + " is not assigned to milestone "
                + (milestoneOpt.map(Milestone::getName).orElse("UNKNOWN")) + ".");
            return output;
        }

        Milestone milestone = milestoneOpt.get();
        if (milestone.isBlocked()) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "Cannot assign ticket " + ticket.getId()
                + " from blocked milestone " + milestone.getName() + ".");
            return output;
        }

        Set<String> allowedAreas = DeveloperService.allowedExpertise(dev.getExpertiseAreaEnum());
        if (!allowedAreas.contains(ticket.getExpertiseArea().name())) {
            ObjectNode output = baseOutput(mapper);
            String requiredAreas = Arrays.stream(ExpertiseArea.values())
                .filter(expertise -> DeveloperService.allowedExpertise(expertise)
                    .contains(ticket.getExpertiseArea().name()))
                .map(ExpertiseArea::name)
                .sorted()
                .collect(Collectors.joining(", "));
            output.put("error", "Developer " + dev.getUsername()
                + " cannot assign ticket " + ticket.getId()
                + " due to expertise area. Required: " + requiredAreas
                + "; Current: " + dev.getExpertiseArea() + ".");
            return output;
        }

        Set<BussinesPriority> allowedLevels = DeveloperService.
            allowedProperties(dev.getSeniorityEnum());
        if (!allowedLevels.contains(ticket.getBussinesPriority())) {
            ObjectNode output = baseOutput(mapper);
            String requiredLevels = Arrays.stream(Seniority.values())
                .filter(seniority -> DeveloperService.allowedProperties(seniority)
                    .contains(ticket.getBussinesPriority()))
                .map(Seniority::name)
                .sorted()
                .collect(Collectors.joining(", "));
            output.put("error", "Developer " + dev.getUsername()
                + " cannot assign ticket " + ticket.getId()
                + " due to seniority level. Required: " + requiredLevels
                + "; Current: " + dev.getSeniority() + ".");
            return output;
        }
        ticket.setMilestone(milestone.getName());
        ticket.setAssignedTo(dev.getUsername());
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        ticket.setAssignedAt(LocalDate.parse(input.getTimestamp()));
        TicketHistoryService.logAssigned(
            ticket,
            dev.getUsername(),
            LocalDate.parse(input.getTimestamp())
        );
        ticketRepository.update(ticket);
        return null;
    }

    private ObjectNode baseOutput(final ObjectMapper mapper) {
        ObjectNode output = mapper.createObjectNode();
        output.put("command", "assignTicket");
        output.put("username", input.getUsername());
        output.put("timestamp", input.getTimestamp());
        return output;
    }
}
