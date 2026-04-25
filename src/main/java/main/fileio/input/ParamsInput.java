package main.fileio.input;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import main.model.ticket.Ticket;
import lombok.Getter;

/**
 * Abstract base class for ticket parameter inputs.
 * Defines common properties for all ticket types and provides
 * polymorphic deserialization through Jackson annotations.
 */
@Getter
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    property = "type",
    visible = true
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = BugParamsInput.class, name = "BUG"),
    @JsonSubTypes.Type(value = FeatureParamsInput.class, name = "FEATURE_REQUEST"),
    @JsonSubTypes.Type(value = UIFeedbackParamsInput.class, name = "UI_FEEDBACK")
})
public abstract class ParamsInput {

    protected String type;
    protected String title;
    protected String reportedBy;
    protected String expertiseArea;
    protected String businessPriority;

    /**
     * Applies the parameter values to a Ticket builder.
     *
     * @param builder the Ticket builder to apply parameters to
     */
    public abstract void applyTo(Ticket.Builder<?> builder);
}
