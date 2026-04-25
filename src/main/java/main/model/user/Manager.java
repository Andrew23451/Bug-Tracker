package main.model.user;

import main.model.ticket.Ticket;
import java.util.List;
import lombok.Getter;

@Getter

public final class Manager extends User {
    private String hireDate;
    private List<String> subordinates;

    public Manager() { }

    @Override
    public List<Ticket> getVisibleTickets(final List<Ticket> allTickets) {
        return allTickets;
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
