package main.command.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.constants.ReportConstants;
import main.constants.SeniorityConstants;
import main.constants.TicketTypeConstants;
import main.fileio.input.CommandInput;
import main.model.enums.Seniority;
import main.model.enums.TicketType;
import main.model.history.TicketAction;
import main.model.ticket.Ticket;
import main.model.user.Developer;
import main.model.user.Manager;
import main.model.user.User;
import main.repository.TicketRepository;
import main.repository.UserRepository;
import main.service.PerformanceScoreRegistry;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class GeneratePerformanceReportCommand implements Command {
    private final CommandInput commandInput;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public GeneratePerformanceReportCommand(final CommandInput commandInput,
                                            final UserRepository userRepository,
                                            final TicketRepository ticketRepository) {
        this.commandInput = commandInput;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    private double getSeniorityBonus(final Seniority seniority) {
        switch (seniority) {
            case JUNIOR:
                return SeniorityConstants.JUNIOR_BONUS;
            case MID:
                return SeniorityConstants.MID_BONUS;
            case SENIOR:
                return SeniorityConstants.SENIOR_BONUS;
            default:
                return ReportConstants.DEFAULT_BONUS;
        }
    }

    private LocalDate findResolvedDate(final Ticket ticket) {
        if (ticket.getActions() == null) {
            return null;
        }

        for (TicketAction action : ticket.getActions()) {
            if ("STATUS_CHANGED".equals(action.getAction())
                && "RESOLVED".equals(action.getTo())) {
                return action.getTimestamp();
            }
        }

        return null;
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode output = mapper.createObjectNode();
        String managerUsername = commandInput.getUsername();

        output.put("command", "generatePerformanceReport");
        output.put("username", managerUsername);
        output.put("timestamp", commandInput.getTimestamp());

        if (!userRepository.exists(managerUsername)) {
            output.put("error", "The user " + managerUsername + " does not exist");
            return output;
        }

        User managerUser = userRepository.get(managerUsername);
        if (!managerUser.isManager()) {
            output.put("error", "The user " + managerUsername + " is not a manager");
            return output;
        }

        Manager manager = (Manager) managerUser;
        List<String> subordinateUsernames = manager.getSubordinates();

        if (subordinateUsernames == null) {
            output.set("report", mapper.createArrayNode());
            return output;
        }

        PerformanceScoreRegistry registry = PerformanceScoreRegistry.getInstance();
        registry.clear();

        LocalDate reportDate = LocalDate.parse(commandInput.getTimestamp());
        YearMonth previousMonth = YearMonth.from(reportDate).minusMonths(1);
        LocalDate startDate = previousMonth.atDay(1);
        LocalDate endDate = previousMonth.atEndOfMonth();

        List<Developer> developers = subordinateUsernames.stream()
            .map(username -> userRepository.get(username))
            .filter(user -> user != null && user.isDeveloper())
            .map(user -> (Developer) user)
            .sorted(Comparator.comparing(Developer::getUsername))
            .collect(Collectors.toList());

        ArrayNode reportArray = mapper.createArrayNode();

        for (Developer developer : developers) {
            String devUsername = developer.getUsername();

            List<Ticket> developerResolvedTickets = ticketRepository.getTickets().stream()
                .filter(ticket -> {
                    LocalDate resolvedDate = findResolvedDate(ticket);
                    return resolvedDate != null
                        && !resolvedDate.isBefore(startDate)
                        && !resolvedDate.isAfter(endDate);
                })
                .filter(ticket -> devUsername.equals(ticket.getAssignedTo()))
                .collect(Collectors.toList());

            int resolvedTickets = developerResolvedTickets.size();

            if (resolvedTickets == 0) {
                ObjectNode devReport = mapper.createObjectNode();
                devReport.put("username", devUsername);
                devReport.put("closedTickets", 0);
                devReport.put("averageResolutionTime", ReportConstants.DEFAULT_RESOLUTION_TIME);
                devReport.put("performanceScore", ReportConstants.DEFAULT_PERFORMANCE_SCORE);
                devReport.put("seniority", developer.getSeniorityEnum().name());
                reportArray.add(devReport);
                registry.updateScore(devUsername, ReportConstants.DEFAULT_PERFORMANCE_SCORE);
                continue;
            }

            int bugTickets = 0;
            int featureTickets = 0;
            int uiTickets = 0;
            int highPriorityTickets = -1;
            double totalResolutionTime = 0.0;

            for (Ticket ticket : developerResolvedTickets) {
                if (ticket.getType() == TicketType.BUG) {
                    bugTickets++;
                } else if (ticket.getType() == TicketType.FEATURE_REQUEST) {
                    featureTickets++;
                } else if (ticket.getType() == TicketType.UI_FEEDBACK) {
                    uiTickets++;
                }

                String priority = ticket.getBussinesPriority().name();
                boolean isHighPriority = priority.equals("HIGH") || priority.equals("CRITICAL");
                if (isHighPriority) {
                    highPriorityTickets++;
                }

                LocalDate resolvedDate = findResolvedDate(ticket);
                long daysBetween = 0;
                if (ticket.getAssignedAt() != null && resolvedDate != null) {
                    daysBetween = ChronoUnit.DAYS.between(ticket.getAssignedAt(), resolvedDate);
                    totalResolutionTime += daysBetween;
                }
            }

            double averageResolutionTime = (totalResolutionTime / resolvedTickets)
                + ReportConstants.DAYS_OFFSET;

            double performanceScore = calculatePerformanceScore(
                developer.getSeniorityEnum(),
                resolvedTickets,
                bugTickets,
                featureTickets,
                uiTickets,
                highPriorityTickets,
                averageResolutionTime
            );

            double roundedScore = Math.round(performanceScore * ReportConstants.ROUNDING_FACTOR)
                / ReportConstants.ROUNDING_FACTOR;
            registry.updateScore(devUsername, roundedScore);

            ObjectNode devReport = mapper.createObjectNode();
            devReport.put("username", devUsername);
            devReport.put("closedTickets", resolvedTickets);
            devReport.put("averageResolutionTime",
                Math.round(averageResolutionTime * ReportConstants.ROUNDING_FACTOR)
                    / ReportConstants.ROUNDING_FACTOR);
            devReport.put("performanceScore", roundedScore);
            devReport.put("seniority", developer.getSeniorityEnum().name());
            reportArray.add(devReport);
        }

        output.set("report", reportArray);
        return output;
    }

    private double calculatePerformanceScore(final Seniority seniority,
                                             final int resolvedTickets,
                                             final int bugTickets,
                                             final int featureTickets,
                                             final int uiTickets,
                                             final int highPriorityTickets,
                                             final double averageResolutionTime) {
        double baseScore = ReportConstants.DEFAULT_MIN_SCORE;
        double seniorityBonus = getSeniorityBonus(seniority);

        switch (seniority) {
            case JUNIOR:
                double diversityFactor = ticketDiversityFactor(bugTickets,
                    featureTickets, uiTickets);
                baseScore = Math.max(ReportConstants.DEFAULT_MIN_SCORE,
                    SeniorityConstants.JUNIOR_RESOLVED_MULTIPLIER
                        * resolvedTickets - diversityFactor);
                break;

            case MID:
                baseScore = Math.max(ReportConstants.DEFAULT_MIN_SCORE,
                    SeniorityConstants.MID_RESOLVED_MULTIPLIER * resolvedTickets
                        + SeniorityConstants.MID_HIGH_PRIORITY_MULTIPLIER
                        * highPriorityTickets
                        - SeniorityConstants.MID_RESOLUTION_TIME_MULTIPLIER
                        * averageResolutionTime);
                break;

            case SENIOR:
                baseScore = Math.max(ReportConstants.DEFAULT_MIN_SCORE,
                    SeniorityConstants.SENIOR_RESOLVED_MULTIPLIER * resolvedTickets
                        + SeniorityConstants.SENIOR_HIGH_PRIORITY_MULTIPLIER * highPriorityTickets
                        - SeniorityConstants.SENIOR_RESOLUTION_TIME_MULTIPLIER * averageResolutionTime);
                break;
            default:
                baseScore = ReportConstants.DEFAULT_MIN_SCORE;
                break;
        }

        double finalScore = baseScore + seniorityBonus;
        return Math.round(finalScore * ReportConstants.ROUNDING_FACTOR)
            / ReportConstants.ROUNDING_FACTOR;
    }

    private double averageResolvedTicketType(final int bug,
                                             final int feature,
                                             final int ui) {
        return (bug + feature + ui) / TicketTypeConstants.TICKET_TYPE_COUNT;
    }

    private double standardDeviation(final int bug,
                                     final int feature,
                                     final int ui) {
        double mean = averageResolvedTicketType(bug, feature, ui);
        double variance = (Math.pow(bug - mean, 2)
            + Math.pow(feature - mean, 2)
            + Math.pow(ui - mean, 2)) / TicketTypeConstants.TICKET_TYPE_COUNT;
        return Math.sqrt(variance);
    }

    private double ticketDiversityFactor(final int bug,
                                         final int feature,
                                         final int ui) {
        double mean = averageResolvedTicketType(bug, feature, ui);

        if (mean == 0.0) {
            return 0.0;
        }

        double std = standardDeviation(bug, feature, ui);
        return std / mean;
    }
}
