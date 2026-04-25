package main.model.enums;

import lombok.Getter;

@Getter

public enum BugSeverity {
    MINOR(1),
    MODERATE(2),
    SEVERE(3);

    private final int impact;

    BugSeverity(final int impact) {
        this.impact = impact;
    }
}
