package com.example.catchgame.dto;

public record PlaceBlockMessage(
        String type,        // "PLACE_BLOCK"
        String role,        // "H" | "V"
        Jogada jogada          // { r, c }
) {
    public record Jogada(int row, int col) {}
}
