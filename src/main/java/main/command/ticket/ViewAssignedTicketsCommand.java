package main.command.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.fileio.input.CommandInput;
import main.model.ticket.Ticket;
import main.repository.TicketRepository;
import main.command.Command;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class ViewAssignedTicketsCommand implements Command {
    private final CommandInput input;
    private final TicketRepository ticketRepository;

    public ViewAssignedTicketsCommand(final CommandInput input,
                                      final TicketRepository ticketRepository) {
        this.input = input;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();

        List<Ticket> assignedTickets = ticketRepository.getTickets().stream()
                .filter(t -> input.getUsername().equals(t.getAssignedTo()))
                .sorted(Comparator
                        .comparing(Ticket::getBussinesPriority, Comparator.reverseOrder())
                        .thenComparing(Ticket::getCreatedAt)
                        .thenComparing(Ticket::getId))
                .collect(Collectors.toList());

        ObjectNode output = mapper.createObjectNode();
        output.put("command", "viewAssignedTickets");
        output.put("username", input.getUsername());
        output.put("timestamp", input.getTimestamp());

        ArrayNode ticketsArray = mapper.createArrayNode();

        assignedTickets.forEach(t -> {
            ObjectNode ticketJson = mapper.createObjectNode();
            ticketJson.put("id", t.getId());
            ticketJson.put("type", t.getType().name());
            ticketJson.put("title", t.getTitle());
            ticketJson.put("businessPriority", t.getBussinesPriority().name());
            ticketJson.put("status", t.getStatus().name());
            ticketJson.put("createdAt", t.getCreatedAt().toString());
            ticketJson.put("assignedAt", t.getAssignedAt() != null
                ? t.getAssignedAt().toString() : "");
            ticketJson.put("reportedBy", t.getReportedBy());

            ArrayNode commentsArray = mapper.createArrayNode();
            t.getComments().forEach(comment -> {
                ObjectNode commentNode = mapper.createObjectNode();
                commentNode.put("author", comment.getAuthor());
                commentNode.put("content", comment.getContent());
                commentNode.put("createdAt", comment.getCreatedAt().toString());
                commentsArray.add(commentNode);
            });
            ticketJson.set("comments", commentsArray);

            ticketsArray.add(ticketJson);
        });

        output.set("assignedTickets", ticketsArray);
        return output;
    }
}
