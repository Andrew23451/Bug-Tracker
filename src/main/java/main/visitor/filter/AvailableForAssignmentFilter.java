package main.visitor.filter;

import main.model.enums.TicketStatus;
import main.model.ticket.Ticket;
import main.model.user.Developer;
import main.service.DeveloperService;
import main.visitor.SearchFilterVisitor;

public final class AvailableForAssignmentFilter implements SearchFilterVisitor {
    private final Developer developer;

    public AvailableForAssignmentFilter(final Developer developer) {
        this.developer = developer;
    }

    @Override
    public boolean visit(final Ticket ticket) {

        if (ticket.getStatus() != TicketStatus.OPEN) {
            return false;
        }


        if (ticket.getAssignedTo() != null && !ticket.getAssignedTo().isEmpty()) {
            return false;
        }


        if (!DeveloperService.allowedExpertise(developer.getExpertiseAreaEnum())
                .contains(ticket.getExpertiseArea().name())) {
            return false;
        }


        if (!DeveloperService.allowedProperties(developer.getSeniorityEnum())
                .contains(ticket.getBussinesPriority())) {
            return false;
        }

        String ticketMilestone = ticket.getMilestone();
        if (ticketMilestone != null && !ticketMilestone.isEmpty()) {
            return developer.getAssignedMilestones().contains(ticketMilestone);
        }

        return true;
    }

    @Override
    public boolean visit(final Developer dev) {
        return true;
    }
}
