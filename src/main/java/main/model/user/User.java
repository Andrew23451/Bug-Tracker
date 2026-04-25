package main.model.user;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import main.model.ticket.Ticket;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

/**
 * Abstract base class representing a user in the system.
 * Defines common properties and behaviors for all user types.
 * Uses Jackson annotations for polymorphic JSON deserialization.
 */
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "role",
    visible = true
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = Developer.class, name = "DEVELOPER"),
    @JsonSubTypes.Type(value = Reporter.class, name = "REPORTER"),
    @JsonSubTypes.Type(value = Manager.class, name = "MANAGER")
})
@Getter
public abstract class User {
    protected String username;
    protected String role;
    protected String email;

    /**
     * Default constructor for JSON deserialization.
     */
    public User() { }

    /**
     * Checks if the user is a manager.
     *
     * @return true if the user is a manager, false otherwise
     */
    public boolean isManager() {
        return "MANAGER".equalsIgnoreCase(role);
    }

    /**
     * Checks if the user is a developer.
     *
     * @return true if the user is a developer, false otherwise
     */
    public boolean isDeveloper() {
        return "DEVELOPER".equalsIgnoreCase(role);
    }

    /**
     * Gets the list of milestones assigned to the user.
     *
     * @return list of assigned milestone names
     */
    public List<String> getAssignedMilestones() {
        return new ArrayList<>();
    }

    /**
     * Gets the list of tickets visible to this user.
     *
     * @param allTickets all tickets in the system
     * @return list of tickets visible to this user
     */
    public abstract List<Ticket> getVisibleTickets(List<Ticket> allTickets);

    /**
     * Gets the expertise area of the user.
     *
     * @return the expertise area
     */
    public abstract String getExpertiseArea();

    /**
     * Gets the seniority level of the user.
     *
     * @return the seniority level
     */
    public abstract String getSeniority();
}
