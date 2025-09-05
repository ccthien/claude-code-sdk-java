package com.ctmlab.claudecode;

import com.ctmlab.claudecode.types.*;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Complete Demo Application for Claude Code SDK for Java
 * 
 * This application demonstrates all major features of the SDK:
 * - Synchronous and asynchronous queries
 * - Streaming responses
 * - Interactive sessions
 * - Tool usage and permissions
 * - Error handling
 * 
 * Run this application to see the SDK in action!
 */
public class DemoApplication {
    
    private static final Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        printWelcome();
        
        while (true) {
            printMenu();
            int choice = getChoice();
            
            try {
                switch (choice) {
                    case 1:
                        runSimpleQuery();
                        break;
                    case 2:
                        runAsyncQuery();
                        break;
                    case 3:
                        runStreamingDemo();
                        break;
                    case 4:
                        runInteractiveSession();
                        break;
                    case 5:
                        runToolDemo();
                        break;
                    case 6:
                        runCustomOptionsDemo();
                        break;
                    case 7:
                        runErrorHandlingDemo();
                        break;
                    case 8:
                        runPerformanceTest();
                        break;
                    case 0:
                        System.out.println("\nThank you for using Claude Code SDK for Java!");
                        System.out.println("Visit https://github.com/ctmlab/claude-code-sdk-java for more information.");
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
                e.printStackTrace();
            }
            
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }
    
    private static void printWelcome() {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║     Claude Code SDK for Java - Demo Application     ║");
        System.out.println("║                    Version 0.0.20                   ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("Package: com.ctmlab.claudecode");
        System.out.println("This demo showcases the SDK's capabilities.\n");
    }
    
    private static void printMenu() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│           MAIN MENU                 │");
        System.out.println("├─────────────────────────────────────┤");
        System.out.println("│ 1. Simple Query (Blocking)          │");
        System.out.println("│ 2. Async Query (Non-blocking)       │");
        System.out.println("│ 3. Streaming Response Demo          │");
        System.out.println("│ 4. Interactive Session              │");
        System.out.println("│ 5. Tool Usage Demo                  │");
        System.out.println("│ 6. Custom Options Demo              │");
        System.out.println("│ 7. Error Handling Demo              │");
        System.out.println("│ 8. Performance Test                 │");
        System.out.println("│ 0. Exit                             │");
        System.out.println("└─────────────────────────────────────┘");
        System.out.print("Enter your choice: ");
    }
    
    private static int getChoice() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    // Demo 1: Simple Query
    private static void runSimpleQuery() {
        System.out.println("\n=== Simple Query Demo ===");
        System.out.print("Enter your question: ");
        String question = scanner.nextLine();
        
        System.out.println("\nSending query to Claude...");
        long startTime = System.currentTimeMillis();
        
        ResultMessage result = ClaudeCode.query(question).block();
        
        long duration = System.currentTimeMillis() - startTime;
        
        System.out.println("\nResponse received in " + duration + "ms:");
        System.out.println("─".repeat(50));
        printResult(result);
    }
    
    // Demo 2: Async Query
    private static void runAsyncQuery() throws Exception {
        System.out.println("\n=== Async Query Demo ===");
        System.out.print("Enter your question: ");
        String question = scanner.nextLine();
        
        System.out.println("\nSending async query...");
        CompletableFuture<ResultMessage> future = ClaudeCode.queryAsync(question);
        
        // Simulate doing other work
        System.out.print("Working");
        for (int i = 0; i < 5; i++) {
            System.out.print(".");
            Thread.sleep(500);
            if (future.isDone()) {
                break;
            }
        }
        
        ResultMessage result = future.get(30, TimeUnit.SECONDS);
        System.out.println("\n\nAsync response received:");
        System.out.println("─".repeat(50));
        printResult(result);
    }
    
    // Demo 3: Streaming Response
    private static void runStreamingDemo() throws Exception {
        System.out.println("\n=== Streaming Response Demo ===");
        System.out.println("This demo shows real-time streaming of Claude's response.");
        System.out.print("Enter a question that needs a detailed answer: ");
        String question = scanner.nextLine();
        
        CountDownLatch latch = new CountDownLatch(1);
        
        try (ClaudeSDKClient client = ClaudeCode.createClient()) {
            System.out.println("\nConnecting to Claude...");
            client.connect(Flux.just(UserMessage.of(question))).block(Duration.ofSeconds(10));
            
            System.out.println("Streaming response:\n");
            System.out.println("─".repeat(50));
            
            client.receiveMessages()
                .doOnNext(result -> {
                    if (result.getContent() != null) {
                        for (ContentBlock block : result.getContent()) {
                            if (block instanceof TextBlock) {
                                System.out.print(((TextBlock) block).getText());
                                System.out.flush();
                            }
                        }
                    }
                })
                .doOnComplete(() -> {
                    System.out.println("\n" + "─".repeat(50));
                    System.out.println("Streaming completed!");
                    latch.countDown();
                })
                .doOnError(e -> {
                    System.err.println("Streaming error: " + e.getMessage());
                    latch.countDown();
                })
                .subscribe();
            
            latch.await(60, TimeUnit.SECONDS);
        }
    }
    
    // Demo 4: Interactive Session
    private static void runInteractiveSession() throws Exception {
        System.out.println("\n=== Interactive Session Demo ===");
        System.out.println("Start a conversation with Claude. Type 'exit' to end.\n");
        
        try (ClaudeSDKClient client = ClaudeCode.createClient()) {
            client.connect().block(Duration.ofSeconds(10));
            System.out.println("Connected! Start chatting:\n");
            
            while (true) {
                System.out.print("You: ");
                String input = scanner.nextLine();
                
                if ("exit".equalsIgnoreCase(input)) {
                    break;
                }
                
                client.query(input).block();
                
                System.out.print("Claude: ");
                CountDownLatch latch = new CountDownLatch(1);
                
                client.receiveMessages()
                    .take(1)
                    .doOnNext(result -> {
                        if (result.getContent() != null) {
                            for (ContentBlock block : result.getContent()) {
                                if (block instanceof TextBlock) {
                                    System.out.println(((TextBlock) block).getText());
                                }
                            }
                        }
                    })
                    .doOnComplete(() -> latch.countDown())
                    .subscribe();
                
                latch.await(30, TimeUnit.SECONDS);
                System.out.println();
            }
            
            System.out.println("\nSession ended.");
        }
    }
    
    // Demo 5: Tool Usage
    private static void runToolDemo() {
        System.out.println("\n=== Tool Usage Demo ===");
        System.out.println("Available permission modes:");
        System.out.println("1. ALLOW - Auto-accept all tools");
        System.out.println("2. DENY - Reject all tools");
        System.out.println("3. ASK - Interactive (default)");
        System.out.print("Choose permission mode (1-3): ");
        
        int modeChoice = getChoice();
        PermissionMode mode = switch (modeChoice) {
            case 1 -> PermissionMode.ALLOW;
            case 2 -> PermissionMode.DENY;
            default -> PermissionMode.ASK;
        };
        
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .toolPermission(mode)
            .allowedTools(List.of("Read", "Glob"))
            .build();
        
        System.out.println("\nUsing permission mode: " + mode);
        System.out.println("Allowed tools: Read, Glob");
        System.out.println("\nAsking Claude to analyze project structure...");
        
        ResultMessage result = ClaudeCode.query(
            "List the Java files in the current directory",
            options
        ).block();
        
        System.out.println("\nResponse:");
        System.out.println("─".repeat(50));
        printResult(result);
    }
    
    // Demo 6: Custom Options
    private static void runCustomOptionsDemo() {
        System.out.println("\n=== Custom Options Demo ===");
        System.out.println("Configure Claude's behavior:\n");
        
        System.out.print("Max tokens (100-2000): ");
        int maxTokens = getChoice();
        if (maxTokens < 100 || maxTokens > 2000) maxTokens = 500;
        
        System.out.print("Temperature (0.0-1.0): ");
        double temperature;
        try {
            temperature = Double.parseDouble(scanner.nextLine());
            if (temperature < 0 || temperature > 1) temperature = 0.7;
        } catch (NumberFormatException e) {
            temperature = 0.7;
        }
        
        System.out.print("Enable verbose mode? (y/n): ");
        boolean verbose = scanner.nextLine().toLowerCase().startsWith("y");
        
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .maxTokens(maxTokens)
            .temperature(temperature)
            .verbose(verbose)
            .build();
        
        System.out.println("\nOptions configured:");
        System.out.println("- Max tokens: " + maxTokens);
        System.out.println("- Temperature: " + temperature);
        System.out.println("- Verbose: " + verbose);
        
        System.out.print("\nEnter your question: ");
        String question = scanner.nextLine();
        
        System.out.println("\nQuerying with custom options...");
        ResultMessage result = ClaudeCode.query(question, options).block();
        
        System.out.println("\nResponse:");
        System.out.println("─".repeat(50));
        printResult(result);
    }
    
    // Demo 7: Error Handling
    private static void runErrorHandlingDemo() {
        System.out.println("\n=== Error Handling Demo ===");
        System.out.println("This demo shows how the SDK handles errors.\n");
        
        System.out.println("1. Testing with invalid working directory...");
        ClaudeCodeOptions invalidOptions = ClaudeCodeOptions.builder()
            .workingDirectory("/nonexistent/path/that/does/not/exist")
            .build();
        
        try {
            ResultMessage result = ClaudeCode.query("List files", invalidOptions)
                .timeout(Duration.ofSeconds(5))
                .block();
            
            if (result != null && result.getError() != null) {
                System.out.println("Error caught: " + result.getError());
            }
        } catch (Exception e) {
            System.out.println("Exception caught: " + e.getMessage());
        }
        
        System.out.println("\n2. Testing with denied permissions...");
        ClaudeCodeOptions denyOptions = ClaudeCodeOptions.builder()
            .toolPermission(PermissionMode.DENY)
            .build();
        
        ResultMessage result = ClaudeCode.query("Create a test file", denyOptions).block();
        System.out.println("Response with denied permissions:");
        printResult(result);
    }
    
    // Demo 8: Performance Test
    private static void runPerformanceTest() throws Exception {
        System.out.println("\n=== Performance Test ===");
        System.out.print("Number of parallel queries (1-5): ");
        int count = getChoice();
        if (count < 1 || count > 5) count = 3;
        
        System.out.println("\nSending " + count + " queries in parallel...");
        
        List<CompletableFuture<ResultMessage>> futures = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        
        for (int i = 1; i <= count; i++) {
            String query = "What is " + i + " + " + i + "?";
            System.out.println("Query " + i + ": " + query);
            futures.add(ClaudeCode.queryAsync(query));
        }
        
        // Wait for all to complete
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
            futures.toArray(new CompletableFuture[0])
        );
        
        allFutures.get(60, TimeUnit.SECONDS);
        long duration = System.currentTimeMillis() - startTime;
        
        System.out.println("\n─".repeat(50));
        System.out.println("Results:");
        
        for (int i = 0; i < futures.size(); i++) {
            ResultMessage result = futures.get(i).get();
            System.out.println("Query " + (i + 1) + " result: " + extractText(result));
        }
        
        System.out.println("\n─".repeat(50));
        System.out.println("Performance Statistics:");
        System.out.println("- Total queries: " + count);
        System.out.println("- Total time: " + duration + "ms");
        System.out.println("- Average time per query: " + (duration / count) + "ms");
    }
    
