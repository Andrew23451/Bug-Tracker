package main.command.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.constants.ReportConstants;
import main.constants.TicketTypeConstants;
import main.fileio.input.CommandInput;
import main.model.enums.TicketStatus;
import main.model.enums.TicketType;
import main.model.ticket.Ticket;
import main.model.user.User;
import main.repository.TicketRepository;
import main.repository.UserRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class GenerateCustomerImpactReportCommand implements Command {
    private final CommandInput commandInput;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public GenerateCustomerImpactReportCommand(final CommandInput commandInput,
                                               final UserRepository userRepository,
                                               final TicketRepository ticketRepository) {
        this.commandInput = commandInput;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    private double calculateImpactFinal(final double baseScore, final double maxValue) {
        double normalized = Math.min(ReportConstants.MAX_IMPACT_SCORE,
            (baseScore * ReportConstants.PERCENTAGE_MULTIPLIER) / maxValue);
        return Math.round(normalized * ReportConstants.ROUNDING_FACTOR)
            / ReportConstants.ROUNDING_FACTOR;
    }

    private double calculateAverageImpact(final List<Double> scores) {
        double average = scores.stream()
            .mapToDouble(Double::doubleValue)
            .average()
            .orElse(ReportConstants.DEFAULT_AVERAGE);
        return Math.round(average * ReportConstants.ROUNDING_FACTOR)
            / ReportConstants.ROUNDING_FACTOR;
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode output = mapper.createObjectNode();
        String username = commandInput.getUsername();

        output.put("command", "generateCustomerImpactReport");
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

        List<Ticket> relevantTickets = ticketRepository.getTickets().stream()
            .filter(ticket -> ticket.getStatus() == TicketStatus.OPEN
                || ticket.getStatus() == TicketStatus.IN_PROGRESS)
            .collect(Collectors.toList());

        int totalTickets = relevantTickets.size();

        Map<String, Integer> ticketsByType = new HashMap<>();
        ticketsByType.put("BUG", 0);
        ticketsByType.put("FEATURE_REQUEST", 0);
        ticketsByType.put("UI_FEEDBACK", 0);

        Map<String, Integer> ticketsByPriority = new HashMap<>();
        ticketsByPriority.put("LOW", 0);
        ticketsByPriority.put("MEDIUM", 0);
        ticketsByPriority.put("HIGH", 0);
        ticketsByPriority.put("CRITICAL", 0);

        Map<String, List<Double>> normalizedImpactListsByType = new HashMap<>();
        normalizedImpactListsByType.put("BUG", new ArrayList<>());
        normalizedImpactListsByType.put("FEATURE_REQUEST", new ArrayList<>());
        normalizedImpactListsByType.put("UI_FEEDBACK", new ArrayList<>());

        for (Ticket ticket : relevantTickets) {
            TicketType type = ticket.getType();
            String typeName = type.name();

            ticketsByType.put(typeName, ticketsByType.get(typeName) + 1);

            double baseScore = ticket.calculateImpact();
            double maxValue = getMaxValueForTicketType(type);
            double normalizedImpact = calculateImpactFinal(baseScore, maxValue);

            normalizedImpactListsByType.get(typeName).add(normalizedImpact);

            String priority = ticket.getBussinesPriority().name();
            ticketsByPriority.put(priority, ticketsByPriority.get(priority) + 1);
        }

        Map<String, Double> averageImpactByType = new HashMap<>();
        for (Map.Entry<String, List<Double>> entry : normalizedImpactListsByType.entrySet()) {
            String type = entry.getKey();
            List<Double> normalizedImpacts = entry.getValue();

            double average = calculateAverageImpact(normalizedImpacts);
            averageImpactByType.put(type, average);
        }

        ObjectNode reportNode = mapper.createObjectNode();
        reportNode.put("totalTickets", totalTickets);

        ObjectNode ticketsByTypeNode = mapper.createObjectNode();
        ticketsByTypeNode.put("BUG", ticketsByType.get("BUG"));
        ticketsByTypeNode.put("FEATURE_REQUEST", ticketsByType.get("FEATURE_REQUEST"));
        ticketsByTypeNode.put("UI_FEEDBACK", ticketsByType.get("UI_FEEDBACK"));
        reportNode.set("ticketsByType", ticketsByTypeNode);

        ObjectNode ticketsByPriorityNode = mapper.createObjectNode();
        ticketsByPriorityNode.put("LOW", ticketsByPriority.get("LOW"));
        ticketsByPriorityNode.put("MEDIUM", ticketsByPriority.get("MEDIUM"));
        ticketsByPriorityNode.put("HIGH", ticketsByPriority.get("HIGH"));
        ticketsByPriorityNode.put("CRITICAL", ticketsByPriority.get("CRITICAL"));
        reportNode.set("ticketsByPriority", ticketsByPriorityNode);

        ObjectNode impactByTypeNode = mapper.createObjectNode();
        impactByTypeNode.put("BUG", averageImpactByType.get("BUG"));
        impactByTypeNode.put("FEATURE_REQUEST", averageImpactByType.get("FEATURE_REQUEST"));
        impactByTypeNode.put("UI_FEEDBACK", averageImpactByType.get("UI_FEEDBACK"));
        reportNode.set("customerImpactByType", impactByTypeNode);

        output.set("report", reportNode);
        return output;
    }

    private double getMaxValueForTicketType(final TicketType type) {
        if (type == TicketType.BUG) {
            return TicketTypeConstants.BUG_IMPACT_MAX_VALUE;
        }
        return TicketTypeConstants.DEFAULT_IMPACT_MAX_VALUE;
    }
}
