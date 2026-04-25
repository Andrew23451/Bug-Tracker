package main.model.enums;

public enum TicketStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED;

    public boolean isFinal() {
        return this == CLOSED;
    }

    public boolean isActive() {
        return this == OPEN || this == IN_PROGRESS;
    }
}
