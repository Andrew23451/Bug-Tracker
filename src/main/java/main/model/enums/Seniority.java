package main.model.enums;

import lombok.Getter;

@Getter

public enum Seniority {
    JUNIOR(2),
    MID(3),
    SENIOR(4);

    private final int maxPriority;
    Seniority(final int maxPriority) {
        this.maxPriority = maxPriority;
    }
}
