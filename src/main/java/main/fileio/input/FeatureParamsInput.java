package main.fileio.input;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import main.model.enums.BussinesPriority;
import main.model.enums.BussinesValue;
import main.model.enums.CustomerDemand;
import main.model.ticket.FeatureRequestTicket;
import main.model.ticket.Ticket;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class FeatureParamsInput extends ParamsInput {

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

    @JsonProperty("businessValue")
    private String businessValue;

    @JsonProperty("customerDemand")
    private String customerDemand;

    @Override
    public void applyTo(final Ticket.Builder<?> builder) {
        FeatureRequestTicket.Builder b = (FeatureRequestTicket.Builder) builder;

        if (description != null) {
            b.description(description);
        }

        if (businessPriority != null && !businessPriority.isEmpty()) {
            b.bussinesPriority(BussinesPriority.valueOf(businessPriority));
        }

        if (businessValue != null && !businessValue.isEmpty()) {
            b.bussinesValue(BussinesValue.valueOf(businessValue));
        }

        if (customerDemand != null && !customerDemand.isEmpty()) {
            b.customerDemand(CustomerDemand.valueOf(customerDemand));
        }

        if (reportedBy != null && !reportedBy.isEmpty()) {
            b.reportedBy(reportedBy);
        }
    }
}
