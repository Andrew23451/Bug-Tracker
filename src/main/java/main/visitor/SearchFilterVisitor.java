package main.visitor;

import main.model.ticket.Ticket;
import main.model.user.Developer;

/**
 * Visitor interface for search filter operations.
 * Part of the Visitor design pattern to enable filtering logic
 * for different types of entities (tickets and developers).
 * Implementations can define custom filtering criteria for each entity type.
 */
public interface SearchFilterVisitor {

    /**
     * Applies filter criteria to a Ticket entity.
     *
     * @param ticket the Ticket to evaluate against filter criteria
     * @return true if the ticket matches the filter criteria, false otherwise
     */
    boolean visit(Ticket ticket);

    /**
     * Applies filter criteria to a Developer entity.
     *
     * @param developer the Developer to evaluate against filter criteria
     * @return true if the developer matches the filter criteria, false otherwise
     */
    boolean visit(Developer developer);
}
