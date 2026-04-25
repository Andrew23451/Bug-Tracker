package main.visitor.filter;

import main.model.enums.BussinesPriority;
import main.model.ticket.Ticket;
import main.model.user.Developer;
import main.visitor.SearchFilterVisitor;

public final class BusinessPriorityFilter implements SearchFilterVisitor {
    private final BussinesPriority priority;

    public BusinessPriorityFilter(final BussinesPriority priority) {
        this.priority = priority;
    }

    @Override
    public boolean visit(final Ticket ticket) {
        return priority == null || ticket.getBussinesPriority() == priority;
    }

    @Override
    public boolean visit(final Developer developer) {
        return true; // This doesn't apply for Developers
    }
}
