package com.example.catchgame.util;

import jakarta.websocket.Session;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

public final class Broadcaster {
    private static final Jsonb JSONB = JsonbBuilder.create();

    private Broadcaster() { }

    public static void toAll(Object msg) {
        if (msg == null) return;

        String json;
        try {
            json = JSONB.toJson(msg);
        } catch (Exception e) {
            return;
        }

        for (Session s : SessionRegistry.all()) {
            if (s != null && s.isOpen()) {
                try {
                    s.getBasicRemote().sendText(json);
                } catch (Exception ignored) {
                }
            }
        }
    }

    public static void to(Session s, Object msg) {
        if (s == null || !s.isOpen() || msg == null) return;

        try {
            String json = JSONB.toJson(msg);
            s.getBasicRemote().sendText(json);
        } catch (Exception ignored) {
        }
    }
}
