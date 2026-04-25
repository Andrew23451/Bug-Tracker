package main.model.ticket;

import lombok.Getter;
import main.model.enums.BussinesValue;
import main.model.enums.ExpertiseArea;
import main.model.enums.TicketType;
import main.visitor.SearchFilterVisitor;

import java.time.LocalDate;

/**
 * Represents a UI feedback ticket in the system.
 * Contains specific fields for UI-related feedback such as
 * UI element identification, usability scores, and visual feedback.
 */
@Getter
public final class UiFeedbackTicket extends Ticket {
    private final String uiElementId;
    private final BussinesValue bussinesValue;
    private final int usabilityScore;
    private final String screenshotUrl;
    private final String suggestedFix;

    private static final int MAX_USABILITY_SCORE = 10;
    private static final int RISK_CALCULATION_OFFSET = 11;

    /**
     * Builder class for constructing UiFeedbackTicket instances.
     * Implements the Builder pattern for flexible ticket creation.
     */
    public static final class Builder extends Ticket.Builder<Builder> {
        private String uiElementId;
        private BussinesValue bussinesValue;
        private int usabilityScore;
        private String screenshotUrl;
        private String suggestedFix;

        /**
         * Constructs a new Builder for UiFeedbackTicket.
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
         * Sets the UI element identifier.
         *
         * @param elementId the UI element identifier
         * @return the builder instance for method chaining
         */
        public Builder uiElementId(final String elementId) {
            this.uiElementId = elementId;
            return this;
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
         * Sets the usability score.
         *
         * @param score the usability score (0-10)
         * @return the builder instance for method chaining
         */
        public Builder usabilityScore(final int score) {
            this.usabilityScore = score;
            return this;
        }

        /**
         * Sets the screenshot URL.
         *
         * @param url the URL of the screenshot
         * @return the builder instance for method chaining
         */
        public Builder screenshotUrl(final String url) {
            this.screenshotUrl = url;
            return this;
        }

        /**
         * Sets the suggested fix.
         *
         * @param fix the suggested fix description
         * @return the builder instance for method chaining
         */
        public Builder suggestedFix(final String fix) {
            this.suggestedFix = fix;
            return this;
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        public Ticket build() {
            return new UiFeedbackTicket(this);
        }
    }

    private UiFeedbackTicket(final Builder builder) {
        super(builder);
        this.uiElementId = builder.uiElementId;
        this.bussinesValue = builder.bussinesValue;
        this.usabilityScore = builder.usabilityScore;
        this.screenshotUrl = builder.screenshotUrl;
        this.suggestedFix = builder.suggestedFix;
    }

    @Override
    public boolean accept(final SearchFilterVisitor visitor) {
        return visitor.visit(this);
    }

    @Override
    public TicketType getType() {
        return TicketType.UI_FEEDBACK;
    }

    @Override
    public double calculateImpact() {
        int businessValueScore = this.getBussinesValue().getScore();
        int scoreUsability = this.getUsabilityScore();

        double impact = businessValueScore * scoreUsability;
        return impact;
    }

    @Override
    public double calculateRisk() {
        int scoreUsability = this.getUsabilityScore();
        int businessValueScore = this.getBussinesValue().getScore();

        double risk = (RISK_CALCULATION_OFFSET - scoreUsability) * businessValueScore;
        return risk;
    }

    @Override
    public double calculateEfficiencyScore() {
        int scoreUsability = this.getUsabilityScore();
        int businessValueScore = this.getBussinesValue().getScore();

        double score = (scoreUsability + businessValueScore);
        return score;
    }
}
