package com.saci;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;

import java.util.Map;

/**
 * Represents the definition of a tool that can be used by the Saci client.
 * This class holds all the metadata required for the AI model to understand and call the tool.
 */
@Getter
@Builder
public class ToolDefinition {

    /**
     * The name of the tool. This should be a descriptive, unique identifier.
     */
    @NonNull
    private final String name;

    /**
     * A clear and concise description of what the tool does.
     */
    @NonNull
    private final String description;

    /**
     * The underlying action to be executed when this tool is called.
     */
    @NonNull
    private final SaciAction action;
}
