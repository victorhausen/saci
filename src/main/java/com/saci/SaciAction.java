package com.saci;

import java.util.Map;

/**
 * A functional interface representing a single action that can be executed by the Saci client.
 * Developers implement this interface to define the logic for a tool that can be called by the AI model.
 */
@FunctionalInterface
public interface SaciAction {

    /**
     * Executes the action with the given parameters.
     *
     * @param parameters A map of parameter names to their values, as provided by the AI model.
     * @return The result of the execution, which will be sent back to the AI model.
     * @throws Exception if an error occurs during execution. The Saci framework will handle this exception.
     */
    Object execute(Map<String, Object> parameters) throws Exception;
}
