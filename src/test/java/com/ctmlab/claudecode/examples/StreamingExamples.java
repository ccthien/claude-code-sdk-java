package com.ctmlab.claudecode.examples;

import com.ctmlab.claudecode.ClaudeCode;
import com.ctmlab.claudecode.ClaudeSDKClient;
import com.ctmlab.claudecode.types.*;
import reactor.core.publisher.Flux;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Streaming examples demonstrating real-time response processing.
 * 
 * These examples show how to handle streaming responses from Claude,
 * similar to Python's async iteration pattern.
 */
public class StreamingExamples {
    
    public static void main(String[] args) throws Exception {
        // Run different streaming examples
        basicStreamingExample();
        streamingWithProgressExample();
        interactiveStreamingExample();
        streamingWithInterruptExample();
    }
    
    /**
     * Basic Streaming Example
     * 
     * Python equivalent:
     * ```python
     * async for message in query(prompt="Write a short story"):
     *     # Process each chunk as it arrives
     *     print(message, end='', flush=True)
     * ```
     */
    public static void basicStreamingExample() throws Exception {
        System.out.println("=== Basic Streaming Example ===");
        System.out.println("Requesting a story from Claude (streaming response):\n");
        
        CountDownLatch latch = new CountDownLatch(1);
        
        try (ClaudeSDKClient client = ClaudeCode.createClient()) {
            // Connect and send initial query
            client.connect(
                Flux.just(UserMessage.of("Write a very short story (3 sentences) about a robot"))
            ).block(Duration.ofSeconds(10));
            
            // Stream responses
            client.receiveMessages()
                .doOnNext(result -> {
                    if (result.getContent() != null) {
                        for (ContentBlock block : result.getContent()) {
                            if (block instanceof TextBlock) {
                                // Print text as it streams in
                                System.out.print(((TextBlock) block).getText());
                                System.out.flush();
                            }
                        }
                    }
                })
                .doOnComplete(() -> {
                    System.out.println("\n\n[Streaming completed]");
                    latch.countDown();
                })
                .doOnError(error -> {
                    System.err.println("Streaming error: " + error.getMessage());
                    latch.countDown();
                })
                .subscribe();
            
            // Wait for completion
            latch.await(30, TimeUnit.SECONDS);
        }
        
        System.out.println();
    }
    
    /**
     * Streaming with Progress Tracking
     * 
     * Shows how to track streaming progress and handle different content types
     */
    public static void streamingWithProgressExample() throws Exception {
        System.out.println("=== Streaming with Progress Tracking ===");
        
        AtomicInteger chunkCount = new AtomicInteger(0);
        AtomicInteger charCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(1);
        
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .maxTokens(200)
            .temperature(0.7)
            .build();
        
        try (ClaudeSDKClient client = ClaudeCode.createClient(options)) {
            client.connect(
                Flux.just(UserMessage.of("Explain what Java is in 2 paragraphs"))
            ).block(Duration.ofSeconds(10));
            
            client.receiveMessages()
                .doOnNext(result -> {
                    if (result.getContent() != null) {
                        for (ContentBlock block : result.getContent()) {
                            if (block instanceof TextBlock) {
                                String text = ((TextBlock) block).getText();
                                chunkCount.incrementAndGet();
                                charCount.addAndGet(text.length());
                                
                                // Show progress indicator
                                System.out.print(text);
                                System.out.flush();
                            } else if (block instanceof ToolUseBlock) {
                                ToolUseBlock toolUse = (ToolUseBlock) block;
                                System.out.println("\n[Tool invoked: " + toolUse.getName() + "]");
                            }
                        }
                    }
                })
                .doOnComplete(() -> {
                    System.out.println("\n\n--- Streaming Statistics ---");
                    System.out.println("Chunks received: " + chunkCount.get());
                    System.out.println("Total characters: " + charCount.get());
                    latch.countDown();
                })
                .subscribe();
            
            latch.await(30, TimeUnit.SECONDS);
        }
        
        System.out.println();
    }
    
