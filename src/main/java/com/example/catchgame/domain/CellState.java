package com.example.catchgame.domain;

public enum CellState {
    EMPTY,
    H_BLOCK,
    V_BLOCK,
    H_MARK,
    V_MARK;

    public boolean isEmpty() {
        return this == EMPTY;
    }

    public boolean isBlock() {
        return this == H_BLOCK || this == V_BLOCK;
    }

    public boolean isMark() {
        return this == H_MARK || this == V_MARK;
    }
}
