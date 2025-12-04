package com.example.catchgame.service;


import com.example.catchgame.domain.*;
import com.example.catchgame.dto.GameStateSnapshot;

import java.util.concurrent.locks.ReentrantLock;

import static com.example.catchgame.service.CaptureDetector.applyCaptures;
import static com.example.catchgame.service.CaptureDetector.detectCaptures;
import static com.example.catchgame.service.EndGameEvaluator.hasAnyLegalMove;
import static com.example.catchgame.service.MoveValidator.*;

public class GameService {

    private final GameSession session;
    private final ReentrantLock lock = new ReentrantLock(true);

    public GameService(GameSession session) {
        this.session = session;
    }

    public GameStateSnapshot snapshot() {
        return toSnapshot(null);
    }

    public GameStateSnapshot join(Role role, String connectionId, String displayName) {
        lock.lock();
        try {
            if (role == Role.H) {
                session.playerH().setConnectionId(connectionId);
                session.playerH().setDisplayName(displayName);
            } else {
                session.playerV().setConnectionId(connectionId);
                session.playerV().setDisplayName(displayName);
            }
            if (session.playerH().isOccupied() && session.playerV().isOccupied()) {
                session.setStatus(GameStatus.RUNNING);
                session.setTurn(Role.H); // primeiro jogador começa
            }
            return toSnapshot(null);
        } finally {
            lock.unlock();
        }
    }

    public GameStateSnapshot reset() {
        lock.lock();
        try {
            session.reset();
            return toSnapshot(null);
        } finally {
            lock.unlock();
        }
    }

    public GameStateSnapshot placeBlock(Role role, int row, int col) throws Exception {
        lock.lock();
        try {
            if (session.status() != GameStatus.RUNNING) {
                throw new Exception("Partida não está em andamento.");
            }
            assertPlayersTurn(session, role);

            Position first = new Position(row, col);
            Position second = deriveSecondCell(session.board(), role, first);    // lança outOfBoard se necessário
            assertCellsAvailable(session.board(), first, second);               // lança occupied se necessário

            // Aplica bloco
            session.board().set(first, role == Role.H ? CellState.H_BLOCK : CellState.V_BLOCK);
            session.board().set(second, role == Role.H ? CellState.H_BLOCK : CellState.V_BLOCK);

            // Detecta capturas adjacentes às casas recém-colocadas
            int captured = applyCaptures(session.board(), role,
                    detectCaptures(session.board(), role, first, second));

            if (captured > 0) {
                session.addScore(role, captured);
            }

            // Alterna a vez
            Role previous = session.turn();
            session.toggleTurn();

            // Regra (h): se o jogador da vez não tem jogadas, o oponente ganha
            if (!hasAnyLegalMove(session.board(), session.turn())) {
                Role winner = previous; // oponente do jogador que não consegue jogar
                return finishAndSnapshot(winner);
            }

            // Regra (h): se não existem casas vazias, decidir por contagem de X
            if (session.board().countEmpty() == 0) {
                return finalizeByCounting();
            }

            // Estado normal
            return toSnapshot(null);

        } finally {
            lock.unlock();
        }
    }

    private GameStateSnapshot finishAndSnapshot(Role winner) {
        session.setStatus(GameStatus.FINISHED);
        return toSnapshot(winner);
    }

    private GameStateSnapshot finalizeByCounting() {
        session.recomputeScoresFromBoard();
        Role winner = null;
        if (session.scoreH() > session.scoreV()) winner = Role.H;
        else if (session.scoreV() > session.scoreH()) winner = Role.V;
        session.setStatus(GameStatus.FINISHED);
        return toSnapshot(winner);
    }

    private GameStateSnapshot toSnapshot(Role winner) {
        return new GameStateSnapshot(
                session.status(),
                session.turn(),
                session.scoreH(),
                session.scoreV(),
                session.board().encodeForClient(),
                session.version(),
                winner
        );
    }
}
