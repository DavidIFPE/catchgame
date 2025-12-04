package com.example.catchgame.domain;

import java.util.UUID;

public final class GameSession {
    private final String id;
    private final Board board;
    private final PlayerSlot playerH;
    private final PlayerSlot playerV;

    private GameStatus status;
    private Role turn;
    private int scoreH;
    private int scoreV;
    private int version; // incrementado a cada mudança autoritativa de estado

    public GameSession() {
        this.id = UUID.randomUUID().toString();
        this.board = new Board();
        this.playerH = new PlayerSlot(Role.H);
        this.playerV = new PlayerSlot(Role.V);
        reset(); // inicializa status, turno e placares
    }

    /** Reseta a partida: limpa o tabuleiro e volta ao estado WAITING, turno H. */
    public void reset() {
        board.clear();
        status = GameStatus.WAITING;
        turn = Role.H;
        scoreH = 0;
        scoreV = 0;
        version++;
    }

    public String id() { return id; }
    public Board board() { return board; }
    public PlayerSlot playerH() { return playerH; }
    public PlayerSlot playerV() { return playerV; }

    public GameStatus status() { return status; }
    public void setStatus(GameStatus status) { this.status = status; version++; }

    public Role turn() { return turn; }
    public void setTurn(Role turn) { this.turn = turn; version++; }

    public void toggleTurn() {
        this.turn = (this.turn == Role.H) ? Role.V : Role.H;
        version++;
    }

    public int scoreH() { return scoreH; }
    public int scoreV() { return scoreV; }

    public int scoreOf(Role role) {
        return (role == Role.H) ? scoreH : scoreV;
    }

    public void addScore(Role role, int delta) {
        if (role == Role.H) scoreH += delta; else scoreV += delta;
        version++;
    }

    public int version() { return version; }

    public void recomputeScoresFromBoard() {
        this.scoreH = board.countMarks(Role.H);
        this.scoreV = board.countMarks(Role.V);
        version++;
    }
}
