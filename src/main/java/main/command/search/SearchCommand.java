package main.command.search;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.command.Command;
import main.fileio.input.CommandInput;
import main.model.ticket.Ticket;
import main.model.user.Developer;
import main.model.user.User;
import main.repository.TicketRepository;
import main.repository.UserRepository;
import main.service.PerformanceScoreRegistry;
import main.service.SearchService;
import main.service.SearchService.SearchResult;

public final class SearchCommand implements Command {
  private final CommandInput commandInput;
  private final UserRepository userRepository;
  private final TicketRepository ticketRepository;
  private final SearchService searchService;

  public SearchCommand(
      final CommandInput commandInput,
      final UserRepository userRepository,
      final TicketRepository ticketRepository) {
    this.commandInput = commandInput;
    this.userRepository = userRepository;
    this.ticketRepository = ticketRepository;
    this.searchService = new SearchService(ticketRepository, userRepository);
  }

  @Override
  public ObjectNode execute() {
    ObjectMapper mapper = new ObjectMapper();
    ObjectNode output = mapper.createObjectNode();
    String username = commandInput.getUsername();

    output.put("command", "search");
    output.put("username", username);
    output.put("timestamp", commandInput.getTimestamp());

    if (!userRepository.exists(username)) {
      output.put("error", "User " + username + " does not exist.");
      return output;
    }

    User user = userRepository.get(username);
    SearchResult result = searchService.search(user, commandInput.getFilters());

    if (commandInput.getFilters() != null
        && commandInput.getFilters().getSearchType() != null) {
      output.put("searchType", commandInput.getFilters().getSearchType());
    } else {
      output.put("searchType", "TICKET");
    }

    ArrayNode resultsNode = mapper.createArrayNode();
    PerformanceScoreRegistry registry = PerformanceScoreRegistry.getInstance();

    if ("DEVELOPER".equalsIgnoreCase(result.getSearchType())) {
      for (Developer dev : result.getDevelopers()) {
        ObjectNode devNode = mapper.createObjectNode();
        devNode.put("username", dev.getUsername());
        devNode.put("expertiseArea", dev.getExpertiseArea());
        devNode.put("seniority", dev.getSeniority());

        double score = registry.getScore(dev.getUsername());
        devNode.put("performanceScore", score);

        devNode.put("hireDate", dev.getHireDate());
        resultsNode.add(devNode);
      }
    } else {
      for (Ticket ticket : result.getTickets()) {
        ObjectNode ticketNode = mapper.createObjectNode();
        ticketNode.put("id", ticket.getId());
        ticketNode.put("type", ticket.getType().toString());
        ticketNode.put("title", ticket.getTitle());
        ticketNode.put("businessPriority", ticket.getBussinesPriority().toString());
        ticketNode.put("status", ticket.getStatus().toString());
        ticketNode.put("createdAt", ticket.getCreatedAt().toString());

        if (ticket.getSolvedAt() != null) {
          ticketNode.put("solvedAt", ticket.getSolvedAt().toString());
        } else {
          ticketNode.put("solvedAt", "");
        }

        ticketNode.put("reportedBy", ticket.getReportedBy());

        ArrayNode matchingWordsNode = mapper.createArrayNode();
        if (user.isManager()) {
          if (result.getMatchingWords().containsKey(ticket.getId())) {
            result.getMatchingWords()
                .get(ticket.getId())
                .forEach(matchingWordsNode::add);
          }
          ticketNode.set("matchingWords", matchingWordsNode);
        }

        resultsNode.add(ticketNode);
      }
    }

    output.set("results", resultsNode);
    return output;
  }
}
