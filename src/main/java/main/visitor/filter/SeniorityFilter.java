package main.visitor.filter;


import main.model.ticket.Ticket;
import main.model.user.Developer;
import main.visitor.SearchFilterVisitor;

public final class SeniorityFilter implements SearchFilterVisitor {
    private final String seniority;

    public SeniorityFilter(final String seniority) {
        this.seniority = seniority;
    }

    @Override
    public boolean visit(final Ticket ticket) {
        return true; // This doesn't apply for tickets
    }

    @Override
    public boolean visit(final Developer developer) {
        return seniority == null || developer.getSeniority().equals(seniority);
    }
}
