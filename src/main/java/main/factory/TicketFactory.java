package main.factory;

import main.model.enums.ExpertiseArea;
import main.model.enums.TicketType;
import main.model.ticket.BugTicket;
import main.model.ticket.FeatureRequestTicket;
import main.model.ticket.Ticket;
import main.model.ticket.UiFeedbackTicket;

import java.time.LocalDate;

/**
 * Factory class for creating Ticket builders.
 * Provides a centralized way to create appropriate Ticket builders
 * based on ticket type. This class cannot be instantiated.
 */
public final class TicketFactory {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private TicketFactory() { }

    /**
     * Creates a Ticket builder based on the specified type.
     *
     * @param type the type of ticket to create
     * @param id the ticket ID
     * @param title the ticket title
     * @param expertiseArea the required expertise area
     * @param createdAt the creation date
     * @return a Ticket.Builder instance for the specified type
     */
    public static Ticket.Builder<?> createBuilder(
        final TicketType type,
        final int id,
        final String title,
        final ExpertiseArea expertiseArea,
        final LocalDate createdAt
    ) {
        return switch (type) {
            case BUG -> new BugTicket.Builder(id, title, expertiseArea, createdAt);
            case FEATURE_REQUEST ->
                new FeatureRequestTicket.Builder(id, title, expertiseArea, createdAt);
            case UI_FEEDBACK ->
                new UiFeedbackTicket.Builder(id, title, expertiseArea, createdAt);
        };
    }
}
