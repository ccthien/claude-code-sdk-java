package com.ctmlab.claudecode.examples;

import com.ctmlab.claudecode.types.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Simple example demonstrating the Claude Code SDK API structure.
 * 
 * Note: This example shows the API usage patterns. For actual Claude CLI integration,
 * the CLI needs to be running in the appropriate mode.
 */
public class SimpleMockExample {
    
    public static void main(String[] args) {
        System.out.println("=== Claude Code SDK for Java - API Demo ===");
        System.out.println("Package: com.ctmlab.claudecode");
        System.out.println("Version: 0.0.20\n");
        
        demonstrateMessageTypes();
        demonstrateContentBlocks();
        demonstrateOptions();
        demonstrateResultStructure();
    }
    
    /**
     * Demonstrate different message types
     */
    private static void demonstrateMessageTypes() {
        System.out.println("1. MESSAGE TYPES");
        System.out.println("─".repeat(40));
        
        // User message
        UserMessage userMsg = UserMessage.of("Hello Claude");
        System.out.println("UserMessage:");
        System.out.println("  Role: " + userMsg.getRole());
        System.out.println("  Content: " + userMsg.getContent());
        
        // System message
        SystemMessage sysMsg = SystemMessage.of("You are a helpful assistant");
        System.out.println("\nSystemMessage:");
        System.out.println("  Role: " + sysMsg.getRole());
        System.out.println("  Content: " + sysMsg.getContent());
        
        // Assistant message with content blocks
        AssistantMessage assistantMsg = new AssistantMessage("I can help!");
        assistantMsg.setContentBlocks(List.of(
            TextBlock.of("I can help with that!")
        ));
        System.out.println("\nAssistantMessage:");
        System.out.println("  Role: " + assistantMsg.getRole());
        System.out.println("  Content: " + assistantMsg.getContent());
        System.out.println();
    }
    
    /**
     * Demonstrate content block types
     */
    private static void demonstrateContentBlocks() {
        System.out.println("2. CONTENT BLOCKS");
        System.out.println("─".repeat(40));
        
        // Text block
        TextBlock textBlock = TextBlock.of("This is a text response");
        System.out.println("TextBlock:");
        System.out.println("  Type: " + textBlock.getType());
        System.out.println("  Text: " + textBlock.getText());
        
        // Tool use block
        ToolUseBlock toolUse = ToolUseBlock.builder()
            .id("tool-123")
            .name("Read")
            .input(java.util.Map.of("file", "README.md"))
            .build();
        System.out.println("\nToolUseBlock:");
        System.out.println("  Type: " + toolUse.getType());
        System.out.println("  Name: " + toolUse.getName());
        System.out.println("  Input: " + toolUse.getInput());
        
        // Tool result block
        ToolResultBlock toolResult = ToolResultBlock.builder()
            .toolUseId("tool-123")
            .content("File contents here...")
            .isError(false)
            .build();
        System.out.println("\nToolResultBlock:");
        System.out.println("  Type: " + toolResult.getType());
        System.out.println("  Content: " + toolResult.getContent());
        System.out.println();
    }
    
    /**
     * Demonstrate configuration options
     */
    private static void demonstrateOptions() {
        System.out.println("3. CONFIGURATION OPTIONS");
        System.out.println("─".repeat(40));
        
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .workingDirectory("/my/project")
            .toolPermission(PermissionMode.ALLOW)
            .commandPermission(PermissionMode.ASK)
            .allowedTools(List.of("Read", "Write", "Glob"))
            .deniedTools(List.of("Bash"))
            .maxTokens(1000)
            .temperature(0.7)
            .verbose(true)
            .build();
        
        System.out.println("ClaudeCodeOptions:");
        System.out.println("  Working Dir: " + options.getWorkingDirectory());
        System.out.println("  Tool Permission: " + options.getToolPermission());
        System.out.println("  Command Permission: " + options.getCommandPermission());
        System.out.println("  Allowed Tools: " + options.getAllowedTools());
        System.out.println("  Denied Tools: " + options.getDeniedTools());
        System.out.println("  Max Tokens: " + options.getMaxTokens());
        System.out.println("  Temperature: " + options.getTemperature());
        System.out.println("  Verbose: " + options.getVerbose());
        System.out.println();
    }
    
    /**
     * Demonstrate result message structure
     */
    private static void demonstrateResultStructure() {
        System.out.println("4. RESULT MESSAGE STRUCTURE");
        System.out.println("─".repeat(40));
        
        // Create a mock result
        List<ContentBlock> content = new ArrayList<>();
        content.add(TextBlock.of("The answer is 4"));
        
        ResultMessage result = ResultMessage.builder()
            .type("result")
            .content(content)
            .interrupted(false)
            .build();
        
        System.out.println("ResultMessage:");
        System.out.println("  Type: " + result.getType());
        System.out.println("  Interrupted: " + result.getInterrupted());
        System.out.println("  Content blocks: " + result.getContent().size());
        
        for (ContentBlock block : result.getContent()) {
            if (block instanceof TextBlock) {
                System.out.println("    TextBlock: " + ((TextBlock) block).getText());
            }
        }
        
        System.out.println("\n" + "═".repeat(40));
        System.out.println("API USAGE EXAMPLES:");
        System.out.println("═".repeat(40));
        
        System.out.println("\n// Simple query");
        System.out.println("ResultMessage result = ClaudeCode.query(\"Hello\").block();");
        
        System.out.println("\n// Async query");
        System.out.println("CompletableFuture<ResultMessage> future = ");
        System.out.println("    ClaudeCode.queryAsync(\"Hello\");");
        
        System.out.println("\n// Query with options");
        System.out.println("ClaudeCodeOptions options = ClaudeCodeOptions.builder()");
        System.out.println("    .toolPermission(PermissionMode.ALLOW)");
        System.out.println("    .build();");
        System.out.println("ResultMessage result = ClaudeCode.query(\"Hello\", options).block();");
        
        System.out.println("\n// Interactive client");
        System.out.println("try (ClaudeSDKClient client = ClaudeCode.createClient()) {");
        System.out.println("    client.connect().block();");
        System.out.println("    client.query(\"Hello\").block();");
        System.out.println("    client.receiveMessages().subscribe(System.out::println);");
        System.out.println("}");
    }
}