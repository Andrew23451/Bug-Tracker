package main.fileio.input;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import main.model.enums.BussinesPriority;
import main.model.enums.BussinesValue;
import main.model.ticket.Ticket;
import main.model.ticket.UiFeedbackTicket;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class UIFeedbackParamsInput extends ParamsInput {

    @JsonProperty("title")
    private String title;

    @JsonProperty("businessPriority")
    private String businessPriority;

    @JsonProperty("reportedBy")
    private String reportedBy;

    @JsonProperty("expertiseArea")
    private String expertiseArea;

    @JsonProperty("description")
    private String description;

    @JsonProperty("uiElementId")
    private String uiElementId;

    @JsonProperty("businessValue")
    private String businessValue;

    @JsonProperty("usabilityScore")
    private Integer usabilityScore;

    @JsonProperty("suggestedFix")
    private String suggestedFix;

    @JsonProperty("screenshotUrl")
    private String screenshotUrl;

    @Override
    public void applyTo(final Ticket.Builder<?> builder) {
        UiFeedbackTicket.Builder b = (UiFeedbackTicket.Builder) builder;
        if (description != null) {
            b.description(description);
        }
        if (uiElementId != null) {
            b.uiElementId(uiElementId);
        }
        if (usabilityScore != null) {
            b.usabilityScore(usabilityScore);
        }
        if (suggestedFix != null) {
            b.suggestedFix(suggestedFix);
        }
        if (screenshotUrl != null) {
            b.screenshotUrl(screenshotUrl);
        }

        // Enum: BussinesPriority
        if (businessPriority != null && !businessPriority.isEmpty()) {
            try {
                b.bussinesPriority(BussinesPriority.valueOf(businessPriority));
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid value: " + businessPriority);
            }
        }

        // Enum: BussinesValue
        if (businessValue != null && !businessValue.isEmpty()) {
            try {
                b.bussinesValue(BussinesValue.valueOf(businessValue));
            } catch (IllegalArgumentException e) {
                System.out.println("InvalidValue: " + businessValue);
            }
        }

        // Simple string
        if (reportedBy != null && !reportedBy.isEmpty()) {
            b.reportedBy(reportedBy);
        }
    }
}
