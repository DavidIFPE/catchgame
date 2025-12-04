package com.example.catchgame.dto;

import com.example.catchgame.domain.GameStatus;
import com.example.catchgame.domain.Role;

public record StateUpdateMessage(
        String type,        // "STATE_UPDATE"
        GameStatus status,
        Role turn,
        Scores scores,
        String[][] board,   // "E","H","V","HX","VX"
        int version,
        Role winner
) {
    public record Scores(int H, int V) {}
}
