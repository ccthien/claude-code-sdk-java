package com.ctmlab.claudecode.examples;

import com.ctmlab.claudecode.ClaudeCode;
import com.ctmlab.claudecode.types.*;
import java.util.List;

/**
 * Basic examples matching the Python SDK documentation.
 * 
 * These examples demonstrate the Java equivalent of the Python SDK's basic usage patterns.
 */
public class BasicExamples {
    
    public static void main(String[] args) {
        // Run different examples
        quickStartExample();
        basicQueryExample();
        queryWithOptionsExample();
        multipleMessagesExample();
    }
    
    /**
     * Quick Start Example - Equivalent to Python SDK's Quick Start
     * 
     * Python:
     * ```python
     * async for message in query(prompt="What is 2 + 2?"):
     *     print(message)
     * ```
     */
    public static void quickStartExample() {
        System.out.println("=== Quick Start Example ===");
        
        // Synchronous approach (blocking)
        ResultMessage result = ClaudeCode.query("What is 2 + 2?").block();
        printResult(result);
        
        System.out.println();
    }
    
    /**
     * Basic Query Example - Simple queries with response processing
     * 
     * Python:
     * ```python
     * async for message in query(prompt="Hello Claude"):
     *     if isinstance(message, AssistantMessage):
     *         for block in message.content:
     *             if isinstance(block, TextBlock):
     *                 print(block.text)
     * ```
     */
    public static void basicQueryExample() {
        System.out.println("=== Basic Query Example ===");
        
        // Simple query
        ClaudeCode.query("Hello Claude")
            .doOnNext(result -> {
                if (result.getMessage() != null) {
                    AssistantMessage message = result.getMessage();
                    if (message.getContentBlocks() != null) {
                        for (ContentBlock block : message.getContentBlocks()) {
                            if (block instanceof TextBlock) {
                                System.out.println(((TextBlock) block).getText());
                            }
                        }
                    }
                }
            })
            .block();
        
        System.out.println();
    }
    
    /**
     * Query with Options Example - Using ClaudeCodeOptions
     * 
     * Python:
     * ```python
     * options = ClaudeCodeOptions(
     *     system_prompt="You are a helpful assistant",
     *     max_turns=1
     * )
     * async for message in query(prompt="Tell me a joke", options=options):
     *     print(message)
     * ```
     */
    public static void queryWithOptionsExample() {
        System.out.println("=== Query with Options Example ===");
        
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .verbose(true)
            .maxTokens(500)
            .temperature(0.7)
            .build();
        
        ResultMessage result = ClaudeCode.query("Tell me a joke", options).block();
        printResult(result);
        
        System.out.println();
    }
    
    /**
     * Multiple Messages Example - Sending conversation context
     * 
     * Python equivalent would use system_prompt in options
     * Java version uses explicit message objects
     */
    public static void multipleMessagesExample() {
        System.out.println("=== Multiple Messages Example ===");
        
        List<Message> messages = List.of(
            SystemMessage.of("You are a helpful assistant specializing in programming"),
            UserMessage.of("What's the best way to handle errors in Java?")
        );
        
        ResultMessage result = ClaudeCode.query(messages).block();
        printResult(result);
        
        System.out.println();
    }
    
    /**
     * Helper method to print result messages
     */
    private static void printResult(ResultMessage result) {
        if (result == null) {
            System.out.println("No response received");
            return;
        }
        
        if (result.getError() != null) {
            System.out.println("Error: " + result.getError());
            return;
        }
        
        if (result.getContent() != null) {
            for (ContentBlock block : result.getContent()) {
                if (block instanceof TextBlock) {
                    System.out.println(((TextBlock) block).getText());
                } else if (block instanceof ToolUseBlock) {
                    ToolUseBlock toolUse = (ToolUseBlock) block;
                    System.out.println("[Tool: " + toolUse.getName() + "]");
                } else if (block instanceof ToolResultBlock) {
                    ToolResultBlock toolResult = (ToolResultBlock) block;
                    System.out.println("[Tool Result: " + toolResult.getContent() + "]");
                }
            }
        }
    }
}