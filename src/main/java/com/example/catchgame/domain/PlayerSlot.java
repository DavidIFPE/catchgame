package com.example.catchgame.domain;

import java.util.Objects;

public final class PlayerSlot {
    private final Role role;
    private String connectionId; // pode ser null enquanto desocupado
    private String displayName;  // opcional (para UI)

    public PlayerSlot(Role role) {
        this.role = role;
    }

    public Role role() { return role; }

    public String connectionId() { return connectionId; }
    public void setConnectionId(String connectionId) { this.connectionId = connectionId; }

    public String displayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public boolean isOccupied() {
        return connectionId != null && !connectionId.isBlank();
    }

    @Override
    public String toString() {
        return "PlayerSlot{" + role + ", conn=" + connectionId + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlayerSlot)) return false;
        PlayerSlot that = (PlayerSlot) o;
        return role == that.role && Objects.equals(connectionId, that.connectionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(role, connectionId);
    }
}
