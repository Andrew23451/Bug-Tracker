package main.model.enums;

import lombok.Getter;

@Getter

public enum CustomerDemand {
    LOW(1),
    MEDIUM(3),
    HIGH(6),
    VERY_HIGH(10);

    private final int weight;
    CustomerDemand(final int weight) {
        this.weight = weight;
    }
}
