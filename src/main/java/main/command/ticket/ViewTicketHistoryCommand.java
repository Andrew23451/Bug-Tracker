package main.command.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.fileio.input.CommandInput;
import main.model.history.TicketAction;
import main.model.ticket.Ticket;
import main.model.user.User;
import main.repository.MilestoneRepository;
import main.repository.TicketRepository;
import main.repository.UserRepository;
import main.service.TicketFilterService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ViewTicketHistoryCommand implements Command {
    private final CommandInput commandInput;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final MilestoneRepository milestoneRepository;

    public ViewTicketHistoryCommand(final CommandInput commandInput,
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
        ObjectNode output = mapper.createObjectNode();
        output.put("command", "viewTicketHistory");
        output.put("username", commandInput.getUsername());
        output.put("timestamp", commandInput.getTimestamp());

        String username = commandInput.getUsername();
        User user = userRepository.get(username);
        if (user == null) {
            output.put("error", "The user" + username + "does not exist");
            return output;
        }

        List<Ticket> visibileTickets = new ArrayList<>(
            TicketFilterService.getTicketsForHistory(user, ticketRepository, milestoneRepository)
        );

        visibileTickets.sort(Comparator.comparing(Ticket::getCreatedAt)
            .thenComparing(Ticket::getId));

        ArrayNode ticketHistoryArray = mapper.createArrayNode();
        for (Ticket ticket : visibileTickets) {
            ObjectNode ticketNode = mapper.createObjectNode();
            ticketNode.put("id", ticket.getId());
            ticketNode.put("title", ticket.getTitle());
            ticketNode.put("status", ticket.getStatus().toString());
            List<TicketAction> filteredActions;
            if ("DEVELOPER".equals(user.getRole())) {
                filteredActions = TicketFilterService
                    .filterActionsForDeveloper(ticket, username);
            } else {
                filteredActions = ticket.getHistory();
            }
            ArrayNode actionsArray = mapper.createArrayNode();
            for (TicketAction action : filteredActions) {
                ObjectNode actionNode = mapper.createObjectNode();
                actionNode.put("action", action.getAction());
                actionNode.put("by", action.getBy());
                actionNode.put("timestamp", action.getTimestamp().toString());

                if (action.getFrom() != null) {
                    actionNode.put("from", action.getFrom());
                }

                if (action.getTo() != null) {
                    actionNode.put("to", action.getTo());
                }

                if (action.getMilestone() != null) {
                    actionNode.put("milestone", action.getMilestone());
                }

                if (action.getDeveloper() != null) {
                    actionNode.put("from", action.getDeveloper());
                }
                actionsArray.add(actionNode);
            }
            ticketNode.set("actions", actionsArray);
            ArrayNode commentsArray = mapper.createArrayNode();
            ticket.getComments().forEach(comment -> {
                ObjectNode commentNode = mapper.createObjectNode();
                commentNode.put("author", comment.getAuthor());
                commentNode.put("content", comment.getContent());
                commentNode.put("createdAt", comment.getCreatedAt().toString());
                commentsArray.add(commentNode);
            });
            ticketNode.set("comments", commentsArray);

            ticketHistoryArray.add(ticketNode);
        }
        output.set("ticketHistory", ticketHistoryArray);
        return output;
    }
}
