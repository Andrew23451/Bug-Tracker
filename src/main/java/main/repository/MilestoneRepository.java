package main.repository;

import main.model.milestone.Milestone;
import main.service.NotificationService;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

/**
 * Repository class for managing Milestone entities.
 * Provides methods for adding, retrieving, and querying milestones.
 * This class is designed to be a concrete implementation and should not be extended.
 */
@Getter
@Setter
public final class MilestoneRepository {
    private final List<Milestone> milestones;
    private NotificationService notificationService;

    /**
     * Constructs a new empty MilestoneRepository.
     */
    public MilestoneRepository() {
        this.milestones = new ArrayList<>();
    }

    /**
     * Adds a milestone to the repository and notifies observers.
     *
     * @param milestone the milestone to add
     */
    public void addMilestone(final Milestone milestone) {
        milestones.add(milestone);
        if (notificationService != null) {
            milestone.addObserver(notificationService);
        }

        notificationService.onMilestoneCreated(
            milestone.getName(),
            milestone.getDueDate().toString(),
            milestone.getAssignedDevs()
        );
    }
}
