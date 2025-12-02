package com.saci.example;

import com.saci.SaciAction;
import com.saci.SaciClient;
import com.saci.ToolDefinition;

public class Main {
    public static void main(String[] args) {
        try {
            // Define a simple tool to get the weather
            SaciAction weatherAction = (parameters) -> {
                String city = (String) parameters.get("city");
                if (city == null || city.isEmpty()) {
                    return "Please specify a city.";
                }
                // In a real application, you would call a weather API here
                return "The weather in " + city + " is sunny with a high of 25°C.";
            };

            ToolDefinition weatherTool = ToolDefinition.builder()
                    .name("getWeather")
                    .description("Gets the current weather for a specified city.")
                    .action(weatherAction)
                    .build();

            // Configure and build the Saci client
            SaciClient client = SaciClient.builder()
                    .withProjectId("your-gcp-project-id") // <-- Replace with your GCP project ID
                    .withLocation("us-central1")
                    .withModelName("gemini-1.5-flash-001")
                    .withFirebaseCredentials("/path/to/your/serviceAccountKey.json") // <-- Replace with your service account key
                    .registerTool(weatherTool)
                    .build();

            // Process a prompt
            String sessionId = "user-123";
            String prompt = "What's the weather like in Toronto?";
            String response = client.processMessage(sessionId, prompt);

            System.out.println("User Prompt: " + prompt);
            System.out.println("Saci Response: " + response);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
