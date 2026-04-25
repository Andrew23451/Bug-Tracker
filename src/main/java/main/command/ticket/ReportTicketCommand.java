package main.command.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.factory.TicketFactory;
import main.fileio.input.CommandInput;
import main.fileio.input.ParamsInput;
import main.model.enums.BussinesPriority;
import main.model.enums.ExpertiseArea;
import main.model.enums.TicketType;
import main.model.ticket.Ticket;
import main.repository.TicketRepository;
import main.repository.UserRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class ReportTicketCommand implements Command {

    private final CommandInput commandInput;
    private final ParamsInput paramsInput;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public ReportTicketCommand(final CommandInput commandInput,
                               final ParamsInput paramsInput,
                               final UserRepository userRepository,
                               final TicketRepository ticketRepository) {
        this.commandInput = commandInput;
        this.paramsInput = paramsInput;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public ObjectNode execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode output;

        String executor = commandInput.getUsername();
        LocalDate timestamp = LocalDate.parse(commandInput.getTimestamp());
        String reportedBy = paramsInput.getReportedBy();
        String typeStr = paramsInput.getType();

        if (!userRepository.exists(executor)) {
            output = baseOutput(mapper);
            output.put("error", "The user " + executor + " does not exist.");
            return output;
        }

        if (!reportedBy.isEmpty() && !userRepository.exists(reportedBy)) {
            output = baseOutput(mapper);
            output.put("error", "The user " + reportedBy + " does not exist.");
            return output;
        }

        if (reportedBy.isEmpty() && !typeStr.equals("BUG")) {
            output = baseOutput(mapper);
            output.put("error", "Anonymous reports are only allowed for tickets of type BUG.");
            return output;
        }

        if (ticketRepository.isNewTestingPhase()) {
            ticketRepository.setTestingPhaseStart(timestamp);
            ticketRepository.clearNewTestingPhaseFlag();
        }

        LocalDate testingPhaseStart = ticketRepository.getTestingPhaseStart();

        if (testingPhaseStart == null) {
            if (ticketRepository.getTickets().isEmpty()) {
                ticketRepository.setTestingPhaseStart(timestamp);
                testingPhaseStart = timestamp;
            } else {
                output = baseOutput(mapper);
                output.put("error", "Tickets can only be reported during testing phases.");
                return output;
            }
        }

        if (ChronoUnit.DAYS.between(testingPhaseStart, timestamp) > 12) {
            output = baseOutput(mapper);
            output.put("error", "Tickets can only be reported during testing phases.");
            return output;
        }

        TicketType type = TicketType.valueOf(typeStr);
        ExpertiseArea expertiseArea = ExpertiseArea.valueOf(paramsInput.getExpertiseArea());

        Ticket.Builder<?> builder = TicketFactory.createBuilder(
                type,
                ticketRepository.generateId(),
                paramsInput.getTitle(),
                expertiseArea,
                timestamp
        );

        paramsInput.applyTo(builder);

        if (reportedBy == null || reportedBy.isEmpty()) {
            builder.bussinesPriority(BussinesPriority.LOW);
        } else {
            builder.reportedBy(reportedBy);
        }

        ticketRepository.save(builder.build());
        return null;
    }

    private ObjectNode baseOutput(final ObjectMapper mapper) {
        ObjectNode output = mapper.createObjectNode();
        output.put("command", "reportTicket");
        output.put("username", commandInput.getUsername());
        output.put("timestamp", commandInput.getTimestamp());
        return output;
    }
}
