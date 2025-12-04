package com.example.catchgame.service;

import com.example.catchgame.domain.Board;
import com.example.catchgame.domain.GameSession;
import com.example.catchgame.domain.Position;
import com.example.catchgame.domain.Role;

import java.util.Optional;

public final class MoveValidator {
    private MoveValidator() {}

    public static void assertPlayersTurn(GameSession session, Role role) throws Exception {
        if (session.turn() != role) {
            throw new Exception("Não é a vez do jogador " + role + ".");
        }
    }

    public static Position deriveSecondCell(Board board, Role role, Position first) throws Exception {
        Optional<Position> opt = board.secondCellFor(role, first);
        if (opt.isEmpty()) throw new Exception("Movimento ilegal");
        return opt.get();
    }

    public static void assertCellsAvailable(Board board, Position first, Position second) throws Exception {
        if (!board.isEmpty(first) || !board.isEmpty(second)) {
            throw new Exception("Movimento ilegal");
        }
    }
}
