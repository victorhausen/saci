package com.saci.session;

import com.google.cloud.vertexai.api.Content;
import java.util.List;

/**
 * Defines the contract for a user session.
 * A session is responsible for maintaining the state and history of a conversation.
 */
public interface Session {

    /**
     * Returns the unique identifier for this session.
     *
     * @return The session ID.
     */
    String getSessionId();

    /**
     * Adds a new message to the conversation history.
     *
     * @param message The message content to add.
     */
    void addMessage(Content message);

    /**
     * Returns the complete conversation history for this session.
     *
     * @return An immutable list of all messages in the conversation.
     */
    List<Content> getHistory();

    /**
     * Clears the entire conversation history for this session.
     */
    void clearHistory();
}
