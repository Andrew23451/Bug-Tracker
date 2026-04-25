package main.model.ticket;

import main.model.enums.BussinesValue;
import main.model.enums.CustomerDemand;
import main.model.enums.ExpertiseArea;
import main.model.enums.TicketType;
import main.visitor.SearchFilterVisitor;
import lombok.Getter;
import java.time.LocalDate;

/**
 * Represents a feature request ticket in the system.
 * Contains specific fields for feature requests such as
 * business value and customer demand assessment.
 */
@Getter
public final class FeatureRequestTicket extends Ticket {
    private final BussinesValue bussinesValue;
    private final CustomerDemand customerDemand;

    /**
     * Builder class for constructing FeatureRequestTicket instances.
     * Implements the Builder pattern for flexible ticket creation.
     */
    public static final class Builder extends Ticket.Builder<Builder> {
        private BussinesValue bussinesValue;
        private CustomerDemand customerDemand;

        /**
         * Constructs a new Builder for FeatureRequestTicket.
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
         * Sets the business value.
         *
         * @param businessVal the business value
         * @return the builder instance for method chaining
         */
        public Builder bussinesValue(final BussinesValue businessVal) {
            this.bussinesValue = businessVal;
            return this;
        }

        /**
         * Sets the customer demand level.
         *
         * @param demand the customer demand level
         * @return the builder instance for method chaining
         */
        public Builder customerDemand(final CustomerDemand demand) {
            this.customerDemand = demand;
            return this;
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        public FeatureRequestTicket build() {
            return new FeatureRequestTicket(this);
        }
    }

    private FeatureRequestTicket(final Builder builder) {
        super(builder);
        this.bussinesValue = builder.bussinesValue;
        this.customerDemand = builder.customerDemand;
    }

    @Override
    public TicketType getType() {
        return TicketType.FEATURE_REQUEST;
    }

    @Override
    public boolean accept(final SearchFilterVisitor visitor) {
        return visitor.visit(this);
    }

    @Override
    public double calculateImpact() {
        int businessValueScore = this.getBussinesValue().getScore();
        int customerDemandLevel = this.getCustomerDemand().getWeight();
        double impact = businessValueScore * customerDemandLevel;
        return impact;
    }

    @Override
    public double calculateRisk() {
        int businessValueScore = this.getBussinesValue().getScore();
        int customerDemandLevel = this.getCustomerDemand().getWeight();

        double risk = businessValueScore + customerDemandLevel;
        return risk;
    }

    @Override
    public double calculateEfficiencyScore() {
        int businessValueScore = this.getBussinesValue().getScore();
        int customerDemandLevel = this.getCustomerDemand().getWeight();

        double score = businessValueScore + customerDemandLevel;
        return score;
    }
}
