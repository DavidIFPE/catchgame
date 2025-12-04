package com.example.catchgame.dto;

import com.example.catchgame.domain.GameStatus;
import com.example.catchgame.domain.Role;

public record GameStateSnapshot(
        GameStatus status,
        Role turn,
        int scoreH,
        int scoreV,
        String[][] board, // "E","H","V","HX","VX" (compatível com o front)
        int version,
        Role winner // null se não houver vencedor ou se empate
) {}
