package com.saci;

import com.google.cloud.vertexai.api.Content;
import com.google.cloud.vertexai.api.FunctionCall;
import com.google.cloud.vertexai.api.GenerateContentResponse;
import com.google.cloud.vertexai.api.Part;
import com.google.protobuf.Struct;
import com.google.cloud.vertexai.generativeai.GenerativeModel;
import com.google.protobuf.Value;
import com.saci.exception.SaciExecutionException;
import com.saci.session.Session;
import com.saci.session.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SaciClientTest {

    @Mock
    private GenerativeModel generativeModel;

    @Mock
    private SessionManager sessionManager;

    @Mock
    private Session session;

    private SaciClient saciClient;

    @BeforeEach
    void setUp() throws Exception {
        // Use reflection to access the private constructor for testing
        Constructor<SaciClient> constructor = SaciClient.class.getDeclaredConstructor(
            GenerativeModel.class,
            SessionManager.class,
            Map.class
        );
        constructor.setAccessible(true);
        // Initialize with an empty map; tests that need tools will re-initialize
        saciClient = constructor.newInstance(generativeModel, sessionManager, Collections.emptyMap());
    }

    @Test
    void testProcessMessage_simpleResponse() throws SaciExecutionException, IOException {
        String sessionId = "test-session";
        String prompt = "Hello";
        String expectedResponse = "Hi there!";

        when(sessionManager.getSession(sessionId)).thenReturn(Optional.of(session));

        GenerateContentResponse fakeResponse = GenerateContentResponse.newBuilder()
                .addCandidates(com.google.cloud.vertexai.api.Candidate.newBuilder()
                        .setContent(Content.newBuilder()
                                .addParts(Part.newBuilder().setText(expectedResponse))))
                .build();
        when(generativeModel.generateContent(any(java.util.List.class))).thenReturn(fakeResponse);

        String actualResponse = saciClient.processMessage(sessionId, prompt);

        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void testProcessMessage_functionCallingWorkflow() throws Exception {
        String sessionId = "test-session-2";
        String prompt = "What's the weather in New York?";
        String toolName = "getWeather";
        String finalResponse = "It's sunny in New York.";

        // Mock the SaciAction for the getWeather tool
        SaciAction weatherAction = (parameters) -> {
            assertEquals("New York", parameters.get("city"));
            return "The weather is great!";
        };
        ToolDefinition weatherTool = ToolDefinition.builder()
                .name(toolName)
                .description("Gets the weather")
                .action(weatherAction)
                .build();

        // Re-initialize SaciClient with the tool
        Constructor<SaciClient> constructor = SaciClient.class.getDeclaredConstructor(
            GenerativeModel.class,
            SessionManager.class,
            Map.class
        );
        constructor.setAccessible(true);
        saciClient = constructor.newInstance(generativeModel, sessionManager, Collections.singletonMap(toolName, weatherTool));

        when(sessionManager.getSession(sessionId)).thenReturn(Optional.of(session));

        // 1. First response from model: A function call
        Struct args = Struct.newBuilder()
                .putFields("city", Value.newBuilder().setStringValue("New York").build())
                .build();
        FunctionCall functionCall = FunctionCall.newBuilder().setName(toolName).setArgs(args).build();
        GenerateContentResponse functionCallResponse = GenerateContentResponse.newBuilder()
                .addCandidates(com.google.cloud.vertexai.api.Candidate.newBuilder()
                        .setContent(Content.newBuilder()
                                .addParts(Part.newBuilder().setFunctionCall(functionCall))))
                .build();

        // 2. Second response from model: The final text answer
        GenerateContentResponse finalApiResponse = GenerateContentResponse.newBuilder()
                .addCandidates(com.google.cloud.vertexai.api.Candidate.newBuilder()
                        .setContent(Content.newBuilder()
                                .addParts(Part.newBuilder().setText(finalResponse))))
                .build();

        when(generativeModel.generateContent(any(java.util.List.class)))
            .thenReturn(functionCallResponse) // First call returns a function call
            .thenReturn(finalApiResponse);   // Second call returns the final text

        // Process the message
        String actualResponse = saciClient.processMessage(sessionId, prompt);

        // We expect 4 messages to be added: user prompt, model response (function call), tool response, and final model response
        verify(session, times(4)).addMessage(any(Content.class));

        // Verify the final response
        assertEquals(finalResponse, actualResponse);
    }
}
