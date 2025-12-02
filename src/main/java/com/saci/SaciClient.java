package com.saci;

import com.google.cloud.vertexai.VertexAI;
import com.google.cloud.vertexai.api.Content;
import com.google.cloud.vertexai.api.FunctionCall;
import com.google.cloud.vertexai.api.GenerateContentResponse;
import com.google.cloud.vertexai.api.Part;
import com.google.cloud.vertexai.api.Tool;
import com.google.cloud.vertexai.generativeai.ContentMaker;
import com.google.cloud.vertexai.generativeai.GenerativeModel;
import com.google.cloud.vertexai.generativeai.PartMaker;
import com.google.cloud.vertexai.generativeai.ResponseHandler;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.protobuf.Value;
import com.saci.exception.SaciExecutionException;
import com.saci.session.InMemorySessionManager;
import com.saci.session.Session;
import com.saci.session.SessionManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The main client for interacting with the Saci library.
 * Use the {@link #builder()} to construct an instance.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class SaciClient {

    private final GenerativeModel generativeModel;
    private final SessionManager sessionManager;
    private final Map<String, ToolDefinition> tools;

    /**
     * Processes a user's natural language prompt, handling tool calls if necessary.
     *
     * @param sessionId The unique ID for the user's session.
     * @param prompt    The user's text prompt.
     * @return The AI model's final text response after any tool executions.
     * @throws SaciExecutionException if an error occurs during tool execution.
     * @throws IOException if a communication error occurs with the AI model.
     */
    public String processMessage(String sessionId, String prompt) throws SaciExecutionException, IOException {
        Session session = sessionManager.getSession(sessionId)
                .orElseGet(() -> sessionManager.createSession(sessionId));

        Content userContent = ContentMaker.fromMultiModalData(prompt);
        session.addMessage(userContent);

        while (true) {
            GenerateContentResponse response = generativeModel.generateContent(session.getHistory());
            Content modelResponse = response.getCandidates(0).getContent();
            session.addMessage(modelResponse);

            if (!modelResponse.getParts(0).hasFunctionCall()) {
                return ResponseHandler.getText(response);
            }

            FunctionCall functionCall = modelResponse.getParts(0).getFunctionCall();
            String functionName = functionCall.getName();
            ToolDefinition tool = tools.get(functionName);

            if (tool == null) {
                throw new SaciExecutionException("Model requested an unknown tool: " + functionName);
            }

            try {
                Map<String, Object> arguments = convertValueMap(functionCall.getArgs().getFieldsMap());
                Object result = tool.getAction().execute(arguments);
                Part functionResponsePart = PartMaker.fromFunctionResponse(functionName, Collections.singletonMap("result", result));

                Content functionResponseContent = ContentMaker.fromMultiModalData(functionResponsePart);
                session.addMessage(functionResponseContent);
            } catch (Exception e) {
                throw new SaciExecutionException("Error executing tool '" + functionName + "'", e);
            }
        }
    }

    private Map<String, Object> convertValueMap(Map<String, Value> valueMap) {
        return valueMap.entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getKey, e -> convertValueToObject(e.getValue())));
    }

    private Object convertValueToObject(Value value) {
        switch (value.getKindCase()) {
            case NULL_VALUE:
                return null;
            case NUMBER_VALUE:
                return value.getNumberValue();
            case STRING_VALUE:
                return value.getStringValue();
            case BOOL_VALUE:
                return value.getBoolValue();
            case STRUCT_VALUE:
                return convertValueMap(value.getStructValue().getFieldsMap());
            case LIST_VALUE:
                return value.getListValue().getValuesList().stream()
                        .map(this::convertValueToObject)
                        .collect(Collectors.toList());
            default:
                return null;
        }
    }


    public static SaciClientBuilder builder() {
        return new SaciClientBuilder();
    }

    /**
     * A builder for creating configured instances of {@link SaciClient}.
     */
    public static class SaciClientBuilder {
        private String projectId;
        private String location;
        private String modelName;
        private FirebaseOptions firebaseOptions;
        private SessionManager sessionManager;
        private final Map<String, ToolDefinition> tools = new HashMap<>();

        public SaciClientBuilder withProjectId(String projectId) {
            this.projectId = projectId;
            return this;
        }

        public SaciClientBuilder withLocation(String location) {
            this.location = location;
            return this;
        }

        public SaciClientBuilder withModelName(String modelName) {
            this.modelName = modelName;
            return this;
        }

        public SaciClientBuilder withFirebaseCredentials(String pathToServiceAccountKey) throws IOException {
            FileInputStream serviceAccount = new FileInputStream(pathToServiceAccountKey);
            this.firebaseOptions = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .build();
            return this;
        }

        public SaciClientBuilder withSessionManager(SessionManager sessionManager) {
            this.sessionManager = sessionManager;
            return this;
        }

        public SaciClientBuilder registerTool(ToolDefinition tool) {
            tools.put(tool.getName(), tool);
            return this;
        }

        public SaciClient build() throws IOException {
            if (FirebaseApp.getApps().isEmpty() && firebaseOptions != null) {
                FirebaseApp.initializeApp(firebaseOptions);
            }

            VertexAI vertexAI = new VertexAI(projectId, location);

            List<Tool> apiTools = tools.values().stream()
                .map(toolDef -> Tool.newBuilder()
                        .addFunctionDeclarations(com.google.cloud.vertexai.api.FunctionDeclaration.newBuilder()
                                .setName(toolDef.getName())
                                .setDescription(toolDef.getDescription())
                                .build())
                        .build())
                .collect(Collectors.toList());

            GenerativeModel generativeModel = new GenerativeModel(modelName, vertexAI);
            if (!apiTools.isEmpty()) {
                generativeModel = generativeModel.withTools(apiTools);
            }

            SessionManager sm = (sessionManager != null) ? sessionManager : new InMemorySessionManager();

            return new SaciClient(generativeModel, sm, new HashMap<>(tools));
        }
    }
}
