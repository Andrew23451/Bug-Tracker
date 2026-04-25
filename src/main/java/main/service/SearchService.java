package main.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import main.fileio.input.FiltersInput;
import main.model.enums.BussinesPriority;
import main.model.enums.ExpertiseArea;
import main.model.enums.TicketType;
import main.model.ticket.Ticket;
import main.model.user.Developer;
import main.model.user.Manager;
import main.model.user.User;
import main.repository.TicketRepository;
import main.repository.UserRepository;
import main.visitor.filter.AvailableForAssignmentFilter;
import main.visitor.filter.BusinessPriorityFilter;
import main.visitor.filter.CreatedAfterFilter;
import main.visitor.filter.CreatedAtFilter;
import main.visitor.filter.CreatedBeforeFilter;
import main.visitor.filter.ExpertiseAreaFilter;
import main.visitor.filter.KeywordsFilter;
import main.visitor.filter.PerformanceScoreFilter;
import main.visitor.SearchFilterVisitor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.stream.Collectors;
import main.visitor.filter.SeniorityFilter;
import main.visitor.filter.TypeFilter;

@Getter
public final class SearchService {
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public SearchService(final TicketRepository ticketRepositoryParam,
                         final UserRepository userRepositoryParam) {
        this.ticketRepository = ticketRepositoryParam;
        this.userRepository = userRepositoryParam;
    }

    public SearchResult search(final User userParam, final FiltersInput filtersInputParam) {
        if (filtersInputParam == null || filtersInputParam.getSearchType() == null) {
            return new SearchResult(Collections.emptyList(),
                Collections.emptyList(),
                "TICKET",
                new HashMap<>());
        }

        List<SearchFilterVisitor> filters = buildFilters(filtersInputParam, userParam);

        if ("DEVELOPER".equalsIgnoreCase(filtersInputParam.getSearchType())) {
            return searchDevelopers(userParam, filters);
        } else {
            return searchTickets(userParam, filters, filtersInputParam);
        }
    }

    private SearchResult searchDevelopers(final User userParam,
                                          final List<SearchFilterVisitor> filters) {
        if (!userParam.isManager()) {
            return new SearchResult(Collections.emptyList(),
                Collections.emptyList(),
                "DEVELOPER",
                new HashMap<>());
        }

        Manager manager = (Manager) userParam;
        List<String> subordinateUsernames = manager.getSubordinates();

        List<Developer> filteredDevelopers = userRepository.getAll().stream()
            .filter(u -> u.isDeveloper())
            .map(u -> (Developer) u)
            .filter(dev -> subordinateUsernames.contains(dev.getUsername()))
            .filter(dev -> filters.stream()
                .allMatch(filter -> dev.accept(filter)))
            .sorted(Comparator.comparing(Developer::getUsername))
            .collect(Collectors.toList());

        return new SearchResult(Collections.emptyList(),
            filteredDevelopers,
            "DEVELOPER",
            new HashMap<>());
    }

    private SearchResult searchTickets(final User userParam,
                                       final List<SearchFilterVisitor> filters,
                                       final FiltersInput filtersInputParam) {
        List<Ticket> ticketsToSearch;

        if (userParam.isManager()) {
            ticketsToSearch = ticketRepository.getTickets();
        } else if (userParam.isDeveloper()) {
            Developer dev = (Developer) userParam;
            ticketsToSearch = dev.getVisibleTickets(ticketRepository.getTickets());
        } else {
            return new SearchResult(Collections.emptyList(),
                Collections.emptyList(),
                "TICKET",
                new HashMap<>());
        }

        List<Ticket> filteredTickets = ticketsToSearch.stream()
            .filter(ticket -> filters.stream()
                .allMatch(filter -> ticket.accept(filter)))
            .sorted(Comparator.comparing(Ticket::getCreatedAt)
                .thenComparing(Ticket::getId))
            .collect(Collectors.toList());

        Map<Integer, List<String>> matchingWordsMap = new HashMap<>();
        if (filtersInputParam.getKeywords() != null
            && !filtersInputParam.getKeywords().isEmpty()) {
            for (Ticket ticket : filteredTickets) {
                List<String> matchingWords = findMatchingWords(ticket,
                    filtersInputParam.getKeywords());
                if (!matchingWords.isEmpty()) {
                    matchingWordsMap.put(ticket.getId(), matchingWords);
                }
            }
        }

        return new SearchResult(filteredTickets,
            Collections.emptyList(),
            "TICKET",
            matchingWordsMap);
    }

