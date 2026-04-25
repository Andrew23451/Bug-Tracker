package main.visitor.filter;

import main.model.enums.TicketType;
import main.model.ticket.Ticket;
import main.model.user.Developer;
import main.visitor.SearchFilterVisitor;

public final class TypeFilter implements SearchFilterVisitor {
    private final TicketType type;

    public TypeFilter(final TicketType type) {
        this.type = type;
    }

    @Override
    public boolean visit(final Ticket ticket) {
        return type == null || ticket.getType() == type;
    }

    @Override
    public boolean visit(final Developer developer) {
        return true;
    }
}
