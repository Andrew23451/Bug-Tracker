package main.model.ticket;

import main.model.enums.BugFrequency;
import main.model.enums.BugSeverity;
import main.model.enums.ExpertiseArea;
import main.model.enums.TicketType;
import main.visitor.SearchFilterVisitor;
import lombok.Getter;

import java.time.LocalDate;

/**
 * Represents a bug ticket in the system.
 * Contains specific fields for bug reporting such as
 * expected/actual behavior, frequency, severity, and environment details.
 */
@Getter
public final class BugTicket extends Ticket {
    private final String expectedBehaviour;
    private final String actualBehaviour;
    private final BugFrequency frequency;
    private final BugSeverity severity;
    private final String environment;
    private final Integer errorCode;

    private static final int EFFICIENCY_SCORE_MULTIPLIER = 10;

    /**
     * Builder class for constructing BugTicket instances.
     * Implements the Builder pattern for flexible ticket creation.
     */
    public static final class Builder extends Ticket.Builder<Builder> {
        private String expectedBehaviour;
        private String actualBehaviour;
        private BugFrequency frequency;
        private BugSeverity severity;
        private String environment;
        private Integer errorCode;

        /**
         * Constructs a new Builder for BugTicket.
         *
         * @param idParam the ticket ID
         * @param titleParam the ticket title
         * @param expertiseAreaParam the required expertise area
         * @param createdAtParam the creation date
         */
        public Builder(final int idParam,
                       final String titleParam,
                       final ExpertiseArea expertiseAreaParam,
                       final LocalDate createdAtParam) {
            super(idParam, titleParam, expertiseAreaParam, createdAtParam);
        }

        /**
         * Sets the expected behavior description.
         *
         * @param expectedBehavior the expected behavior description
         * @return the builder instance for method chaining
         */
        public Builder expectedBehaviour(final String expectedBehavior) {
            this.expectedBehaviour = expectedBehavior;
            return this;
        }

        /**
         * Sets the actual behavior description.
         *
         * @param actualBehavior the actual behavior description
         * @return the builder instance for method chaining
         */
        public Builder actualBehaviour(final String actualBehavior) {
            this.actualBehaviour = actualBehavior;
            return this;
        }

        /**
         * Sets the bug frequency.
         *
         * @param freq the bug frequency
         * @return the builder instance for method chaining
         */
        public Builder frequency(final BugFrequency freq) {
            this.frequency = freq;
            return this;
        }

        /**
         * Sets the bug severity.
         *
         * @param sev the bug severity
         * @return the builder instance for method chaining
         */
        public Builder severity(final BugSeverity sev) {
            this.severity = sev;
            return this;
        }

        /**
         * Sets the environment where the bug occurs.
         *
         * @param env the environment description
         * @return the builder instance for method chaining
         */
        public Builder environment(final String env) {
            this.environment = env;
            return this;
        }

        /**
         * Sets the error code associated with the bug.
         *
         * @param errorCodeParam the error code
         * @return the builder instance for method chaining
         */
        public Builder errorCode(final Integer errorCodeParam) {
            this.errorCode = errorCodeParam;
            return this;
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        public BugTicket build() {
            return new BugTicket(this);
        }
    }

    private BugTicket(final Builder builder) {
        super(builder);
        this.expectedBehaviour = builder.expectedBehaviour;
        this.actualBehaviour = builder.actualBehaviour;
        this.frequency = builder.frequency;
        this.severity = builder.severity;
        this.environment = builder.environment;
        this.errorCode = builder.errorCode;
    }

    @Override
    public TicketType getType() {
        return TicketType.BUG;
    }

    @Override
    public boolean accept(final SearchFilterVisitor visitor) {
        return visitor.visit(this);
    }

    @Override
    public double calculateImpact() {
        int frequencyValue = this.getFrequency().getWeight();
        int businessPriorityValue = this.getBussinesPriority().getLevel();
        int severityValue = this.getSeverity().getImpact();

        double impact = frequencyValue * businessPriorityValue * severityValue;
        return impact;
    }

    @Override
    public double calculateRisk() {
        int frequencyValue = this.getFrequency().getWeight();
        int severityValue = this.getSeverity().getImpact();

        double risk = frequencyValue * severityValue;
        return risk;
    }

    @Override
    public double calculateEfficiencyScore() {
        int frequencyValue = this.getFrequency().getWeight();
        int severityValue = this.getSeverity().getImpact();
        double score = (frequencyValue + severityValue) * EFFICIENCY_SCORE_MULTIPLIER;
        return score;
    }
}
