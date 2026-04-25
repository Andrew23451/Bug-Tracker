package main.model.enums;

public enum MilestoneStatus {
    ACTIVE,
    BLOCKED,
    COMPLETED;

    public boolean isActive() {
        return this == ACTIVE;
    }

    public boolean isBlocked() {
        return this == BLOCKED;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }
}
