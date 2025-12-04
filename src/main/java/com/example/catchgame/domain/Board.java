package com.example.catchgame.domain;

import java.util.Arrays;
import java.util.Optional;

public final class Board {
    public static final int SIZE = 8;

    private final CellState[][] cells;

    public Board() {
        this.cells = new CellState[SIZE][SIZE];
        clear();
    }

    public void clear() {
        for (int r = 0; r < SIZE; r++) {
            Arrays.fill(cells[r], CellState.EMPTY);
        }
    }

    public CellState[][] snapshot() {
        CellState[][] copy = new CellState[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            System.arraycopy(cells[r], 0, copy[r], 0, SIZE);
        }
        return copy;
    }

    public boolean isInside(Position p) {
        return p != null && p.row() >= 0 && p.row() < SIZE && p.col() >= 0 && p.col() < SIZE;
    }

    public CellState get(Position p) {
        if (!isInside(p)) throw new IndexOutOfBoundsException("Posição fora do tabuleiro: " + p);
        return cells[p.row()][p.col()];
    }

    public void set(Position p, CellState state) {
        if (!isInside(p)) throw new IndexOutOfBoundsException("Posição fora do tabuleiro: " + p);
        cells[p.row()][p.col()] = state;
    }

    public boolean isEmpty(Position p) {
        return get(p).isEmpty();
    }

    public Optional<Position> secondCellFor(Role role, Position first) {
        Position second = role.isHorizontal() ? first.right() : first.down();
        return isInside(second) ? Optional.of(second) : Optional.empty();
    }

    public int countEmpty() {
        int count = 0;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (cells[r][c] == CellState.EMPTY) count++;
            }
        }
        return count;
    }

    public int countMarks(Role role) {
        CellState mark = (role == Role.H) ? CellState.H_MARK : CellState.V_MARK;
        int count = 0;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (cells[r][c] == mark) count++;
            }
        }
        return count;
    }

    public String[][] encodeForClient() {
        String[][] out = new String[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                out[r][c] = switch (cells[r][c]) {
                    case EMPTY   -> "E";
                    case H_BLOCK -> "H";
                    case V_BLOCK -> "V";
                    case H_MARK  -> "HX";
                    case V_MARK  -> "VX";
                };
            }
        }
        return out;
    }
}
