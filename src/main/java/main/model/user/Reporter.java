package main.model.user;

import main.model.ticket.Ticket;

import java.util.List;
import java.util.stream.Collectors;

public final class Reporter extends User {
    public Reporter() { } // for Jackson

    @Override
    public List<Ticket> getVisibleTickets(final List<Ticket> allTickets) {
        if (username == null || username.isEmpty()) {
            return List.of();
        }
        return allTickets.stream()
            .filter(t -> username.equals(t.getReportedBy()))
            .collect(Collectors.toList());
    }

    @Override
    public String getSeniority() {
        return null;
    }

    @Override
    public String getExpertiseArea() {
        return null;
    }
}