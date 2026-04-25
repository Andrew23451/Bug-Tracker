package main.fileio.input;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import main.model.enums.BugFrequency;
import main.model.enums.BugSeverity;
import main.model.enums.BussinesPriority;
import main.model.ticket.BugTicket;
import main.model.ticket.Ticket;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class BugParamsInput extends ParamsInput {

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

    @JsonProperty("expectedBehavior")
    private String expectedBehavior;

    @JsonProperty("actualBehavior")
    private String actualBehavior;

    @JsonProperty("frequency")
    private String frequency;

    @JsonProperty("severity")
    private String severity;

    @JsonProperty("environment")
    private String environment;

    @JsonProperty("errorCode")
    private Integer errorCode;

    @Override
    public void applyTo(final Ticket.Builder<?> builder) {
        BugTicket.Builder b = (BugTicket.Builder) builder;

        b.description(description)
                .expectedBehaviour(expectedBehavior)
                .actualBehaviour(actualBehavior)
                .environment(environment)
                .errorCode(errorCode);

        if (businessPriority != null && !businessPriority.isEmpty()) {
            b.bussinesPriority(BussinesPriority.valueOf(businessPriority));
        }

        if (frequency != null && !frequency.isEmpty()) {
            b.frequency(BugFrequency.valueOf(frequency));
        }

        if (severity != null && !severity.isEmpty()) {
            b.severity(BugSeverity.valueOf(severity));
        }

        if (reportedBy != null && !reportedBy.isEmpty()) {
            b.reportedBy(reportedBy);
        }
    }
}
