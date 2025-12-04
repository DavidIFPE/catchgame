package com.example.catchgame.service;

import com.example.catchgame.domain.*;

public final class EndGameEvaluator {
    private EndGameEvaluator(){}

    public static boolean hasAnyLegalMove(Board board, Role role) {
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Position first = new Position(r, c);
                if (!board.isEmpty(first)) continue;

                Position second = role.isHorizontal()
                        ? new Position(r, c + 1)
                        : new Position(r + 1, c);

                if (!board.isInside(second)) continue;
                if (!board.isEmpty(second)) continue;
                return true; // encontrou uma jogada válida
            }
        }
        return false;
    }
}
