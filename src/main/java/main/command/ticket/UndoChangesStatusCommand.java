package main.command.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.fileio.input.CommandInput;
import main.model.enums.TicketStatus;
import main.model.ticket.Ticket;
import main.repository.TicketRepository;
import main.repository.UserRepository;
import main.service.TicketHistoryService;

import java.time.LocalDate;
import java.util.Optional;

public final class UndoChangesStatusCommand implements Command {
    private final CommandInput commandInput;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public UndoChangesStatusCommand(final CommandInput commandInput,
                                    final UserRepository userRepository,
                                    final TicketRepository ticketRepository) {
        this.commandInput = commandInput;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();
        String username = commandInput.getUsername();
        int ticketId = commandInput.getTicketID();

        if (!userRepository.exists(username)) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "The user" + username + " does not exist");
            return output;
        }

        Optional<Ticket> ticketopt = ticketRepository.findById(ticketId);
        if (ticketopt.isEmpty()) {
            return null;
        }

        Ticket ticket = ticketopt.get();
        if (!username.equals(ticket.getAssignedTo())) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "Ticket " + ticketId + " is not assigned to developer "
                    + username + ".");
            return output;
        }

        if (ticket.getStatus() == TicketStatus.IN_PROGRESS) {
            return null;
        }

        if (ticket.getStatus() == TicketStatus.CLOSED) {
            ticket.setStatus(TicketStatus.RESOLVED);
            TicketHistoryService.logStatusChange(
                    ticket,
                    TicketStatus.CLOSED,
                    TicketStatus.RESOLVED,
                    username,
                    LocalDate.parse(commandInput.getTimestamp())
            );
            ticketRepository.update(ticket);
        } else if (ticket.getStatus() == TicketStatus.RESOLVED) {
            ticket.setStatus(TicketStatus.IN_PROGRESS);
            ticket.setSolvedAt(null);
            TicketHistoryService.logStatusChange(
                    ticket,
                    TicketStatus.RESOLVED,
                    TicketStatus.IN_PROGRESS,
                    username,
                    LocalDate.parse(commandInput.getTimestamp())
            );
            ticketRepository.update(ticket);
        }
        return null;
    }

    private ObjectNode baseOutput(final ObjectMapper mapper) {
        ObjectNode output = mapper.createObjectNode();
        output.put("command", "undoChangeStatus");
        output.put("username", commandInput.getUsername());
        output.put("timestamp", commandInput.getTimestamp());
        return output;
    }
}
