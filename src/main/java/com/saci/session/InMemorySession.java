package com.saci.session;

import com.google.cloud.vertexai.api.Content;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A default, in-memory implementation of the {@link Session} interface.
 * This class is thread-safe.
 */
public class InMemorySession implements Session {

    @Getter
    private final String sessionId;
    private final List<Content> history;

    public InMemorySession(String sessionId) {
        this.sessionId = sessionId;
        this.history = new CopyOnWriteArrayList<>();
    }

    @Override
    public void addMessage(Content message) {
        history.add(message);
    }

    @Override
    public List<Content> getHistory() {
        return Collections.unmodifiableList(new ArrayList<>(history));
    }

    @Override
    public void clearHistory() {
        history.clear();
    }
}
