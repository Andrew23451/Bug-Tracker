package main.model.enums;

import lombok.Getter;

@Getter

public enum BussinesPriority {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    CRITICAL(4);

    private final int level;
    BussinesPriority(final int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }
}
