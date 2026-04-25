package main.model.enums;

import lombok.Getter;

@Getter

public enum BugFrequency {
    RARE(1),
    OCCASIONAL(2),
    FREQUENT(3),
    ALWAYS(4);

    private final int weight;
    BugFrequency(final int weight) {
        this.weight = weight;
    }

}
