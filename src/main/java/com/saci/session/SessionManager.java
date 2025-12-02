package com.saci.session;

import java.util.Optional;

/**
 * Manages the lifecycle of user sessions.
 */
public interface SessionManager {

    /**
     * Creates a new session with the specified ID.
     *
     * @param sessionId The unique identifier for the new session.
     * @return The newly created session.
     */
    Session createSession(String sessionId);

    /**
     * Retrieves an existing session by its ID.
     *
     * @param sessionId The ID of the session to retrieve.
     * @return An {@link Optional} containing the session if found, or an empty Optional otherwise.
     */
    Optional<Session> getSession(String sessionId);
}
