package main.visitor.filter;

import main.model.ticket.Ticket;
import main.model.user.Developer;
import main.visitor.SearchFilterVisitor;

public final class PerformanceScoreFilter implements SearchFilterVisitor {
    private final Double minScore;
    private final Double maxScore;

    public PerformanceScoreFilter(final Double minScore, final Double maxScore) {
        this.minScore = minScore;
        this.maxScore = maxScore;
    }

    @Override
    public boolean visit(final Ticket ticket) {
        return true;
    }

    @Override
    public boolean visit(final Developer developer) {
        double score = 0.0;
        boolean minOk = minScore == null || score >= minScore;
        boolean maxOk = maxScore == null || score <= maxScore;
        return minOk && maxOk;
    }
}
