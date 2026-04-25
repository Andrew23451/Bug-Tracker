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

import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class GenerateResolutionEfficiencyReportCommand implements Command {
    private final CommandInput commandInput;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public GenerateResolutionEfficiencyReportCommand(final CommandInput commandInput,
                                                     final UserRepository userRepository,
                                                     final TicketRepository ticketRepository) {
        this.commandInput = commandInput;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    private double calculateEfficiencyFinal(final double baseScore, final double maxValue) {
        return Math.min(ReportConstants.MAX_EFFICIENCY_SCORE,
            (baseScore * ReportConstants.PERCENTAGE_MULTIPLIER) / maxValue);
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode output = mapper.createObjectNode();
        String username = commandInput.getUsername();

        output.put("command", "generateResolutionEfficiencyReport");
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
            .filter(ticket -> ticket.getStatus() == TicketStatus.RESOLVED
                || ticket.getStatus() == TicketStatus.CLOSED)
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

        Map<String, Double> efficiencyScoresByType = new HashMap<>();
        efficiencyScoresByType.put("BUG", 0.0);
        efficiencyScoresByType.put("FEATURE_REQUEST", 0.0);
        efficiencyScoresByType.put("UI_FEEDBACK", 0.0);

        Map<String, Integer> countByType = new HashMap<>();
        countByType.put("BUG", 0);
        countByType.put("FEATURE_REQUEST", 0);
        countByType.put("UI_FEEDBACK", 0);

        for (Ticket ticket : relevantTickets) {
            TicketType type = ticket.getType();
            String typeName = type.name();

            ticketsByType.put(typeName, ticketsByType.get(typeName) + 1);

            String priority = ticket.getBussinesPriority().name();
            ticketsByPriority.put(priority, ticketsByPriority.get(priority) + 1);

            double daysToResolve = calculateDaysToResolve(ticket);

            if (daysToResolve > 0) {
                double baseScoreWithoutDays = ticket.calculateEfficiencyScore();
                double baseScore = baseScoreWithoutDays / daysToResolve;
                double maxValue = getMaxValueForTicketType(type);
                double finalEfficiency = calculateEfficiencyFinal(baseScore, maxValue);

                efficiencyScoresByType.put(typeName,
                    efficiencyScoresByType.get(typeName) + finalEfficiency);
                countByType.put(typeName, countByType.get(typeName) + 1);
            }
        }

        Map<String, Double> averageEfficiencyByType = new HashMap<>();
        for (String type : new String[]{"BUG", "FEATURE_REQUEST", "UI_FEEDBACK"}) {
            int count = countByType.get(type);
            double totalScore = efficiencyScoresByType.get(type);
            double average = (count > 0)
                ? Math.round((totalScore / count) * ReportConstants.ROUNDING_FACTOR)
                / ReportConstants.ROUNDING_FACTOR
                : ReportConstants.DEFAULT_AVERAGE;
            averageEfficiencyByType.put(type, average);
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

        ObjectNode efficiencyByTypeNode = mapper.createObjectNode();
        efficiencyByTypeNode.put("BUG", averageEfficiencyByType.get("BUG"));
        efficiencyByTypeNode.put("FEATURE_REQUEST", averageEfficiencyByType.get("FEATURE_REQUEST"));
        efficiencyByTypeNode.put("UI_FEEDBACK", averageEfficiencyByType.get("UI_FEEDBACK"));
        reportNode.set("efficiencyByType", efficiencyByTypeNode);

        output.set("report", reportNode);
        return output;
    }

    private double calculateDaysToResolve(final Ticket ticket) {
        if (ticket.getAssignedAt() == null || ticket.getSolvedAt() == null) {
            return 0;
        }

        long daysBetween = ChronoUnit.DAYS.between(ticket.getAssignedAt(),
            ticket.getSolvedAt());
        return daysBetween + 1;
    }

    private double getMaxValueForTicketType(final TicketType type) {
        switch (type) {
            case BUG:
                return TicketTypeConstants.BUG_EFFICIENCY_MAX_VALUE;
            case FEATURE_REQUEST:
                return TicketTypeConstants.FEATURE_REQUEST_EFFICIENCY_MAX_VALUE;
            case UI_FEEDBACK:
                return TicketTypeConstants.UI_FEEDBACK_EFFICIENCY_MAX_VALUE;
            default:
                return TicketTypeConstants.DEFAULT_EFFICIENCY_MAX_VALUE;
        }
    }
}