    // Helper methods
    private static void printResult(ResultMessage result) {
        if (result == null) {
            System.out.println("No response received.");
            return;
        }
        
        if (result.getError() != null) {
            System.out.println("Error: " + result.getError());
            return;
        }
        
        if (result.getInterrupted() != null && result.getInterrupted()) {
            System.out.println("[Response was interrupted]");
        }
        
        if (result.getContent() != null) {
            for (ContentBlock block : result.getContent()) {
                if (block instanceof TextBlock) {
                    System.out.println(((TextBlock) block).getText());
                } else if (block instanceof ToolUseBlock) {
                    ToolUseBlock tool = (ToolUseBlock) block;
                    System.out.println("[Tool: " + tool.getName() + " - " + tool.getInput() + "]");
                } else if (block instanceof ToolResultBlock) {
                    ToolResultBlock toolResult = (ToolResultBlock) block;
                    System.out.println("[Tool Result: " + toolResult.getContent() + "]");
                }
            }
        }
    }
    
    private static String extractText(ResultMessage result) {
        if (result == null || result.getContent() == null) {
            return "No response";
        }
        
        StringBuilder text = new StringBuilder();
        for (ContentBlock block : result.getContent()) {
            if (block instanceof TextBlock) {
                text.append(((TextBlock) block).getText());
            }
        }
        return text.toString();
    }
}