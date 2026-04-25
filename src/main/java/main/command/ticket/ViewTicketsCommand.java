package main.command.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.fileio.input.CommandInput;
import main.model.ticket.Ticket;
import main.model.user.User;
import main.repository.TicketRepository;
import main.repository.UserRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class ViewTicketsCommand implements Command {

    private final CommandInput commandInput;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public ViewTicketsCommand(final CommandInput commandInput,
                              final UserRepository userRepository,
                              final TicketRepository ticketRepository) {
        this.commandInput = commandInput;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = mapper.createObjectNode();

        String username = commandInput.getUsername();
        LocalDate timestamp = LocalDate.parse(commandInput.getTimestamp());

        root.put("command", "viewTickets");
        root.put("username", username);
        root.put("timestamp", timestamp.toString());

        if (!userRepository.exists(username)) {
            root.put("error", "User " + username + " does not exist.");
            return root;
        }

        User user = userRepository.get(username);


        List<Ticket> allTickets = ticketRepository.getTickets();

        List<Ticket> visibleTickets = user.getVisibleTickets(allTickets);

        visibleTickets = visibleTickets.stream()
                .sorted(Comparator.comparing(Ticket::getCreatedAt)
                        .thenComparing(Ticket::getId))
                .collect(Collectors.toList());

        ArrayNode ticketsNode = mapper.createArrayNode();

        for (Ticket t : visibleTickets) {
            ObjectNode ticketNode = mapper.createObjectNode();
            ticketNode.put("id", t.getId());
            ticketNode.put("type", t.getType().toString());
            ticketNode.put("title", t.getTitle());
            ticketNode.put("businessPriority", t.getBussinesPriority().toString());
            ticketNode.put("status", t.getStatus().toString());
            ticketNode.put("createdAt", t.getCreatedAt().toString());
            ticketNode.put("assignedAt", t.getAssignedAt() != null
                ? t.getAssignedAt().toString() : "");
            ticketNode.put("solvedAt", t.getSolvedAt() != null
                ? t.getSolvedAt().toString() : "");
            ticketNode.put("assignedTo", t.getAssignedTo() != null
                ? t.getAssignedTo() : "");
            ticketNode.put("reportedBy", t.getReportedBy());
            ticketNode.putArray("comments");
            ticketsNode.add(ticketNode);
        }

        root.set("tickets", ticketsNode);
        return root;
    }
}
