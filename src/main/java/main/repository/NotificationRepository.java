package main.repository;

import main.model.notification.Notification;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository class for managing Notification entities.
 * Provides methods for storing, retrieving, and managing user notifications.
 * This class is designed as a concrete implementation and should not be extended.
 */
public final class NotificationRepository {
    private final Map<String, List<Notification>> userNotifications = new HashMap<>();

    /**
     * Saves a notification to the repository.
     *
     * @param notification the notification to save
     */
    public void save(final Notification notification) {
        String username = notification.getUsername();
        userNotifications.computeIfAbsent(username, k -> new ArrayList<>())
            .add(notification);
    }

    /**
     * Retrieves all notifications for a specific user.
     *
     * @param username the username to retrieve notifications for
     * @return list of notifications for the user
     */
    public List<Notification> getNotificationsForUser(final String username) {
        return userNotifications.getOrDefault(username, new ArrayList<>());
    }

    /**
     * Clears all notifications for a specific user.
     *
     * @param username the username to clear notifications for
     */
    public void clearNotificationsForUser(final String username) {
        userNotifications.remove(username);
    }
}
