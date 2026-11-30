package com.local.aah.refactor.me;

public enum RaiseResponse {
    RAISE(1),
    ACCEPT(0),
    RUN(-1);

    private final int value;

    RaiseResponse(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
