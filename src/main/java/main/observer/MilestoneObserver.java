package main.observer;

import java.util.List;

/**
 * Interface for observing milestone-related events.
 * Implementations can react to milestone lifecycle events.
 */
public interface MilestoneObserver {

    /**
     * Called when a new milestone is created.
     *
     * @param milestoneName the name of the created milestone
     * @param dueDate the due date of the milestone
     * @param assignedDevs list of developers assigned to the milestone
     */
    void onMilestoneCreated(String milestoneName, String dueDate, List<String> assignedDevs);

    /**
     * Called when a milestone is unblocked.
     *
     * @param milestoneName the name of the unblocked milestone
     * @param unblockingTicketId the ID of the ticket that unblocked the milestone
     * @param notifiedDevs list of developers to be notified
     */
    void onMilestoneUnBlocked(String milestoneName, int unblockingTicketId,
                              List<String> notifiedDevs);

    /**
     * Called when a milestone is due tomorrow.
     *
     * @param milestoneName the name of the milestone
     * @param assignedDevs list of developers assigned to the milestone
     */
    void onMilestoneDueTomorrow(String milestoneName, List<String> assignedDevs);

    /**
     * Called when a milestone is unblocked after its due date.
     *
     * @param milestoneName the name of the milestone
     * @param assignedDevs list of developers assigned to the milestone
     */
    void onMilestoneUnBlockedAfterDue(String milestoneName, List<String> assignedDevs);
}