    /**
     * Interactive Streaming Example
     * 
     * Demonstrates a back-and-forth conversation with streaming responses
     */
    public static void interactiveStreamingExample() throws Exception {
        System.out.println("=== Interactive Streaming Example ===");
        System.out.println("Starting interactive conversation with Claude...\n");
        
        try (ClaudeSDKClient client = ClaudeCode.createClient()) {
            // Connect with empty initial stream for interactive use
            client.connect().block(Duration.ofSeconds(10));
            
            // First question
            System.out.println("You: What is functional programming?");
            client.query("What is functional programming? Please answer in 2-3 sentences.").block();
            
            // Stream first response
            CountDownLatch latch1 = new CountDownLatch(1);
            System.out.print("Claude: ");
            
            client.receiveMessages()
                .take(1)  // Take only the first response
                .doOnNext(result -> printStreamingResult(result))
                .doOnComplete(() -> latch1.countDown())
                .subscribe();
            
            latch1.await(15, TimeUnit.SECONDS);
            System.out.println();
            
            // Follow-up question
            System.out.println("\nYou: Can you give me a simple example?");
            client.query("Can you give me a simple example in Java?").block();
            
            // Stream second response
            CountDownLatch latch2 = new CountDownLatch(1);
            System.out.print("Claude: ");
            
            client.receiveMessages()
                .take(1)  // Take only the next response
                .doOnNext(result -> printStreamingResult(result))
                .doOnComplete(() -> latch2.countDown())
                .subscribe();
            
            latch2.await(15, TimeUnit.SECONDS);
            System.out.println();
        }
        
        System.out.println("\n[Conversation ended]");
        System.out.println();
    }
    
    /**
     * Streaming with Interrupt Example
     * 
     * Shows how to interrupt a long-running streaming response
     */
    public static void streamingWithInterruptExample() throws Exception {
        System.out.println("=== Streaming with Interrupt Example ===");
        System.out.println("Starting a long task that will be interrupted...\n");
        
        try (ClaudeSDKClient client = ClaudeCode.createClient()) {
            client.connect().block(Duration.ofSeconds(10));
            
            // Start a long task
            System.out.println("Requesting Claude to count to 100...");
            client.query("Count from 1 to 100, showing each number on a new line").block();
            
            CountDownLatch latch = new CountDownLatch(1);
            AtomicInteger numberCount = new AtomicInteger(0);
            
            // Start streaming
            client.receiveMessages()
                .doOnNext(result -> {
                    if (result.getContent() != null) {
                        for (ContentBlock block : result.getContent()) {
                            if (block instanceof TextBlock) {
                                String text = ((TextBlock) block).getText();
                                System.out.print(text);
                                System.out.flush();
                                
                                // Count numbers printed
                                String[] lines = text.split("\n");
                                numberCount.addAndGet(lines.length - 1);
                            }
                        }
                    }
                })
                .doOnComplete(() -> latch.countDown())
                .doOnError(e -> {
                    System.out.println("\n[Stream interrupted]");
                    latch.countDown();
                })
                .subscribe();
            
            // Interrupt after 2 seconds
            Thread.sleep(2000);
            System.out.println("\n\n[Sending interrupt signal...]");
            client.interrupt().block();
            
            // Send new instruction
            client.query("Never mind, just tell me what 5 + 5 equals").block();
            
            // Get the new response
            CountDownLatch latch2 = new CountDownLatch(1);
            System.out.print("\nClaude: ");
            
            client.receiveMessages()
                .take(1)
                .doOnNext(result -> printStreamingResult(result))
                .doOnComplete(() -> latch2.countDown())
                .subscribe();
            
            latch2.await(10, TimeUnit.SECONDS);
            
            System.out.println("\n\n[Interrupt demonstration completed]");
        }
        
        System.out.println();
    }
    
    /**
     * Helper method to print streaming results
     */
    private static void printStreamingResult(ResultMessage result) {
        if (result.getContent() != null) {
            for (ContentBlock block : result.getContent()) {
                if (block instanceof TextBlock) {
                    System.out.print(((TextBlock) block).getText());
                    System.out.flush();
                } else if (block instanceof ToolUseBlock) {
                    ToolUseBlock toolUse = (ToolUseBlock) block;
                    System.out.println("\n[Using tool: " + toolUse.getName() + "]");
                } else if (block instanceof ToolResultBlock) {
                    ToolResultBlock toolResult = (ToolResultBlock) block;
                    System.out.println("[Tool result: " + toolResult.getContent() + "]");
                }
            }
        }
    }
}