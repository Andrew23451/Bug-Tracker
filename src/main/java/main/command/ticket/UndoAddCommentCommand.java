package main.command.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.fileio.input.CommandInput;
import main.model.comment.Comment;
import main.model.ticket.Ticket;
import main.repository.TicketRepository;
import main.repository.UserRepository;
import main.command.Command;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public final class UndoAddCommentCommand implements Command {
    private final CommandInput input;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public UndoAddCommentCommand(final CommandInput input,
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
        List<Comment> comments = ticket.getComments();

        if (ticket.getReportedBy().isEmpty()) {
            ObjectNode output = baseOutput(mapper);
            output.put("error", "Comments are not allowed on anonymous tickets.");
            return output;
        }

        Optional<Integer> lastIndex = IntStream.range(0, comments.size())
                .map(i -> comments.size() - 1 - i)
                .filter(i -> comments.get(i).getAuthor().equals(input.getUsername()))
                .boxed()
                .findFirst();

        lastIndex.ifPresent(i -> {
            comments.remove(i.intValue());
            ticketRepository.update(ticket);
        });

        return null;
    }

    private ObjectNode baseOutput(final ObjectMapper mapper) {
        ObjectNode output = mapper.createObjectNode();
        output.put("command", "undoAddComment");
        output.put("username", input.getUsername());
        output.put("timestamp", input.getTimestamp());
        return output;
    }
}
