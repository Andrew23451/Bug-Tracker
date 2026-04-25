package main.model.milestone;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import main.observer.MilestoneSubject;

/**
 * Represents a milestone in the system, which groups related tickets
 * and has a due date. Milestones can be blocked by other milestones
 * and can have assigned developers.
 */
@Getter
@Setter
public final class Milestone extends MilestoneSubject {
    private final String name;
    private final List<String> blockingFor;
    private final LocalDate dueDate;
    private final List<Integer> tickets;
    private final List<String> assignedDevs;
    private boolean blocked;
    private final LocalDate createdAt;
    private String createdBy;
    private boolean completed = false;
    private int priorityIncreasesApplied = 0;

    /**
     * Constructs a new Milestone.
     *
     * @param milestoneName the name of the milestone
     * @param blockingList the list of milestones this milestone is blocking
     * @param dueDateParam the due date of the milestone
     * @param ticketsList the list of ticket IDs in this milestone
     * @param assignedDevelopers the list of assigned developers
     * @param createdDate the creation date
     * @param createdByUser the user who created the milestone
     */
    public Milestone(final String milestoneName,
                     final List<String> blockingList,
                     final LocalDate dueDateParam,
                     final List<Integer> ticketsList,
                     final List<String> assignedDevelopers,
                     final LocalDate createdDate,
                     final String createdByUser) {
        this.name = milestoneName;
        this.blockingFor = blockingList != null ? blockingList : new ArrayList<>();
        this.dueDate = dueDateParam;
        this.tickets = ticketsList != null ? ticketsList : new ArrayList<>();
        this.assignedDevs = assignedDevelopers != null
            ? assignedDevelopers : new ArrayList<>();
        this.blocked = false;
        this.createdAt = createdDate;
        this.createdBy = createdByUser != null ? createdByUser : "unknown";
    }

    /**
     * Checks if the milestone is due tomorrow and notifies if needed.
     *
     * @param currentDate the current date to check against
     */
    public void checkDueDate(final LocalDate currentDate) {
        long daysUntilDue = ChronoUnit.DAYS.between(currentDate, dueDate) + 1;
        if (daysUntilDue == 2) {
            notifyMilestoneDueTomorrow(name, this.assignedDevs);
        }
    }

    /**
     * Notifies that this milestone was unblocked.
     *
     * @param unblockingTicketId the ID of the ticket that unblocked this milestone
     * @param currentDate the current date
     */
    public void notifyWasUnblocked(final int unblockingTicketId,
                                   final LocalDate currentDate) {
        if (dueDate.isBefore(currentDate)) {
            notifyMilestoneUnBlockedAfterDue(name, this.assignedDevs);
        }
    }

    /**
     * Checks if the milestone is due tomorrow.
     *
     * @param currentDate the current date to check against
     * @return true if the milestone is due tomorrow, false otherwise
     */
    public boolean isDueTomorrow(final LocalDate currentDate) {
        return currentDate.plusDays(1).isEqual(dueDate);
    }

    /**
     * Checks if the milestone is past its due date.
     *
     * @param currentDate the current date to check against
     * @return true if the milestone is past due, false otherwise
     */
    public boolean isPastDue(final LocalDate currentDate) {
        return currentDate.isAfter(dueDate);
    }

    /**
     * Calculates the number of days until the milestone is due.
     *
     * @param currentDate the current date to calculate from
     * @return number of days until due (positive) or overdue (negative)
     */
    public long daysUntilDue(final LocalDate currentDate) {
        return ChronoUnit.DAYS.between(currentDate, dueDate) + 1;
    }
}
