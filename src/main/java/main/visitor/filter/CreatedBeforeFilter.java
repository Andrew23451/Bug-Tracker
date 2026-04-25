package main.visitor.filter;


import main.model.ticket.Ticket;
import main.model.user.Developer;
import java.time.LocalDate;
import main.visitor.SearchFilterVisitor;

public final class CreatedBeforeFilter implements SearchFilterVisitor {
    private final LocalDate date;

    public CreatedBeforeFilter(final LocalDate date) {
        this.date = date;
    }

    @Override
    public boolean visit(final Ticket ticket) {
        return date == null || ticket.getCreatedAt().isBefore(date);
    }

    @Override
    public boolean visit(final Developer developer) {
        return true;
    }
}
