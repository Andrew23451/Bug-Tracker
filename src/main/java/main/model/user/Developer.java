package main.model.user;

import main.model.enums.ExpertiseArea;
import main.model.enums.Seniority;
import main.model.ticket.Ticket;
import main.model.enums.TicketStatus;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import java.util.stream.Collectors;
import main.visitor.SearchFilterVisitable;
import main.visitor.SearchFilterVisitor;

@Getter
@Setter
public final class Developer extends User implements SearchFilterVisitable {
    private String hireDate;
    private ExpertiseArea expertiseArea;
    private List<String> assignedMilestones;
    private Seniority seniority;

    public Developer() { }

    public String getSeniority() {
        return seniority.name();
    }

    public Seniority getSeniorityEnum() {
        return seniority;
    }

    public String getExpertiseArea() {
        return expertiseArea.name();
    }

    public ExpertiseArea getExpertiseAreaEnum() {
        return expertiseArea;
    }

    public List<String> getAssignedMilestones() {
        if (assignedMilestones == null) {
            assignedMilestones = new java.util.ArrayList<>();
        }
        return assignedMilestones;
    }

    @Override
    public List<Ticket> getVisibleTickets(final List<Ticket> allTickets) {
        List<String> myMilestones = getAssignedMilestones();

        if (myMilestones.isEmpty()) {
            return List.of();
        }

        return allTickets.stream()
                .filter(t -> t.getStatus() == TicketStatus.OPEN
                    && t.getMilestone() != null
                    && myMilestones.contains(t.getMilestone()))
                .collect(Collectors.toList());
    }

    @Override
    public boolean accept(SearchFilterVisitor visitor) {
        return visitor.visit(this);
    }
}
