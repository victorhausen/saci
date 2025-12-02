package com.saci.session;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * A default, in-memory implementation of the {@link SessionManager} interface.
 * This class is thread-safe.
 */
public class InMemorySessionManager implements SessionManager {

    private final ConcurrentMap<String, Session> sessions = new ConcurrentHashMap<>();

    @Override
    public Session createSession(String sessionId) {
        InMemorySession session = new InMemorySession(sessionId);
        sessions.put(session.getSessionId(), session);
        return session;
    }

    @Override
    public Optional<Session> getSession(String sessionId) {
        return Optional.ofNullable(sessions.get(sessionId));
    }
}
