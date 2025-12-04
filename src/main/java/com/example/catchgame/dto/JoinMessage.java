package com.example.catchgame.dto;

public record JoinMessage(
        String type,
        String desiredRole,
        String displayName
) {}
