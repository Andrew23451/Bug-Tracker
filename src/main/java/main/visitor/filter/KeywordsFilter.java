package main.visitor.filter;

import main.model.ticket.Ticket;
import main.model.user.Developer;

import java.util.List;
import main.visitor.SearchFilterVisitor;

public final class KeywordsFilter implements SearchFilterVisitor {
    private final List<String> keywords;

    public KeywordsFilter(final List<String> keywords) {
        this.keywords = keywords;
    }

    @Override
    public boolean visit(final Ticket ticket) {
        if (keywords == null || keywords.isEmpty()) {
            return true;
        }

        String searchText = (ticket.getTitle() + " " + ticket.getDescription())
                .toLowerCase();
        return keywords.stream()
                .map(String::toLowerCase)
                .anyMatch(keyword -> searchText.contains(keyword));
    }

    @Override
    public boolean visit(final Developer developer) {
        return true;
    }
}
