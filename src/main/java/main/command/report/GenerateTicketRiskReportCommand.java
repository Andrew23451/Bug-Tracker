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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class GenerateTicketRiskReportCommand implements Command {
    private final CommandInput commandInput;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public GenerateTicketRiskReportCommand(final CommandInput commandInput,
                                           final UserRepository userRepository,
                                           final TicketRepository ticketRepository) {
        this.commandInput = commandInput;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    private double calculateRiskFinal(final double baseScore, final double maxValue) {
        return Math.min(ReportConstants.MAX_RISK_SCORE,
            (baseScore * ReportConstants.PERCENTAGE_MULTIPLIER) / maxValue);
    }

    private String getRiskQualification(final double riskScore) {
        if (riskScore >= 0 && riskScore <= ReportConstants.NEGLIGIBLE_THRESHOLD) {
            return "NEGLIGIBLE";
        } else if (riskScore <= ReportConstants.MODERATE_THRESHOLD) {
            return "MODERATE";
        } else if (riskScore <= ReportConstants.SIGNIFICANT_THRESHOLD) {
            return "SIGNIFICANT";
        } else {
            return "MAJOR";
        }
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode output = mapper.createObjectNode();
        String username = commandInput.getUsername();

        output.put("command", "generateTicketRiskReport");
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

        Map<String, Double> riskScoresByType = new HashMap<>();
        riskScoresByType.put("BUG", 0.0);
        riskScoresByType.put("FEATURE_REQUEST", 0.0);
        riskScoresByType.put("UI_FEEDBACK", 0.0);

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

            double baseScore = ticket.calculateRisk();
            double maxValue = getMaxValueForTicketType(type);
            double finalRisk = calculateRiskFinal(baseScore, maxValue);

            riskScoresByType.put(typeName, riskScoresByType.get(typeName) + finalRisk);
            countByType.put(typeName, countByType.get(typeName) + 1);
        }

        Map<String, String> riskQualificationByType = new HashMap<>();
        for (String type : new String[]{"BUG", "FEATURE_REQUEST", "UI_FEEDBACK"}) {
            int count = countByType.get(type);
            double totalScore = riskScoresByType.get(type);
            double averageRisk = (count > 0) ? totalScore / count : ReportConstants.DEFAULT_AVERAGE;

            riskQualificationByType.put(type, getRiskQualification(averageRisk));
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

        ObjectNode riskByTypeNode = mapper.createObjectNode();
        riskByTypeNode.put("BUG", riskQualificationByType.get("BUG"));
        riskByTypeNode.put("FEATURE_REQUEST", riskQualificationByType.get("FEATURE_REQUEST"));
        riskByTypeNode.put("UI_FEEDBACK", riskQualificationByType.get("UI_FEEDBACK"));
        reportNode.set("riskByType", riskByTypeNode);

        output.set("report", reportNode);
        return output;
    }

    private double getMaxValueForTicketType(final TicketType type) {
        switch (type) {
            case BUG:
                return TicketTypeConstants.BUG_RISK_MAX_VALUE;
            case FEATURE_REQUEST:
                return TicketTypeConstants.FEATURE_REQUEST_RISK_MAX_VALUE;
            case UI_FEEDBACK:
                return TicketTypeConstants.UI_FEEDBACK_RISK_MAX_VALUE;
            default:
                return TicketTypeConstants.DEFAULT_RISK_MAX_VALUE;
        }
    }
}
