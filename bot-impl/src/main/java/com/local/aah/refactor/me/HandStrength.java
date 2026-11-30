package com.local.aah.refactor.me;

public enum HandStrength {
    WEAK(1),
    REGULAR(2),
    GOOD(3),
    EXCELLENT(4);

    private final int rank;

    HandStrength(int rank) {
        this.rank = rank;
    }

    public int getRank() {
        return rank;
    }
}
