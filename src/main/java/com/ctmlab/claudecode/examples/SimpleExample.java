package com.ctmlab.claudecode.examples;

import com.ctmlab.claudecode.ClaudeCode;
import com.ctmlab.claudecode.types.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Simple examples of using the Claude Code SDK.
 */
public class SimpleExample {
    
    public static void main(String[] args) {
        // Example 1: Simple synchronous query
        simpleQuery();
        
        // Example 2: Query with options
        queryWithOptions();
        
        // Example 3: Async query
        asyncQuery();
        
        // Example 4: Multiple messages
        multipleMessages();
    }
    
    /**
     * Example 1: Simple synchronous query
     */
    public static void simpleQuery() {
        System.out.println("=== Simple Query Example ===");
        
        try {
            ResultMessage result = ClaudeCode.query("What is 2 + 2?").block();
            System.out.println("Response: " + extractText(result));
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Example 2: Query with custom options
     */
    public static void queryWithOptions() {
        System.out.println("\n=== Query with Options Example ===");
        
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .workingDirectory(System.getProperty("user.dir"))
            .toolPermission(PermissionMode.ALLOW)
            .commandPermission(PermissionMode.ASK)
            .verbose(true)
            .maxTokens(1000)
            .temperature(0.7)
            .build();
        
        try {
            ResultMessage result = ClaudeCode.query(
                "List the files in the current directory",
                options
            ).block();
            System.out.println("Response: " + extractText(result));
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Example 3: Asynchronous query
     */
    public static void asyncQuery() {
        System.out.println("\n=== Async Query Example ===");
        
        CompletableFuture<ResultMessage> future = ClaudeCode.queryAsync(
            "Explain the benefits of async programming"
        );
        
        future.thenAccept(result -> {
            System.out.println("Async Response: " + extractText(result));
        }).exceptionally(error -> {
            System.err.println("Async Error: " + error.getMessage());
            return null;
        });
        
        // Wait for completion
        future.join();
    }
    
    /**
     * Example 4: Multiple messages with context
     */
    public static void multipleMessages() {
        System.out.println("\n=== Multiple Messages Example ===");
        
        List<Message> messages = List.of(
            SystemMessage.of("You are a helpful assistant specialized in Java programming"),
            UserMessage.of("What's the difference between ArrayList and LinkedList in Java?")
        );
        
        try {
            ResultMessage result = ClaudeCode.query(messages).block();
            System.out.println("Response: " + extractText(result));
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Helper method to extract text from result message
     */
    private static String extractText(ResultMessage result) {
        if (result.getContent() != null && !result.getContent().isEmpty()) {
            StringBuilder text = new StringBuilder();
            for (ContentBlock block : result.getContent()) {
                if (block instanceof TextBlock) {
                    text.append(((TextBlock) block).getText()).append("\n");
                }
            }
            return text.toString();
        }
        return "No text content";
    }
}