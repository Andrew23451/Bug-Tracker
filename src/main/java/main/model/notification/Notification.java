package main.model.notification;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

/**
 * Represents a notification sent to a user.
 * Notifications are immutable in terms of recipient, message, and creation date.
 */
@Getter
@Setter
public class Notification {
    private final String username;
    private final String message;
    private final LocalDate createdAt;
    private boolean read;
    private final String id;

    /**
     * Constructs a new Notification.
     *
     * @param notificationUsername the username of the recipient
     * @param notificationMessage the message content
     * @param notificationCreatedAt the creation date
     */
    public Notification(final String notificationUsername,
                        final String notificationMessage,
                        final LocalDate notificationCreatedAt) {
        this.username = notificationUsername;
        this.message = notificationMessage;
        this.createdAt = notificationCreatedAt;
        this.read = false;
        this.id = generateId(notificationUsername, notificationMessage, notificationCreatedAt);
    }

    /**
     * Generates a unique ID for the notification.
     *
     * @param idUsername the username for ID generation
     * @param idMessage the message for ID generation
     * @param idDate the date for ID generation
     * @return a unique identifier for the notification
     */
    private String generateId(final String idUsername,
                              final String idMessage,
                              final LocalDate idDate) {
        return idUsername + "_" + idMessage.hashCode() + "_" + idDate.toString();
    }
}
