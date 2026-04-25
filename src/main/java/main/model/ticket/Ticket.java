package main.model.ticket;

import main.model.comment.Comment;
import main.model.enums.BussinesPriority;
import main.model.enums.ExpertiseArea;
import main.model.enums.TicketStatus;
import main.model.enums.TicketType;
import main.model.history.TicketAction;
import main.visitor.SearchFilterVisitable;
import main.visitor.SearchFilterVisitor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class representing a ticket in the system.
 * Contains common properties and behaviors for all ticket types.
 * This class is designed for extension by specific ticket implementations.
 */
@Getter
@Setter
public abstract class Ticket implements SearchFilterVisitable {

    protected final int id;
    protected final String title;
    protected BussinesPriority bussinesPriority;
    protected TicketStatus status;
    protected String assignedTo;
    protected LocalDate assignedAt;
    protected LocalDate solvedAt;
    protected final ExpertiseArea expertiseArea;
    protected final String description;
    protected final String reportedBy;
    protected final LocalDate createdAt;
    protected List<Comment> comments;
    protected List<TicketAction> actions;
    protected String milestone;

    /**
     * Abstract Builder class for constructing Ticket instances.
     * Implements the Builder pattern for flexible ticket creation.
     *
     * @param <T> the concrete Builder type
     */
    public abstract static class Builder<T extends Builder<T>> {

        private final int id;
        private final String title;
        private final ExpertiseArea expertiseArea;
        private final LocalDate createdAt;
        private String milestone = "";

        private BussinesPriority bussinesPriority = BussinesPriority.LOW;
        private TicketStatus status = TicketStatus.OPEN;
        private String description = "";
        private String reportedBy = "";
        private LocalDate solvedAt = null;
        private List<Comment> comments = new ArrayList<>();
        private List<TicketAction> actions = new ArrayList<>();
        private String assignedTo = "";
        private LocalDate assignedAt = null;

        /**
         * Constructs a new Builder for Ticket.
         *
         * @param idParam the ticket ID
         * @param titleParam the ticket title
         * @param expertiseAreaParam the required expertise area
         * @param createdAtParam the creation date
         */
        protected Builder(final int idParam,
                          final String titleParam,
                          final ExpertiseArea expertiseAreaParam,
                          final LocalDate createdAtParam) {
            this.id = idParam;
            this.title = titleParam;
            this.expertiseArea = expertiseAreaParam;
            this.createdAt = createdAtParam;
        }

        /**
         * Sets the milestone for the ticket.
         *
         * @param milestoneName the milestone name
         * @return the builder instance for method chaining
         */
        public T milestone(final String milestoneName) {
            this.milestone = milestoneName;
            return self();
        }

        /**
         * Sets the business priority for the ticket.
         *
         * @param priority the business priority
         * @return the builder instance for method chaining
         */
        public T bussinesPriority(final BussinesPriority priority) {
            this.bussinesPriority = priority;
            return self();
        }

        /**
         * Sets the description for the ticket.
         *
         * @param desc the ticket description
         * @return the builder instance for method chaining
         */
        public T description(final String desc) {
            this.description = desc;
            return self();
        }

        /**
         * Sets the reporter for the ticket.
         *
         * @param reporter the reporter username
         * @return the builder instance for method chaining
         */
        public T reportedBy(final String reporter) {
            this.reportedBy = reporter;
            return self();
        }

        /**
         * Sets the status for the ticket.
         *
         * @param ticketStatus the ticket status
         * @return the builder instance for method chaining
         */
        public T status(final TicketStatus ticketStatus) {
            this.status = ticketStatus;
            return self();
        }

        /**
         * Sets the solved date for the ticket.
         *
         * @param solvedDate the date when the ticket was solved
         * @return the builder instance for method chaining
         */
        public T solvedAt(final LocalDate solvedDate) {
            this.solvedAt = solvedDate;
            return self();
        }

        /**
         * Sets the comments for the ticket.
         *
         * @param commentsList the list of comments
         * @return the builder instance for method chaining
         */
        public T comments(final List<Comment> commentsList) {
            this.comments = commentsList;
            return self();
        }

        /**
         * Sets the actions for the ticket.
         *
         * @param actionsList the list of ticket actions
         * @return the builder instance for method chaining
         */
        public T actions(final List<TicketAction> actionsList) {
            this.actions = actionsList;
            return self();
        }

        /**
         * Sets the assignee for the ticket.
         *
         * @param assignee the username of the assignee
         * @return the builder instance for method chaining
         */
        public T assignedTo(final String assignee) {
            this.assignedTo = assignee;
            return self();
        }

        /**
         * Sets the assignment date for the ticket.
         *
         * @param assignmentDate the date when the ticket was assigned
         * @return the builder instance for method chaining
         */
        public T assignedAt(final LocalDate assignmentDate) {
            this.assignedAt = assignmentDate;
            return self();
        }

        /**
         * Returns the concrete builder instance for method chaining.
         *
         * @return the builder instance
         */
        protected abstract T self();

        /**
         * Builds and returns the Ticket instance.
         *
         * @return the constructed Ticket
         */
        public abstract Ticket build();
    }

    /**
     * Protected constructor for use by subclasses.
     *
     * @param builder the Builder containing ticket data
     */
    protected Ticket(final Builder<?> builder) {
        this.id = builder.id;
        this.title = builder.title;
        this.bussinesPriority = builder.bussinesPriority;
        this.status = builder.status;
        this.expertiseArea = builder.expertiseArea;
        this.description = builder.description;
        this.reportedBy = builder.reportedBy;
        this.createdAt = builder.createdAt;
        this.solvedAt = builder.solvedAt;
        this.comments = builder.comments;
        this.assignedTo = builder.assignedTo;
        this.assignedAt = builder.assignedAt;
        this.actions = builder.actions;
        this.milestone = builder.milestone;
    }

    /**
     * Gets the milestone associated with this ticket.
     *
     * @return the milestone name
     */
    public String getMilestone() {
        return milestone;
    }

    /**
     * Adds an action to the ticket's history.
     *
     * @param action the ticket action to add
     */
    public void addAction(final TicketAction action) {
        if (this.actions == null) {
            this.actions = new ArrayList<>();
        }
        this.actions.add(action);
    }

    /**
     * Gets the complete history of actions for this ticket.
     *
     * @return list of ticket actions
     */
    public List<TicketAction> getHistory() {
        if (this.actions == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(this.actions);
    }

    /**
     * Gets the type of this ticket.
     *
     * @return the ticket type
     */
    public abstract TicketType getType();

    /**
     * Calculates the impact score for this ticket.
     *
     * @return the impact score
     */
    public abstract double calculateImpact();

    /**
     * Calculates the risk score for this ticket.
     *
     * @return the risk score
     */
    public abstract double calculateRisk();

    /**
     * Calculates the efficiency score for this ticket.
     *
     * @return the efficiency score
     */
    public abstract double calculateEfficiencyScore();


    @Override
    public boolean accept(final SearchFilterVisitor visitor) {
        return visitor.visit(this);
    }
}
