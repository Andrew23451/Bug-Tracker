package main.repository;

import main.model.ticket.Ticket;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.Getter;
import lombok.Setter;

/**
 * Repository class for managing Ticket entities.
 * Provides methods for ticket storage, retrieval, and lifecycle management.
 * This class is designed as a concrete implementation and should not be extended.
 */
@Getter
@Setter
public final class TicketRepository {
    private final List<Ticket> tickets = new ArrayList<>();
    private int nextId = 0;
    private LocalDate testingPhaseStart = null;
    private boolean newPhaseFlag = false;

    /**
     * Generates a new unique ticket ID.
     *
     * @return the next available ticket ID
     */
    public int generateId() {
        return nextId++;
    }

    /**
     * Saves a new ticket to the repository.
     *
     * @param ticket the ticket to save
     */
    public void save(final Ticket ticket) {
        tickets.add(ticket);
    }

    /**
     * Updates an existing ticket in the repository.
     *
     * @param updatedTicket the ticket with updated information
     */
    public void update(final Ticket updatedTicket) {
        for (int i = 0; i < tickets.size(); i++) {
            if (tickets.get(i).getId() == updatedTicket.getId()) {
                tickets.set(i, updatedTicket);
                return;
            }
        }
        tickets.add(updatedTicket);
    }

    /**
     * Marks the start of a new testing phase.
     */
    public void markNewTestingPhase() {
        this.newPhaseFlag = true;
    }

    /**
     * Checks if a new testing phase has started.
     *
     * @return true if a new testing phase has started, false otherwise
     */
    public boolean isNewTestingPhase() {
        return newPhaseFlag;
    }

    /**
     * Clears the new testing phase flag.
     */
    public void clearNewTestingPhaseFlag() {
        this.newPhaseFlag = false;
    }

    /**
     * Finds a ticket by its ID.
     *
     * @param id the ticket ID to search for
     * @return an Optional containing the ticket if found, empty otherwise
     */
    public Optional<Ticket> findById(final int id) {
        return tickets.stream()
            .filter(ticket -> ticket.getId() == id)
            .findFirst();
    }

    /**
     * Checks if a ticket exists by its ID.
     *
     * @param id the ticket ID to check
     * @return true if the ticket exists, false otherwise
     */
    public boolean exists(final int id) {
        return findById(id).isPresent();
    }
}
