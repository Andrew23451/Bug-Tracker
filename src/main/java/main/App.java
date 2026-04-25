package main;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import main.command.CommandInvoker;
import main.fileio.input.CommandInput;
import main.fileio.input.InputLoader;
import main.model.user.User;
import main.repository.MilestoneRepository;
import main.repository.NotificationRepository;
import main.repository.TicketRepository;
import main.repository.UserRepository;
import main.service.MilestoneService;
import main.service.NotificationService;
import main.service.PerformanceScoreRegistry;

/**
 * main.App represents the main application logic that processes input commands, generates outputs,
 * and writes them to a file
 */
public final class App {
  private App() { }

  private static final String INPUT_USERS_FIELD = "input/database/users.json";

  private static final ObjectWriter WRITER = new ObjectMapper().writer().withDefaultPrettyPrinter();

  /**
   * Runs the application: reads commands from an input file, processes them, generates results, and
   * writes them to an output file
   *
   * @param inputPath path to the input file containing commands
   * @param outputPath path to the file where results should be written
   */
  public static void run(final String inputPath, final String outputPath) throws IOException {
    // feel free to change this if needed
    // however keep 'outputs' variable name to be used for writing

    /*
        TODO 1 :
        Load initial user data and commands. we strongly recommend using jackson library.
        you can use the reading from hw1 as a reference.
        however you can use some of the more advanced features of
        jackson library, available here: https://www.baeldung.com/jackson-annotations
    */
    ObjectMapper mapper = new ObjectMapper();
    ObjectReader reader = mapper.readerForListOf(User.class);
    List<User> users = reader.readValue(new File(INPUT_USERS_FIELD));
    PerformanceScoreRegistry.getInstance().clear();

    UserRepository repository = new UserRepository(users);
    TicketRepository ticketRepository = new TicketRepository();
    MilestoneRepository milestoneRepository = new MilestoneRepository();
    NotificationRepository notificationRepository = new NotificationRepository();
    MilestoneService milestoneService = new MilestoneService(milestoneRepository, ticketRepository);
    NotificationService notificationService =
        new NotificationService(repository, milestoneRepository, notificationRepository);
    milestoneRepository.setNotificationService(notificationService);
    InputLoader inputLoader = new InputLoader(inputPath);
    List<CommandInput> commands = inputLoader.getCommands();
    List<ObjectNode> outputs = new ArrayList<>();
    notificationService.registerToAllMilestones();

    // TODO 2: process commands.
    CommandInvoker commandInvoker = new CommandInvoker(
        repository,
        ticketRepository,
        milestoneRepository,
        notificationRepository,
        milestoneService,
        notificationService
    );

    // TODO 3: create objectnodes for output, add them to outputs list.
    for (CommandInput commandInput : commands) {
      if ("lostInvestors".equals(commandInput.getCommand())) {
        break;
      }
      ObjectNode result = commandInvoker.executeCommand(commandInput);
      if (result != null) {
        outputs.add(result);
      }
    }

    // DO NOT CHANGE THIS SECTION IN ANY WAY
    try {
      File outputFile = new File(outputPath);
      outputFile.getParentFile().mkdirs();
      WRITER.withDefaultPrettyPrinter().writeValue(outputFile, outputs);
    } catch (IOException e) {
      System.out.println("error writing to output file: " + e.getMessage());
    }
  }
}
