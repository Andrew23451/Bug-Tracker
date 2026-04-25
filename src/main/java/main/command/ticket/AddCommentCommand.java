package main.command.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.fileio.input.CommandInput;
import main.model.comment.Comment;
import main.model.ticket.Ticket;
import main.model.user.User;
import main.repository.TicketRepository;
import main.repository.UserRepository;

import java.time.LocalDate;
import java.util.Optional;

public final class AddCommentCommand implements Command {
    private final CommandInput commandInput;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public AddCommentCommand(final CommandInput commandInput,
                             final UserRepository userRepository,
                             final TicketRepository ticketRepository) {
        this.commandInput = commandInput;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode output;

        String executor = commandInput.getUsername();
        int ticketId = commandInput.getTicketID();
        String commentText = commandInput.getComment();
        String timestampString = commandInput.getTimestamp();
        LocalDate timestamp = LocalDate.parse(timestampString);

        Optional<Ticket> ticketOpt = ticketRepository.getTickets().stream()
                .filter(t -> t.getId() == ticketId)
                .findFirst();

        if (ticketOpt.isEmpty()) {
            return null; // The ticket doesn't exist
        }

        Ticket ticket = ticketOpt.get();

        if (ticket.getReportedBy() == null || ticket.getReportedBy().isEmpty()) {
            output = baseOutput(mapper);
            output.put("error", "Comments are not allowed on anonymous tickets.");
            return output;
        }

        User user = userRepository.get(executor);
        String role = user.getRole();

        if (role.equals("REPORTER")) {
            if (ticket.getStatus().toString().equals("CLOSED")) {
                output = baseOutput(mapper);
                output.put("error", "Reporters cannot comment on CLOSED tickets.");
                return output;
            }
        }

        if (commentText == null || commentText.length() < 10) {
            output = baseOutput(mapper);
            output.put("error", "Comment must be at least 10 characters long.");
            return output;
        }

        if (role.equals("DEVELOPER")) {
            if (!executor.equals(ticket.getAssignedTo())) {
                output = baseOutput(mapper);
                output.put("error", "Ticket " + commandInput.getTicketID()
                    + " is not assigned to "
                    + "the developer " + executor + ".");
                return output;
            }
        }

        if (role.equals("REPORTER")) {
            if (!ticket.getReportedBy().equals(executor)) {
                output = baseOutput(mapper);
                output.put("error", "Reporter " + commandInput.getUsername()
                        + " cannot comment on ticket " + commandInput.getTicketID() + ".");
                return output;
            }
        }

        Comment comment = new Comment(executor, commentText, timestamp);
        ticket.getComments().add(comment);

        return null;
    }

    private ObjectNode baseOutput(final ObjectMapper mapper) {
        ObjectNode output = mapper.createObjectNode();
        output.put("command", "addComment");
        output.put("username",  commandInput.getUsername());
        output.put("timestamp",  commandInput.getTimestamp());
        return output;
    }
}