    private List<SearchFilterVisitor> buildFilters(final FiltersInput filtersInputParam,
                                                   final User userParam) {
        List<SearchFilterVisitor> filters = new ArrayList<>();

        if (filtersInputParam == null) {
            return filters;
        }

        String searchType = filtersInputParam.getSearchType();
        boolean isTicketSearch = searchType == null
            || "TICKET".equalsIgnoreCase(searchType);
        boolean isDeveloperSearch = "DEVELOPER".equalsIgnoreCase(searchType);

        if (isTicketSearch) {
            if (filtersInputParam.getBusinessPriority() != null) {
                try {
                    BussinesPriority priority = BussinesPriority.valueOf(
                        filtersInputParam.getBusinessPriority()
                    );
                    filters.add(new BusinessPriorityFilter(priority));
                } catch (IllegalArgumentException e) { }
            }

            if (filtersInputParam.getType() != null) {
                try {
                    TicketType type = TicketType.valueOf(filtersInputParam.getType());
                    filters.add(new TypeFilter(type));
                } catch (IllegalArgumentException e) { }
            }

            if (filtersInputParam.getCreatedBefore() != null) {
                try {
                    LocalDate date = LocalDate.parse(filtersInputParam.getCreatedBefore());
                    filters.add(new CreatedBeforeFilter(date));
                } catch (Exception e) { }
            }

            if (filtersInputParam.getCreatedAfter() != null) {
                try {
                    LocalDate date = LocalDate.parse(filtersInputParam.getCreatedAfter());
                    filters.add(new CreatedAfterFilter(date));
                } catch (Exception e) { }
            }

            if (filtersInputParam.getCreatedAt() != null) {
                try {
                    LocalDate date = LocalDate.parse(filtersInputParam.getCreatedAt());
                    filters.add(new CreatedAtFilter(date));
                } catch (Exception e) { }
            }

            if (userParam.isDeveloper()
                && filtersInputParam.getAvailableForAssignment() != null) {
                boolean available = filtersInputParam.getAvailableForAssignment();
                if (available) {
                    filters.add(new AvailableForAssignmentFilter((Developer) userParam));
                }
            }

            if (userParam.isManager() && filtersInputParam.getKeywords() != null
                && !filtersInputParam.getKeywords().isEmpty()) {
                filters.add(new KeywordsFilter(filtersInputParam.getKeywords()));
            }
        }

        if (isDeveloperSearch && userParam.isManager()) {
            if (filtersInputParam.getExpertiseArea() != null) {
                try {
                    ExpertiseArea area = ExpertiseArea.valueOf(
                        filtersInputParam.getExpertiseArea());
                    filters.add(new ExpertiseAreaFilter(area));
                } catch (IllegalArgumentException e) { }
            }

            if (filtersInputParam.getSeniority() != null) {
                filters.add(new SeniorityFilter(filtersInputParam.getSeniority()));
            }

            if (filtersInputParam.getPerformanceScoreAbove() != null) {
                filters.add(new PerformanceScoreFilter(
                    filtersInputParam.getPerformanceScoreAbove(),
                    null
                ));
            }

            if (filtersInputParam.getPerformanceScoreBelow() != null) {
                filters.add(new PerformanceScoreFilter(
                    null,
                    filtersInputParam.getPerformanceScoreBelow()
                ));
            }
        }

        return filters;
    }

    private List<String> findMatchingWords(final Ticket ticket,
                                           final List<String> keywords) {
        if (keywords == null || keywords.isEmpty()) {
            return Collections.emptyList();
        }

        String searchText = (ticket.getTitle() + " "
            + (ticket.getDescription() != null ? ticket.getDescription() : ""))
            .toLowerCase();

        return keywords.stream()
            .filter(keyword -> !keyword.trim().isEmpty())
            .filter(keyword -> searchText.contains(keyword.toLowerCase()))
            .sorted()
            .collect(Collectors.toList());
    }

    @Getter
    public static final class SearchResult {
        private final List<Ticket> tickets;
        private final List<Developer> developers;
        private final String searchType;
        private final Map<Integer, List<String>> matchingWords;

        public SearchResult(final List<Ticket> ticketsList,
                            final List<Developer> developersList,
                            final String searchTypeParam,
                            final Map<Integer, List<String>> matchingWordsMap) {
            this.tickets = ticketsList;
            this.developers = developersList;
            this.searchType = searchTypeParam;
            this.matchingWords = matchingWordsMap != null
                ? matchingWordsMap : new HashMap<>();
        }

        public List<Ticket> getTickets() {
            return Collections.unmodifiableList(tickets);
        }

        public List<Developer> getDevelopers() {
            return Collections.unmodifiableList(developers);
        }

        public Map<Integer, List<String>> getMatchingWords() {
            return Collections.unmodifiableMap(matchingWords);
        }
    }
}
