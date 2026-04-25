package main.command.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.fileio.input.CommandInput;
import main.model.enums.TicketStatus;
import main.model.ticket.Ticket;
import main.repository.TicketRepository;
import main.repository.UserRepository;
import main.command.Command;
import main.service.TicketHistoryService;

import java.time.LocalDate;
import java.util.Optional;

public final class UndoAssignTicketCommand implements Command {
    private final CommandInput input;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public UndoAssignTicketCommand(final CommandInput input,
                                   final UserRepository userRepository,
                                   final TicketRepository ticketRepository) {
        this.input = input;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();

        if (!userRepository.exists(input.getUsername())) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "User " + input.getUsername() + " does not exist.");
            return output;
        }

        Optional<Ticket> ticketOpt = ticketRepository.findById(input.getTicketID());
        if (ticketOpt.isEmpty()) {
            return null;
        }

        Ticket ticket = ticketOpt.get();
        String currentUser = input.getUsername();

        if (ticket.getAssignedTo() == null || !ticket.getAssignedTo().equals(currentUser)) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "Ticket " + ticket.getId()
                + " is not assigned to " + currentUser + ".");
            return output;
        }

        if (ticket.getStatus() != TicketStatus.IN_PROGRESS) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "Cannot undo assignment. Ticket " + ticket.getId()
                + " is not IN_PROGRESS.");
            return output;
        }

        ticket.setStatus(TicketStatus.OPEN);
        ticket.setAssignedTo(null);
        ticket.setAssignedAt(null);
        TicketHistoryService.logDeAssigned(
            ticket,
            currentUser,
            LocalDate.parse(input.getTimestamp())
        );
        ticketRepository.update(ticket);

        return null;
    }

    private ObjectNode baseOutput(final ObjectMapper mapper) {
        ObjectNode output = mapper.createObjectNode();
        output.put("command", "undoAssignTicket");
        output.put("username", input.getUsername());
        output.put("timestamp", input.getTimestamp());
        return output;
    }
}
