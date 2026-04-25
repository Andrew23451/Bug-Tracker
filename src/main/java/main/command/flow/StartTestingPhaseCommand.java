package main.command.flow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.fileio.input.CommandInput;
import main.model.enums.TicketStatus;
import main.model.milestone.Milestone;
import main.model.user.User;
import main.repository.MilestoneRepository;
import main.repository.TicketRepository;
import main.repository.UserRepository;

import java.util.List;
import java.util.Optional;

public final class StartTestingPhaseCommand implements Command {
  private final CommandInput commandInput;
  private final UserRepository userRepository;
  private final MilestoneRepository milestoneRepository;
  private final TicketRepository ticketRepository;

  public StartTestingPhaseCommand(
      final CommandInput commandInput,
      final UserRepository userRepository,
      final MilestoneRepository milestoneRepository,
      final TicketRepository ticketRepository) {
    this.commandInput = commandInput;
    this.userRepository = userRepository;
    this.milestoneRepository = milestoneRepository;
    this.ticketRepository = ticketRepository;
  }

  @Override
  public ObjectNode execute() {
    ObjectMapper mapper = new ObjectMapper();
    ObjectNode output = mapper.createObjectNode();
    String username = commandInput.getUsername();

    output.put("command", "startTestingPhase");
    output.put("username", username);
    output.put("timestamp", commandInput.getTimestamp());

    if (!userRepository.exists(username)) {
      output.put("error", "The user " + username + " does not exist");
      return output;
    }

    User user = userRepository.get(username);
    if (!user.isManager()) {
      output.put("error", "The user " + username + " is not a manager");
      return output;
    }

    List<Milestone> activeMilestones =
        milestoneRepository.getMilestones().stream()
            .filter(
                milestone -> {
                  return milestone.getTickets().stream()
                      .map(ticketRepository::findById)
                      .flatMap(Optional::stream)
                      .anyMatch(ticket -> ticket.getStatus() != TicketStatus.CLOSED);
                })
            .toList();

    if (!activeMilestones.isEmpty()) {
      output.put("error", "Cannot start a new testing phase.");
      return output;
    }

    milestoneRepository
        .getMilestones()
        .forEach(
            milestone -> {
              milestone.setCompleted(true);
            });

    ticketRepository.markNewTestingPhase();

    return null;
  }
}
