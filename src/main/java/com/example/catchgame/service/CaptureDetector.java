package com.example.catchgame.service;

import com.example.catchgame.domain.*;
import java.util.*;

public final class CaptureDetector {
    private CaptureDetector(){}

    public static List<CaptureEvent> detectCaptures(Board board, Role role, Position... around) {
        Set<Position> candidates = new LinkedHashSet<>();
        for (Position p : around) {
            for (Position n : neighbors4(p)) {
                if (board.isInside(n) && board.get(n) == CellState.EMPTY) {
                    candidates.add(n);
                }
            }
        }

        List<CaptureEvent> events = new ArrayList<>();
        Set<Position> visited = new HashSet<>();

        for (Position start : candidates) {
            if (visited.contains(start)) continue;

            // BFS limitado (early-stop >3)
            List<Position> component = new ArrayList<>();
            boolean closed = true;
            Queue<Position> q = new ArrayDeque<>();
            q.add(start);
            visited.add(start);

            while (!q.isEmpty()) {
                Position cur = q.poll();
                component.add(cur);
                if (component.size() > 3) { // não nos interessa >3
                    closed = false; break;
                }

                for (Position n : neighbors4(cur)) {
                    if (!board.isInside(n)) {
                        // vizinho fora do tabuleiro conta como parede (OK)
                        continue;
                    }
                    CellState cs = board.get(n);
                    if (cs == CellState.EMPTY) {
                        if (!visited.contains(n)) {
                            visited.add(n);
                            q.add(n);
                        }
                    } else {
                    }
                }
            }

            if (closed && isClosedComponent(board, new HashSet<>(component))) {
                events.add(new CaptureEvent(role, new LinkedHashSet<>(component)));
            }
        }

        return events;
    }

    public static int applyCaptures(Board board, Role role, List<CaptureEvent> events) {
        if (events == null || events.isEmpty()) return 0;
        CellState mark = role == Role.H ? CellState.H_MARK : CellState.V_MARK;
        int total = 0;
        for (CaptureEvent ev : events) {
            for (Position p : ev.cells()) {
                board.set(p, mark);
                total++;
            }
        }
        return total;
    }

    private static boolean isClosedComponent(Board board, Set<Position> comp) {
        for (Position p : comp) {
            for (Position n : neighbors4(p)) {
                if (!board.isInside(n)) {
                    continue;
                }
                CellState cs = board.get(n);
                if (cs == CellState.EMPTY && !comp.contains(n)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static List<Position> neighbors4(Position p) {
        return List.of(
                new Position(p.row()-1, p.col()),
                new Position(p.row()+1, p.col()),
                new Position(p.row(), p.col()-1),
                new Position(p.row(), p.col()+1)
        );
    }
}
