package main.visitor.filter;

import main.model.ticket.Ticket;
import main.model.user.Developer;

import java.time.LocalDate;
import main.visitor.SearchFilterVisitor;

public final class CreatedAfterFilter implements SearchFilterVisitor {
    private final LocalDate date;

    public CreatedAfterFilter(final LocalDate date) {
        this.date = date;
    }

    @Override
    public boolean visit(final Ticket ticket) {
        return date == null || ticket.getCreatedAt().isAfter(date);
    }

    @Override
    public boolean visit(final Developer developer) {
        return true;
    }
}
