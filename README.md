# Saci: A Java Library for AI-Powered, Action-Oriented Applications

Saci is a powerful and flexible Java library designed to help developers build applications that can understand and act on natural language prompts. By integrating with Google's Gemini models, Saci allows you to define a set of tools (or "actions") that the AI can use to perform tasks, interact with external systems, and respond intelligently to user requests.

## Key Features

*   **Natural Language Understanding:** Leverages the power of Gemini to interpret user prompts and determine the correct course of action.
*   **Tool-Based Architecture:** Define custom tools as simple Java classes. Saci handles the complex interaction with the AI model, allowing it to call your code when appropriate.
*   **Stateful Conversations:** Built-in session management maintains the context of a conversation, allowing for multi-turn interactions.
*   **Secure:** Securely handles your Gemini API key and provides a safe way to interact with the AI model.
*   **Extensible:** Provides interfaces for session management, allowing you to implement custom persistence strategies if needed.

## Getting Started

### Prerequisites

*   Java 21 or higher
*   Maven

### Installation

To include Saci in your Maven project, add the following dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>com.saci</groupId>
    <artifactId>saci</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### Configuration

Before you can use the Saci client, you'll need to configure it with your Google Cloud project details and a service account key that has access to the Vertex AI API.

1.  **Enable the Vertex AI API:** In your Google Cloud project, make sure the Vertex AI API is enabled.
2.  **Create a Service Account:** Create a service account and grant it the "Vertex AI User" role. Download the JSON key file for this service account.

Now, you can configure the `SaciClient` using its builder:

```java
import com.saci.SaciClient;

public class Main {
    public static void main(String[] args) throws Exception {
        SaciClient client = SaciClient.builder()
                .withProjectId("your-gcp-project-id")
                .withLocation("us-central1")
                .withModelName("gemini-1.5-flash-001")
                .withFirebaseCredentials("/path/to/your/serviceAccountKey.json")
                .build();
    }
}
```

## Usage

### Defining a Tool

A "tool" is a custom action that you want the AI to be able to perform. To create a tool, you need to implement the `SaciAction` interface and wrap it in a `ToolDefinition`.

```java
import com.saci.SaciAction;
import com.saci.ToolDefinition;

public class WeatherTool {
    public static ToolDefinition create() {
        SaciAction action = (parameters) -> {
            String city = (String) parameters.get("city");
            // In a real application, you would call a weather API here.
            return "The weather in " + city + " is sunny.";
        };

        return ToolDefinition.builder()
                .name("getWeather")
                .description("Gets the current weather for a specified city.")
                .action(action)
                .build();
    }
}
```

### Registering the Tool

Once you have defined a tool, you need to register it with the `SaciClient`:

```java
SaciClient client = SaciClient.builder()
        // ... other configurations
        .registerTool(WeatherTool.create())
        .build();
```

### Processing a Prompt

Now you're ready to process user prompts. The `processMessage` method takes a session ID and the user's text. Saci will automatically handle calling your tools if the AI determines it's necessary.

```java
String sessionId = "user-123";
String prompt = "What's the weather like in London?";
String response = client.processMessage(sessionId, prompt);

System.out.println(response);
// Output: The weather in London is sunny.
```

## Security

Saci is designed with security in mind. Your Google Cloud service account key is used to authenticate with the Vertex AI API and is handled securely by the official Google Cloud SDK. The key is never logged or stored by the Saci library.

---

*This project was created by Jules, an AI software engineer.*
