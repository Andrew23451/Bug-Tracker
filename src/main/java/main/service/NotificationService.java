package main.service;

import main.model.notification.Notification;
import main.observer.MilestoneObserver;
import main.repository.MilestoneRepository;
import main.repository.NotificationRepository;
import main.repository.UserRepository;
import main.model.milestone.Milestone;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for handling milestone-related notifications.
 * Implements MilestoneObserver to receive milestone events and
 * manages notification storage and delivery.
 */
public final class NotificationService implements MilestoneObserver {
    private final UserRepository userRepository;
    private final MilestoneRepository milestoneRepository;
    private final NotificationRepository notificationRepository;

    /**
     * Constructs a new NotificationService.
     *
     * @param userRepositoryParam the user repository
     * @param milestoneRepositoryParam the milestone repository
     * @param notificationRepositoryParam the notification repository
     */
    public NotificationService(final UserRepository userRepositoryParam,
                               final MilestoneRepository milestoneRepositoryParam,
                               final NotificationRepository notificationRepositoryParam) {
        this.userRepository = userRepositoryParam;
        this.milestoneRepository = milestoneRepositoryParam;
        this.notificationRepository = notificationRepositoryParam;
    }

    @Override
    public void onMilestoneCreated(final String milestoneName,
                                   final String dueDate,
                                   final List<String> assignedDevs) {
        String message = "New milestone " + milestoneName
            + " has been created with due date " + dueDate + ".";
        saveNotifications(assignedDevs, message);
    }

    @Override
    public void onMilestoneUnBlocked(final String milestoneName,
                                     final int unblockingTicketId,
                                     final List<String> notifiedDevs) {
        String message = "Milestone " + milestoneName
            + " is now unblocked as ticket " + unblockingTicketId
            + " has been CLOSED.";
        saveNotifications(notifiedDevs, message);
    }

    @Override
    public void onMilestoneDueTomorrow(final String milestoneName,
                                       final List<String> assignedDevs) {
        String message = "Milestone " + milestoneName
            + " is due tomorrow. All unresolved tickets are now CRITICAL.";
        saveNotifications(assignedDevs, message);
    }

    @Override
    public void onMilestoneUnBlockedAfterDue(final String milestoneName,
                                             final List<String> assignedDevs) {
        String message = "Milestone " + milestoneName
            + " was unblocked after due date. All active tickets are now CRITICAL.";
        saveNotifications(assignedDevs, message);
    }

    /**
     * Gets notifications for a specific user.
     *
     * @param username the username to get notifications for
     * @return list of notification messages for the user
     */
    public List<String> getUserNotifications(final String username) {
        return notificationRepository.getNotificationsForUser(username).stream()
            .map(Notification::getMessage)
            .collect(Collectors.toList());
    }

    /**
     * Clears all notifications for a specific user.
     *
     * @param username the username to clear notifications for
     */
    public void clearUserNotifications(final String username) {
        notificationRepository.clearNotificationsForUser(username);
    }

    /**
     * Triggers notifications when a ticket is closed.
     *
     * @param ticketId the ID of the closed ticket
     * @param timestamp the timestamp when the ticket was closed
     */
    public void triggerTicketClosedNotifications(final int ticketId,
                                                 final LocalDate timestamp) {
        var milestoneOpt = milestoneRepository.getMilestones().stream()
            .filter(m -> m.getTickets().contains(ticketId))
            .findFirst();

        if (milestoneOpt.isEmpty()) {
            return;
        }

        var ticketMilestone = milestoneOpt.get();
        String milestoneName = ticketMilestone.getName();

        List<Milestone> blockedMilestones = findMilestonesBlockedBy(milestoneName);

        if (!blockedMilestones.isEmpty()) {
            List<String> allNotifiedDevs = new ArrayList<>();
            for (var blocked : blockedMilestones) {
                allNotifiedDevs.addAll(blocked.getAssignedDevs());
            }

            List<String> uniqueDevs = allNotifiedDevs.stream()
                .distinct()
                .collect(Collectors.toList());


            String message = "Milestone " + milestoneName
                + " is now unblocked as ticket " + ticketId
                + " has been CLOSED.";
            saveNotifications(uniqueDevs, message);

            for (var blocked : blockedMilestones) {
                if (blocked.getDueDate().isBefore(timestamp)) {
                    String lateMessage = "Milestone " + blocked.getName()
                        + " was unblocked after due date. All active tickets are now CRITICAL.";
                    saveNotifications(blocked.getAssignedDevs(), lateMessage);
                }
            }
        }
    }

    private void saveNotifications(final List<String> usernames, final String message) {
        LocalDate now = LocalDate.now();
        for (String username : usernames) {
            Notification notification = new Notification(username, message, now);
            notificationRepository.save(notification);
        }
    }

    private List<Milestone> findMilestonesBlockedBy(final String blockerName) {
        List<Milestone> blocked = new ArrayList<>();
        for (var m : milestoneRepository.getMilestones()) {
            if (m.getBlockingFor() != null && m.getBlockingFor().contains(blockerName)) {
                blocked.add(m);
            }
        }
        return blocked;
    }

    /**
     * Registers this service as an observer to all existing milestones.
     */
    public void registerToAllMilestones() {
        for (var milestone : milestoneRepository.getMilestones()) {
            milestone.addObserver(this);
        }
    }
}
