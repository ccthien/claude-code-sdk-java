package com.ctmlab.claudecode.examples;

import com.ctmlab.claudecode.ClaudeCode;
import com.ctmlab.claudecode.ClaudeSDKClient;
import com.ctmlab.claudecode.types.*;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.Scanner;

/**
 * Interactive example showing bidirectional conversation with Claude Code.
 */
public class InteractiveExample {
    
    public static void main(String[] args) {
        // Example 1: Interactive conversation
        interactiveConversation();
        
        // Example 2: Streaming responses
        // streamingExample();
    }
    
    /**
     * Example of interactive conversation
     */
    public static void interactiveConversation() {
        System.out.println("=== Interactive Conversation Example ===");
        System.out.println("Type 'exit' to end the conversation\n");
        
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .workingDirectory(System.getProperty("user.dir"))
            .toolPermission(PermissionMode.ASK)
            .build();
        
        try (ClaudeSDKClient client = ClaudeCode.createClient(options);
             Scanner scanner = new Scanner(System.in)) {
            
            // Connect with empty initial message stream
            client.connect().block(Duration.ofSeconds(10));
            System.out.println("Connected to Claude Code. Start typing your questions:\n");
            
            // Start receiving messages in background
            client.receiveMessages()
                .subscribe(
                    result -> {
                        System.out.println("Claude: " + extractText(result));
                        System.out.print("You: ");
                    },
                    error -> System.err.println("Error: " + error.getMessage()),
                    () -> System.out.println("Conversation ended")
                );
            
            // Interactive loop
            while (true) {
                System.out.print("You: ");
                String input = scanner.nextLine();
                
                if ("exit".equalsIgnoreCase(input)) {
                    break;
                }
                
                // Send user message
                client.query(input).block();
                
                // Wait a bit for response
                Thread.sleep(1000);
            }
            
            // Disconnect
            client.disconnect().block();
            System.out.println("\nDisconnected from Claude Code");
            
        } catch (Exception e) {
            System.err.println("Error in interactive session: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Example of streaming responses
     */
    public static void streamingExample() {
        System.out.println("\n=== Streaming Example ===");
        
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .verbose(true)
            .build();
        
        try (ClaudeSDKClient client = ClaudeCode.createClient(options)) {
            // Connect with initial messages
            Flux<Message> initialMessages = Flux.just(
                SystemMessage.of("You are a helpful coding assistant"),
                UserMessage.of("Write a simple Java hello world program")
            );
            
            client.connect(initialMessages).block(Duration.ofSeconds(10));
            
            // Receive and process streaming responses
            client.receiveMessages()
                .timeout(Duration.ofSeconds(30))
                .doOnNext(result -> {
                    if (result.getContent() != null) {
                        for (ContentBlock block : result.getContent()) {
                            if (block instanceof TextBlock) {
                                System.out.print(((TextBlock) block).getText());
                            } else if (block instanceof ToolUseBlock) {
                                ToolUseBlock toolUse = (ToolUseBlock) block;
                                System.out.println("\n[Tool: " + toolUse.getName() + "]");
                            }
                        }
                    }
                })
                .blockLast();
            
            System.out.println("\n\nStreaming completed");
            
        } catch (Exception e) {
            System.err.println("Error in streaming: " + e.getMessage());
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
                    text.append(((TextBlock) block).getText());
                } else if (block instanceof ToolUseBlock) {
                    ToolUseBlock toolUse = (ToolUseBlock) block;
                    text.append("\n[Using tool: ").append(toolUse.getName()).append("]\n");
                } else if (block instanceof ToolResultBlock) {
                    ToolResultBlock toolResult = (ToolResultBlock) block;
                    text.append("\n[Tool result: ").append(toolResult.getContent()).append("]\n");
                }
            }
            return text.toString();
        }
        return "";
    }
}