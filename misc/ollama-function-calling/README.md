# Ollama Function Calling

Minimal Spring AI sample showing local function calling with Ollama and `ChatClient`.

Uses a single `@Tool` method (`getWeather`) returning mock data, with `SimpleLoggerAdvisor` enabled to log tool calls. No external APIs or keys required.

## Flow

```mermaid
sequenceDiagram
    actor User
    participant API as AssistantController
    participant LLM as Ollama (llama3.2:3b)
    participant Tool as WeatherTools (@Tool)

    User->>API: POST /api/assistant/chat
    API->>LLM: Prompt + getWeather tool schema
    LLM-->>API: ToolCall: getWeather(city="Atlanta")
    API->>Tool: getWeather("Atlanta")
    Tool-->>API: WeatherResponse("Atlanta", "72°F", "Partly Cloudy")
    API->>LLM: Tool result
    LLM-->>API: Final answer
    API-->>User: "The current weather in Atlanta is 72°F and Partly Cloudy."
```

## Prerequisites
* Java 17+
* [Ollama](https://ollama.com/) running locally with `llama3.2:3b`:
  ```bash
  ollama pull llama3.2:3b
  ```
This sample has been tested with `llama3.2:3b`.

## Run

From `misc/ollama-function-calling`:

```bash
./mvnw spring-boot:run
```

## Test

**macOS / Linux / Git Bash:**
```bash
curl -X POST http://localhost:8080/api/assistant/chat -H "Content-Type: application/json" -d '{"message":"What is the weather in Atlanta?"}'
```

**Windows Command Prompt (`cmd.exe`):**
```cmd
curl -X POST http://localhost:8080/api/assistant/chat -H "Content-Type: application/json" -d "{\"message\":\"What is the weather in Atlanta?\"}"
```
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/assistant/chat" -Method Post -ContentType "application/json" -Body '{"message":"What is the weather in Atlanta?"}'
```
## Expected Output

```text
The current weather in Atlanta is 72°F and Partly Cloudy.
```

The weather tool returns fixed mock data for demonstration purposes. The model's response wording may vary, but the temperature and weather conditions should match the tool result.


## Observing Tool Calling

The sample uses `SimpleLoggerAdvisor` to log the interactions between
`ChatClient` and the model.

Debug logging is enabled in `application.properties`:

```properties
logging.level.org.springframework.ai.chat.client.advisor=DEBUG
```

When you send a weather query, you can observe the following interactions
in the application console.

### 1. Tool Call

The model identifies the appropriate tool and generates the arguments
from the user's query.

```text
ToolCall[
    id=call_5phj60e8,
    type=function,
    name=getWeather,
    arguments={"city":"Atlanta"}
]
```

### 2. Tool Execution and Response

Spring AI invokes the `getWeather` method annotated with `@Tool` and
sends the result back to the model.

```text
ToolResponseMessage{
    parts=[ToolResultPart[
        id=call_5phj60e8,
        name=getWeather,
        content=[TextPart[
            text={"city":"Atlanta","temperature":"72°F","condition":"Partly Cloudy"}
        ]],
        isError=false
    ]],
    messageType=TOOL
}
```

### 3. Final Model Response

The model uses the tool result to generate a natural language response.

```json
{
    "messageType": "ASSISTANT",
    "text": "The current weather in Atlanta is partly cloudy with a temperature of 72°F.",
    "toolCalls": []
}
```

> **Note:** Log excerpts have been abbreviated for readability.
> The weather tool returns mock data. Tool call IDs and model response
> wording may vary between requests.