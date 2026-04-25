package main.command;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.flow.StartTestingPhaseCommand;
import main.command.milestone.CreateMilestoneCommand;
import main.command.milestone.ViewMilestonesCommand;
import main.command.notification.ViewNotificationsCommand;
import main.command.report.AppStabilityReportCommand;
import main.command.report.GenerateCustomerImpactReportCommand;
import main.command.report.GeneratePerformanceReportCommand;
import main.command.report.GenerateResolutionEfficiencyReportCommand;
import main.command.report.GenerateTicketRiskReportCommand;
import main.command.search.SearchCommand;
import main.command.ticket.AddCommentCommand;
import main.command.ticket.AssignTicketCommand;
import main.command.ticket.ChangeStatusCommand;
import main.command.ticket.ReportTicketCommand;
import main.command.ticket.UndoAddCommentCommand;
import main.command.ticket.UndoAssignTicketCommand;
import main.command.ticket.UndoChangesStatusCommand;
import main.command.ticket.ViewAssignedTicketsCommand;
import main.command.ticket.ViewTicketHistoryCommand;
import main.command.ticket.ViewTicketsCommand;
import main.fileio.input.CommandInput;
import main.model.milestone.Milestone;
import main.repository.MilestoneRepository;
import main.repository.NotificationRepository;
import main.repository.TicketRepository;
import main.repository.UserRepository;
import main.service.MilestoneService;
import main.service.NotificationService;

import java.time.LocalDate;

public final class CommandInvoker {
  private final ObjectMapper mapper;
  private final UserRepository userRepository;
  private final TicketRepository ticketRepository;
  private final MilestoneRepository milestoneRepository;
  private final NotificationRepository notificationRepository;
  private final MilestoneService milestoneService;
  private final NotificationService notificationService;

  public CommandInvoker(
       final UserRepository userRepository,
       final TicketRepository ticketRepository,
       final MilestoneRepository milestoneRepository,
       final NotificationRepository notificationRepository,
       final MilestoneService milestoneService,
       final NotificationService notificationService) {
    this.mapper = new ObjectMapper();
    this.userRepository = userRepository;
    this.ticketRepository = ticketRepository;
    this.milestoneRepository = milestoneRepository;
    this.notificationService = notificationService;
    this.milestoneService = milestoneService;
    this.notificationRepository = notificationRepository;
  }

  /**
   * Executes pre-command milestone checks.
   */
  private void executePreCommandChecks(final LocalDate currentDate) {
    milestoneService.checkBlockedMilestones(currentDate);
    for (Milestone milestone : milestoneRepository.getMilestones()) {
      milestone.checkDueDate(currentDate);
    }
    milestoneService.advancePriorities(currentDate);
  }

  /**
   * Executes a single command with pre-processing.
   */
  public ObjectNode executeCommand(final CommandInput commandInput) {
    LocalDate currentDate = LocalDate.parse(commandInput.getTimestamp());
    executePreCommandChecks(currentDate);

    switch (commandInput.getCommand()) {
      case "reportTicket":
        return new ReportTicketCommand(
            commandInput, commandInput.getParams(), userRepository, ticketRepository)
            .execute();

      case "viewTickets":
        return new ViewTicketsCommand(commandInput, userRepository, ticketRepository)
            .execute();

      case "createMilestone":
        return new CreateMilestoneCommand(
            commandInput, milestoneRepository, userRepository, ticketRepository)
            .execute();

      case "addComment":
        return new AddCommentCommand(commandInput, userRepository, ticketRepository)
            .execute();

      case "undoAddComment":
        return new UndoAddCommentCommand(commandInput, userRepository, ticketRepository)
            .execute();

      case "viewMilestones":
        return new ViewMilestonesCommand(
            commandInput, userRepository, ticketRepository, milestoneRepository)
            .execute();

      case "assignTicket":
        return new AssignTicketCommand(
            commandInput, userRepository, ticketRepository, milestoneRepository)
            .execute();

      case "undoAssignTicket":
        return new UndoAssignTicketCommand(commandInput, userRepository, ticketRepository)
            .execute();

      case "viewAssignedTickets":
        return new ViewAssignedTicketsCommand(commandInput, ticketRepository)
            .execute();

      case "changeStatus":
        return new ChangeStatusCommand(
            commandInput, userRepository, ticketRepository, milestoneRepository)
            .execute();

      case "undoChangeStatus":
        return new UndoChangesStatusCommand(commandInput, userRepository, ticketRepository)
            .execute();

      case "viewTicketHistory":
        return new ViewTicketHistoryCommand(
            commandInput, userRepository, ticketRepository, milestoneRepository)
            .execute();

      case "search":
        return new SearchCommand(commandInput, userRepository, ticketRepository)
            .execute();

      case "viewNotifications":
        return new ViewNotificationsCommand(commandInput, userRepository, notificationService)
            .execute();

      case "generateCustomerImpactReport":
        return new GenerateCustomerImpactReportCommand(
            commandInput, userRepository, ticketRepository)
            .execute();

      case "generateTicketRiskReport":
        return new GenerateTicketRiskReportCommand(
            commandInput, userRepository, ticketRepository)
            .execute();

      case "generateResolutionEfficiencyReport":
        return new GenerateResolutionEfficiencyReportCommand(
            commandInput, userRepository, ticketRepository)
            .execute();

      case "appStabilityReport":
        return new AppStabilityReportCommand(commandInput, userRepository, ticketRepository)
            .execute();

      case "generatePerformanceReport":
        return new GeneratePerformanceReportCommand(
            commandInput, userRepository, ticketRepository)
            .execute();

      case "startTestingPhase":
        return new StartTestingPhaseCommand(
            commandInput, userRepository, milestoneRepository, ticketRepository)
            .execute();

      case "lostInvestors":
        return null;

      default:
        return createErrorResult(commandInput, "Unknown command");
    }
  }

  private ObjectNode createErrorResult(final CommandInput commandInput, final String errorMessage) {
    ObjectNode result = mapper.createObjectNode();
    result.put("command", commandInput.getCommand());
    result.put("error", errorMessage);
    return result;
  }
}
