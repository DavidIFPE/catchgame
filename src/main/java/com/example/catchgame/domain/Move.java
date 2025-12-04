package com.example.catchgame.domain;

import java.time.Instant;
import java.util.Objects;

public final class Move {
    private final Role role;
    private final Position first;
    private final String clientMsgId;
    private final Instant timestamp;

    public Move(Role role, Position first, String clientMsgId, Instant timestamp) {
        this.role = role;
        this.first = first;
        this.clientMsgId = clientMsgId;
        this.timestamp = timestamp == null ? Instant.now() : timestamp;
    }

    public Role role() { return role; }
    public Position first() { return first; }
    public String clientMsgId() { return clientMsgId; }
    public Instant timestamp() { return timestamp; }

    @Override
    public String toString() {
        return "Move{" + role + ", first=" + first + ", clientMsgId=" + clientMsgId + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Move)) return false;
        Move move = (Move) o;
        return role == move.role &&
                Objects.equals(first, move.first) &&
                Objects.equals(clientMsgId, move.clientMsgId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(role, first, clientMsgId);
    }
}
