package main.model.enums;

import lombok.Getter;

@Getter

public enum BussinesValue {
    S(1),
    M(3),
    L(6),
    XL(10);

    private final int score;
    BussinesValue(final int score) {
        this.score = score;
    }

}
