package com.example.catchgame.domain;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public final class CaptureEvent {
    private final Role role;
    private final Set<Position> cells; // posições capturadas

    public CaptureEvent(Role role, Set<Position> cells) {
        this.role = role;
        this.cells = Collections.unmodifiableSet(new LinkedHashSet<>(cells));
    }

    public Role role() { return role; }
    public Set<Position> cells() { return cells; }

    public int size() { return cells.size(); }

    @Override
    public String toString() {
        return "CaptureEvent{" + role + ", size=" + size() + ", cells=" + cells + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CaptureEvent)) return false;
        CaptureEvent that = (CaptureEvent) o;
        return role == that.role && Objects.equals(cells, that.cells);
    }

    @Override
    public int hashCode() {
        return Objects.hash(role, cells);
    }
}
