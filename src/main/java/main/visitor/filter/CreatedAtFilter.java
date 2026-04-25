package main.visitor.filter;


import main.model.ticket.Ticket;
import main.model.user.Developer;

import java.time.LocalDate;
import main.visitor.SearchFilterVisitor;

public final class CreatedAtFilter implements SearchFilterVisitor {
    private final LocalDate date;

    public CreatedAtFilter(final LocalDate date) {
        this.date = date;
    }

    @Override
    public boolean visit(final Ticket ticket) {
        return date == null || ticket.getCreatedAt().equals(date);
    }

    @Override
    public boolean visit(final Developer developer) {
        return true;
    }
}
