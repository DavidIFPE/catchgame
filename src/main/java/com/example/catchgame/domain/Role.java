package com.example.catchgame.domain;

public enum Role {
    H, V;

    public boolean isHorizontal() {
        return this == H;
    }

    public boolean isVertical() {
        return this == V;
    }
}
