package main.service;

import main.model.enums.BussinesPriority;
import main.model.enums.TicketStatus;
import main.model.milestone.Milestone;
import main.repository.MilestoneRepository;
import main.repository.TicketRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Service for managing milestone-related business logic.
 * Handles milestone blocking status and priority advancement.
 */
public final class MilestoneService {
  private final MilestoneRepository milestoneRepository;
  private final TicketRepository ticketRepository;

  private static final int PRIORITY_ADVANCE_DAYS_THRESHOLD = 3;
  private static final int PRIORITY_ADVANCE_INTERVAL_DAYS = 3;

  /**
   * Constructs a new MilestoneService.
   *
   * @param milestoneRepositoryParam the milestone repository
   * @param ticketRepositoryParam the ticket repository
   */
  public MilestoneService(final MilestoneRepository milestoneRepositoryParam,
                          final TicketRepository ticketRepositoryParam) {
    this.milestoneRepository = milestoneRepositoryParam;
    this.ticketRepository = ticketRepositoryParam;
  }

  /**
   * Checks and updates the blocked status of all milestones.
   *
   * @param currentDate the current date for status evaluation
   */
  public void checkBlockedMilestones(final LocalDate currentDate) {
    for (Milestone milestone : milestoneRepository.getMilestones()) {
      boolean wasBlocked = milestone.isBlocked();

      boolean blocked = milestoneRepository.getMilestones().stream()
          .filter(m -> m.getBlockingFor().contains(milestone.getName()))
          .anyMatch(blocker -> blocker.getTickets().stream()
              .map(ticketRepository::findById)
              .flatMap(Optional::stream)
              .anyMatch(t -> t.getStatus() != TicketStatus.CLOSED)
          );

      milestone.setBlocked(blocked);

      if (wasBlocked && !blocked) {
        if (milestone.isDueTomorrow(currentDate)) {
          milestone.getTickets().stream()
              .map(ticketRepository::findById)
              .flatMap(Optional::stream)
              .filter(t -> t.getStatus() != TicketStatus.CLOSED)
              .forEach(ticket -> {
                ticket.setBussinesPriority(BussinesPriority.CRITICAL);
                ticketRepository.update(ticket);
              });
        }

        if (milestone.isPastDue(currentDate)) {
          milestone.getTickets().stream()
              .map(ticketRepository::findById)
              .flatMap(Optional::stream)
              .filter(t -> t.getStatus() != TicketStatus.CLOSED)
              .forEach(ticket -> {
                ticket.setBussinesPriority(BussinesPriority.CRITICAL);
                ticketRepository.update(ticket);
              });
        }
      }
    }
  }

  /**
   * Advances ticket priorities based on milestone age and due dates.
   *
   * @param currentDate the current date for priority calculation
   */
  public void advancePriorities(final LocalDate currentDate) {
    milestoneRepository.getMilestones().forEach(m -> {
      if (m.isBlocked()) {
        return;
      }

      long daysSinceCreation = ChronoUnit.DAYS.between(m.getCreatedAt(), currentDate);

      if (daysSinceCreation >= PRIORITY_ADVANCE_DAYS_THRESHOLD) {
        long intervals = (daysSinceCreation - PRIORITY_ADVANCE_DAYS_THRESHOLD)
            / PRIORITY_ADVANCE_INTERVAL_DAYS + 1;
        int appliedIncreases = m.getPriorityIncreasesApplied();

        if (intervals > appliedIncreases) {
          int increasesToApply = (int) (intervals - appliedIncreases);

          m.getTickets().stream()
              .map(ticketRepository::findById)
              .flatMap(Optional::stream)
              .forEach(ticket -> {
                for (int i = 0; i < increasesToApply; i++) {
                  ticket.setBussinesPriority(
                      increasePriority(ticket.getBussinesPriority())
                  );
                }
                ticketRepository.update(ticket);
              });

          m.setPriorityIncreasesApplied((int) intervals);
        }
      }

      boolean dueTomorrow = m.isDueTomorrow(currentDate);
      boolean pastDue = m.isPastDue(currentDate);

      if (dueTomorrow || pastDue) {
        m.getTickets().stream()
            .map(ticketRepository::findById)
            .flatMap(Optional::stream)
            .filter(t -> t.getStatus() != TicketStatus.CLOSED)
            .forEach(ticket -> {
              ticket.setBussinesPriority(BussinesPriority.CRITICAL);
              ticketRepository.update(ticket);
            });
      }
    });
  }

  private BussinesPriority increasePriority(final BussinesPriority current) {
    return switch (current) {
      case LOW -> BussinesPriority.MEDIUM;
      case MEDIUM -> BussinesPriority.HIGH;
      case HIGH, CRITICAL -> BussinesPriority.CRITICAL;
    };
  }
}
