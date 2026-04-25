package main.visitor.filter;

import main.model.enums.ExpertiseArea;
import main.model.ticket.Ticket;
import main.model.user.Developer;
import main.visitor.SearchFilterVisitor;

public final class ExpertiseAreaFilter implements SearchFilterVisitor {
    private final ExpertiseArea area;

    public ExpertiseAreaFilter(final ExpertiseArea area) {
        this.area = area;
    }

    @Override
    public boolean visit(final Ticket ticket) {
        return area == null || ticket.getExpertiseArea() == area;
    }

    @Override
    public boolean visit(final Developer developer) {
        return area == null || developer.getExpertiseAreaEnum() == area;
    }
}
