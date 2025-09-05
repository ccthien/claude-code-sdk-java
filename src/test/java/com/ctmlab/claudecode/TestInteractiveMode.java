package com.ctmlab.claudecode;

import com.ctmlab.claudecode.types.*;
import reactor.core.publisher.Flux;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Test the interactive mode implementation
 */
public class TestInteractiveMode {
    
    public static void main(String[] args) {
        System.out.println("=== Testing Interactive Mode ===\n");
        
        // Test 1: Simple query
        testSimpleQuery();
        
        // Test 2: Interactive conversation
        testInteractiveConversation();
    }
    
    private static void testSimpleQuery() {
        System.out.println("Test 1: Simple Query");
        System.out.println("─".repeat(40));
        
        try {
            ClaudeCodeOptions options = ClaudeCodeOptions.builder()
                .verbose(true)  // Show output for debugging
                .toolPermission(PermissionMode.ALLOW)
                .build();
            
            System.out.println("Creating client and connecting...");
            
            try (ClaudeSDKClient client = new ClaudeSDKClient(options)) {
                // Connect with a simple message
                client.connect(
                    Flux.just(UserMessage.of("What is 2 + 2? Please answer with just the number."))
                ).block(Duration.ofSeconds(10));
                
                System.out.println("Connected! Waiting for response...\n");
                
                CountDownLatch latch = new CountDownLatch(1);
                
                // Receive response
                client.receiveMessages()
                    .take(1)  // Take only first response
                    .doOnNext(result -> {
                        System.out.println("Response received:");
                        if (result.getContent() != null) {
                            for (ContentBlock block : result.getContent()) {
                                if (block instanceof TextBlock) {
                                    System.out.println("  " + ((TextBlock) block).getText());
                                }
                            }
                        }
                    })
                    .doOnComplete(() -> {
                        System.out.println("\n✓ Test 1 completed successfully!");
                        latch.countDown();
                    })
                    .doOnError(error -> {
                        System.err.println("Error: " + error.getMessage());
                        latch.countDown();
                    })
                    .subscribe();
                
                // Wait for completion
                if (!latch.await(30, TimeUnit.SECONDS)) {
                    System.out.println("Test timed out after 30 seconds");
                }
            }
            
        } catch (Exception e) {
            System.err.println("Test 1 failed: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println();
    }
    
    private static void testInteractiveConversation() {
        System.out.println("Test 2: Interactive Conversation");
        System.out.println("─".repeat(40));
        
        try {
            ClaudeCodeOptions options = ClaudeCodeOptions.builder()
                .toolPermission(PermissionMode.ALLOW)
                .build();
            
            System.out.println("Starting interactive conversation...\n");
            
            try (ClaudeSDKClient client = new ClaudeSDKClient(options)) {
                // Connect without initial message
                client.connect().block(Duration.ofSeconds(10));
                System.out.println("Connected to Claude!\n");
                
                // First question
                System.out.println("Sending: What's the capital of France?");
                client.query("What's the capital of France?").block();
                
                // Get response
                CountDownLatch latch1 = new CountDownLatch(1);
                client.receiveMessages()
                    .take(1)
                    .doOnNext(result -> {
                        System.out.print("Claude: ");
                        printResult(result);
                    })
                    .doOnComplete(() -> latch1.countDown())
                    .subscribe();
                
                latch1.await(15, TimeUnit.SECONDS);
                
                // Follow-up question
                System.out.println("\nSending: What's the population of that city?");
                client.query("What's the population of that city?").block();
                
                // Get response
                CountDownLatch latch2 = new CountDownLatch(1);
                client.receiveMessages()
                    .take(1)
                    .doOnNext(result -> {
                        System.out.print("Claude: ");
                        printResult(result);
                    })
                    .doOnComplete(() -> {
                        System.out.println("\n✓ Test 2 completed successfully!");
                        latch2.countDown();
                    })
                    .subscribe();
                
                latch2.await(15, TimeUnit.SECONDS);
            }
            
        } catch (Exception e) {
            System.err.println("Test 2 failed: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n=== All Tests Completed ===");
    }
    
    private static void printResult(ResultMessage result) {
        if (result.getContent() != null) {
            for (ContentBlock block : result.getContent()) {
                if (block instanceof TextBlock) {
                    System.out.println(((TextBlock) block).getText());
                } else if (block instanceof ToolUseBlock) {
                    ToolUseBlock tool = (ToolUseBlock) block;
                    System.out.println("[Tool: " + tool.getName() + "]");
                }
            }
        }
    }
}