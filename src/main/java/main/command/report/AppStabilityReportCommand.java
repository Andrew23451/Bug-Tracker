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

public final class AppStabilityReportCommand implements Command {
    private final CommandInput commandInput;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public AppStabilityReportCommand(final CommandInput commandInput,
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

    private double calculateImpactFinal(final double baseScore, final double maxValue) {
        double normalized = Math.min(ReportConstants.MAX_RISK_SCORE,
            (baseScore * ReportConstants.PERCENTAGE_MULTIPLIER) / maxValue);
        return Math.round(normalized * ReportConstants.ROUNDING_FACTOR)
            / ReportConstants.ROUNDING_FACTOR;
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

        output.put("command", "appStabilityReport");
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

        List<Ticket> openTickets = ticketRepository.getTickets().stream()
            .filter(ticket -> ticket.getStatus() == TicketStatus.OPEN
                || ticket.getStatus() == TicketStatus.IN_PROGRESS)
            .collect(Collectors.toList());

        int totalOpenTickets = openTickets.size();

        Map<String, Integer> openTicketsByType = new HashMap<>();
        openTicketsByType.put("BUG", 0);
        openTicketsByType.put("FEATURE_REQUEST", 0);
        openTicketsByType.put("UI_FEEDBACK", 0);

        Map<String, Integer> openTicketsByPriority = new HashMap<>();
        openTicketsByPriority.put("LOW", 0);
        openTicketsByPriority.put("MEDIUM", 0);
        openTicketsByPriority.put("HIGH", 0);
        openTicketsByPriority.put("CRITICAL", 0);

        Map<String, Double> totalRiskByType = new HashMap<>();
        totalRiskByType.put("BUG", 0.0);
        totalRiskByType.put("FEATURE_REQUEST", 0.0);
        totalRiskByType.put("UI_FEEDBACK", 0.0);

        Map<String, Double> totalImpactByType = new HashMap<>();
        totalImpactByType.put("BUG", 0.0);
        totalImpactByType.put("FEATURE_REQUEST", 0.0);
        totalImpactByType.put("UI_FEEDBACK", 0.0);

        Map<String, Integer> countByType = new HashMap<>();
        countByType.put("BUG", 0);
        countByType.put("FEATURE_REQUEST", 0);
        countByType.put("UI_FEEDBACK", 0);

        for (Ticket ticket : openTickets) {
            TicketType type = ticket.getType();
            String typeName = type.name();

            openTicketsByType.put(typeName, openTicketsByType.get(typeName) + 1);

            String priority = ticket.getBussinesPriority().name();
            openTicketsByPriority.put(priority, openTicketsByPriority.get(priority) + 1);

            double riskBaseScore = ticket.calculateRisk();
            double riskMaxValue = getMaxRiskValueForTicketType(type);
            double finalRisk = calculateRiskFinal(riskBaseScore, riskMaxValue);

            double impactBaseScore = ticket.calculateImpact();
            double impactMaxValue = getMaxImpactValueForTicketType(type);
            double finalImpact = calculateImpactFinal(impactBaseScore, impactMaxValue);

            totalRiskByType.put(typeName, totalRiskByType.get(typeName) + finalRisk);
            totalImpactByType.put(typeName, totalImpactByType.get(typeName) + finalImpact);
            countByType.put(typeName, countByType.get(typeName) + 1);
        }

        Map<String, String> riskByType = new HashMap<>();
        Map<String, Double> impactByType = new HashMap<>();

        for (String type : new String[]{"BUG", "FEATURE_REQUEST", "UI_FEEDBACK"}) {
            int count = countByType.get(type);

            double avgRisk = (count > 0) ? totalRiskByType.get(type)
                / count : ReportConstants.DEFAULT_AVERAGE;
            riskByType.put(type, getRiskQualification(avgRisk));

            double avgImpact = (count > 0)
                ? Math.round((totalImpactByType.get(type) / count)
                * ReportConstants.ROUNDING_FACTOR)
                / ReportConstants.ROUNDING_FACTOR
                : ReportConstants.DEFAULT_AVERAGE;
            impactByType.put(type, avgImpact);
        }

        String appStability = determineAppStability(openTickets, riskByType, impactByType);

        ObjectNode reportNode = mapper.createObjectNode();
        reportNode.put("totalOpenTickets", totalOpenTickets);

        ObjectNode ticketsByTypeNode = mapper.createObjectNode();
        ticketsByTypeNode.put("BUG", openTicketsByType.get("BUG"));
        ticketsByTypeNode.put("FEATURE_REQUEST", openTicketsByType.get("FEATURE_REQUEST"));
        ticketsByTypeNode.put("UI_FEEDBACK", openTicketsByType.get("UI_FEEDBACK"));
        reportNode.set("openTicketsByType", ticketsByTypeNode);

        ObjectNode ticketsByPriorityNode = mapper.createObjectNode();
        ticketsByPriorityNode.put("LOW", openTicketsByPriority.get("LOW"));
        ticketsByPriorityNode.put("MEDIUM", openTicketsByPriority.get("MEDIUM"));
        ticketsByPriorityNode.put("HIGH", openTicketsByPriority.get("HIGH"));
        ticketsByPriorityNode.put("CRITICAL", openTicketsByPriority.get("CRITICAL"));
        reportNode.set("openTicketsByPriority", ticketsByPriorityNode);

        ObjectNode riskByTypeNode = mapper.createObjectNode();
        riskByTypeNode.put("BUG", riskByType.get("BUG"));
        riskByTypeNode.put("FEATURE_REQUEST", riskByType.get("FEATURE_REQUEST"));
        riskByTypeNode.put("UI_FEEDBACK", riskByType.get("UI_FEEDBACK"));
        reportNode.set("riskByType", riskByTypeNode);

        ObjectNode impactByTypeNode = mapper.createObjectNode();
        impactByTypeNode.put("BUG", impactByType.get("BUG"));
        impactByTypeNode.put("FEATURE_REQUEST", impactByType.get("FEATURE_REQUEST"));
        impactByTypeNode.put("UI_FEEDBACK", impactByType.get("UI_FEEDBACK"));
        reportNode.set("impactByType", impactByTypeNode);

        reportNode.put("appStability", appStability);
        output.set("report", reportNode);

        return output;
    }

    private double getMaxRiskValueForTicketType(final TicketType type) {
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

    private double getMaxImpactValueForTicketType(final TicketType type) {
        if (type == TicketType.BUG) {
            return TicketTypeConstants.BUG_IMPACT_MAX_VALUE;
        }
        return TicketTypeConstants.DEFAULT_IMPACT_MAX_VALUE;
    }

    private String determineAppStability(final List<Ticket> openTickets,
                                         final Map<String, String> riskByType,
                                         final Map<String, Double> impactByType) {
        if (openTickets.isEmpty()) {
            return "STABLE";
        }

        for (String risk : riskByType.values()) {
            if (risk.equals("SIGNIFICANT") || risk.equals("MAJOR")) {
                return "UNSTABLE";
            }
        }

        boolean allNegligible = riskByType.values().stream()
            .allMatch(risk -> risk.equals("NEGLIGIBLE"));

        boolean allImpactBelow50 = impactByType.values().stream()
            .allMatch(impact -> impact < ReportConstants.IMPACT_STABILITY_THRESHOLD);

        if (allNegligible && allImpactBelow50) {
            return "STABLE";
        }

        return "PARTIALLY STABLE";
    }
}
