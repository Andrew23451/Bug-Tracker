package main.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Subject class in the Observer pattern for milestone-related events.
 * Maintains a list of observers and notifies them of milestone events.
 * This class is designed for extension by subclasses that need to
 * trigger milestone notifications.
 */
public class MilestoneSubject {
    private final List<MilestoneObserver> observers = new ArrayList<>();

    /**
     * Adds an observer to be notified of milestone events.
     *
     * @param observer the observer to add
     */
    public void addObserver(final MilestoneObserver observer) {
        observers.add(observer);
    }

    /**
     * Notifies all observers that a milestone is due tomorrow.
     * This method is protected to be called by subclasses.
     *
     * @param milestoneName the name of the milestone
     * @param assignedDevs list of developers assigned to the milestone
     */
    protected void notifyMilestoneDueTomorrow(final String milestoneName,
                                              final List<String> assignedDevs) {
        for (MilestoneObserver observer : observers) {
            observer.onMilestoneDueTomorrow(milestoneName, assignedDevs);
        }
    }

    /**
     * Notifies all observers that a milestone was unblocked after its due date.
     * This method is protected to be called by subclasses.
     *
     * @param milestoneName the name of the milestone
     * @param assignedDevs list of developers assigned to the milestone
     */
    protected void notifyMilestoneUnBlockedAfterDue(final String milestoneName,
                                                    final List<String> assignedDevs) {
        for (MilestoneObserver observer : observers) {
            observer.onMilestoneUnBlockedAfterDue(milestoneName, assignedDevs);
        }
    }
}
