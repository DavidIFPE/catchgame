package com.example.catchgame.util;

import jakarta.websocket.Session;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Collection;

public final class SessionRegistry {
    private static final ConcurrentHashMap<String, Session> SESSIONS = new ConcurrentHashMap<>();
    private SessionRegistry(){}

    public static void add(Session s) { SESSIONS.put(s.getId(), s); }
    public static void remove(Session s) { SESSIONS.remove(s.getId()); }
    public static Session get(String id) { return SESSIONS.get(id); }
    public static Collection<Session> all() { return SESSIONS.values(); }
}

