# Claude Code SDK for Java

A Java SDK for interacting with Claude Code - Anthropic's interactive AI coding assistant.

## Features

- **Simple API**: Easy-to-use static methods for quick queries
- **Async Support**: Both synchronous and asynchronous operations
- **Interactive Sessions**: Bidirectional conversation support
- **Streaming**: Real-time response streaming
- **Tool Integration**: Support for Claude's tool use capabilities
- **Permission Control**: Fine-grained permission management
- **MCP Server Support**: Integration with Model Context Protocol servers

## Requirements

- Java 11 or higher
- Claude CLI installed and available in PATH
- Maven 3.6+ for building

## Installation

### Maven

Add this dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>com.ctmlab.claudecode</groupId>
    <artifactId>claude-code-sdk-java</artifactId>
    <version>0.0.20</version>
</dependency>
```

### Gradle

Add this to your `build.gradle`:

```gradle
implementation 'com.ctmlab.claudecode:claude-code-sdk-java:0.0.20'
```

## Quick Start

### Simple Query

```java
import com.ctmlab.claudecode.ClaudeCode;
import com.ctmlab.claudecode.types.ResultMessage;

public class Example {
    public static void main(String[] args) {
        // Simple synchronous query
        ResultMessage result = ClaudeCode.query("What is 2 + 2?").block();
        System.out.println(result.getContent());
    }
}
```

### Async Query

```java
import com.ctmlab.claudecode.ClaudeCode;
import java.util.concurrent.CompletableFuture;

CompletableFuture<ResultMessage> future = ClaudeCode.queryAsync("Explain async programming");
future.thenAccept(result -> {
    System.out.println("Response: " + result.getContent());
});
```

### Query with Options

```java
import com.ctmlab.claudecode.ClaudeCode;
import com.ctmlab.claudecode.types.*;

ClaudeCodeOptions options = ClaudeCodeOptions.builder()
    .workingDirectory("/my/project")
    .toolPermission(PermissionMode.ALLOW)
    .commandPermission(PermissionMode.ASK)
    .maxTokens(2000)
    .temperature(0.7)
    .build();

ResultMessage result = ClaudeCode.query("List files in current directory", options).block();
```

### Interactive Conversation

```java
import com.ctmlab.claudecode.ClaudeSDKClient;
import com.ctmlab.claudecode.ClaudeCode;

try (ClaudeSDKClient client = ClaudeCode.createClient()) {
    // Connect to Claude
    client.connect().block();
    
    // Send a message
    client.query("Let's solve a problem step by step").block();
    
    // Receive responses
    client.receiveMessages()
        .subscribe(response -> System.out.println(response));
    
    // Send follow-up
    client.query("What's the first step?").block();
}
```

### Multiple Messages with Context

```java
import com.ctmlab.claudecode.ClaudeCode;
import com.ctmlab.claudecode.types.*;
import java.util.List;

List<Message> messages = List.of(
    SystemMessage.of("You are a Java expert"),
    UserMessage.of("What's the difference between ArrayList and LinkedList?")
);

ResultMessage result = ClaudeCode.query(messages).block();
```

## Configuration Options

### ClaudeCodeOptions

| Option | Type | Default | Description |
|--------|------|---------|-------------|
| `workingDirectory` | String | null | Working directory for Claude operations |
| `toolPermission` | PermissionMode | ASK | Permission mode for tool usage |
| `commandPermission` | PermissionMode | ASK | Permission mode for command execution |
| `allowedTools` | List<String> | null | List of explicitly allowed tools |
| `deniedTools` | List<String> | null | List of explicitly denied tools |
| `allowedCommands` | List<String> | null | List of explicitly allowed commands |
| `deniedCommands` | List<String> | null | List of explicitly denied commands |
| `allowEdit` | Boolean | true | Whether to allow file editing |
| `allowBrowser` | Boolean | true | Whether to allow browser operations |
| `allowScreenshot` | Boolean | true | Whether to allow screenshot operations |
| `verbose` | Boolean | false | Enable verbose output |
| `maxTokens` | Integer | null | Maximum response tokens |
| `temperature` | Double | null | Response temperature (0.0-1.0) |

### Permission Modes

- `ALLOW` - Allow all operations without prompting
- `DENY` - Deny all operations
- `ASK` - Prompt for each operation (default)

## Advanced Features

### Custom Tool Permissions

```java
ClaudeCodeOptions options = ClaudeCodeOptions.builder()
    .toolPermission(PermissionMode.ASK)
    .allowedTools(List.of("read_file", "list_files"))
    .deniedTools(List.of("execute_command"))
    .toolPermissionCallback(context -> {
        // Custom permission logic
        if (context.getToolName().equals("write_file")) {
            return CompletableFuture.completedFuture(
                PermissionResult.deny("File writing not allowed")
            );
        }
        return CompletableFuture.completedFuture(PermissionResult.allow());
    })
    .build();
```

### Streaming Responses

```java
try (ClaudeSDKClient client = ClaudeCode.createClient()) {
    client.connect().block();
    
    client.query("Write a Java program").block();
    
    client.receiveMessages()
        .doOnNext(result -> {
            // Process each response chunk
            result.getContent().forEach(block -> {
                if (block instanceof TextBlock) {
                    System.out.print(((TextBlock) block).getText());
                }
            });
        })
        .blockLast();
}
```

### Interrupt Support

```java
try (ClaudeSDKClient client = ClaudeCode.createClient()) {
    client.connect().block();
    
    // Start a long-running task
    client.query("Count to 1000000").block();
    
    // Interrupt after 2 seconds
    Thread.sleep(2000);
    client.interrupt().block();
    
    // Send new instruction
    client.query("Never mind, what's 2+2?").block();
}
```

## Error Handling

The SDK throws several types of exceptions:

- `ClaudeSDKException` - Base exception for all SDK errors
- `CLINotFoundException` - Claude CLI not found in PATH
- `CLIConnectionException` - Failed to connect to Claude CLI
- `ProcessException` - Process execution errors
- `CLIJSONDecodeException` - JSON parsing errors

```java
try {
    ResultMessage result = ClaudeCode.query("Test query").block();
} catch (CLINotFoundException e) {
    System.err.println("Claude CLI not installed");
} catch (ClaudeSDKException e) {
    System.err.println("SDK error: " + e.getMessage());
}
```

## Building from Source

```bash
# Clone the repository
git clone https://github.com/ctmlab/claude-code-sdk-java.git
cd claude-code-sdk-java

# Build with Maven
mvn clean install

# Run tests
mvn test
```

## Examples

See the `src/main/java/com/ctmlab/claudecode/examples` directory for complete examples:

- `SimpleExample.java` - Basic usage examples
- `InteractiveExample.java` - Interactive conversation examples

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For issues and questions, please open an issue on GitHub or contact support@ctmlab.com.