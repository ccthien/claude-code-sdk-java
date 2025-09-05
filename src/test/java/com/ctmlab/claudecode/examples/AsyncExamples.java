package com.ctmlab.claudecode.examples;

import com.ctmlab.claudecode.ClaudeCode;
import com.ctmlab.claudecode.types.*;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Asynchronous operation examples using CompletableFuture.
 * 
 * Demonstrates non-blocking async patterns for Java applications.
 */
public class AsyncExamples {
    
    public static void main(String[] args) throws Exception {
        // Run async examples
        basicAsyncExample();
        multipleAsyncQueriesExample();
        asyncWithTimeoutExample();
        asyncChainingExample();
        asyncErrorHandlingExample();
    }
    
    /**
     * Basic Async Example
     * 
     * Python equivalent:
     * ```python
     * import asyncio
     * 
     * async def main():
     *     result = await query("What is the capital of France?")
     *     print(result)
     * ```
     */
    public static void basicAsyncExample() throws Exception {
        System.out.println("=== Basic Async Example ===");
        
        CompletableFuture<ResultMessage> future = ClaudeCode.queryAsync("What is the capital of France?");
        
        // Do other work while waiting...
        System.out.println("Query sent, doing other work...");
        Thread.sleep(100);
        System.out.println("Still working...");
        
        // Get the result when ready
        ResultMessage result = future.get(30, TimeUnit.SECONDS);
        System.out.println("Response: " + extractText(result));
        System.out.println();
    }
    
    /**
     * Multiple Async Queries in Parallel
     * 
     * Demonstrates running multiple queries concurrently
     */
    public static void multipleAsyncQueriesExample() throws Exception {
        System.out.println("=== Multiple Async Queries Example ===");
        System.out.println("Sending 3 queries in parallel...\n");
        
        // Create multiple async queries
        CompletableFuture<ResultMessage> future1 = ClaudeCode.queryAsync("What is 2 + 2?");
        CompletableFuture<ResultMessage> future2 = ClaudeCode.queryAsync("What is the capital of Japan?");
        CompletableFuture<ResultMessage> future3 = ClaudeCode.queryAsync("Name a primary color");
        
        // Wait for all to complete
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(future1, future2, future3);
        
        // Process results as they complete
        future1.thenAccept(result -> 
            System.out.println("Query 1 result: " + extractText(result)));
        
        future2.thenAccept(result -> 
            System.out.println("Query 2 result: " + extractText(result)));
        
        future3.thenAccept(result -> 
            System.out.println("Query 3 result: " + extractText(result)));
        
        // Wait for all to complete
        allFutures.get(30, TimeUnit.SECONDS);
        System.out.println("\nAll queries completed!");
        System.out.println();
    }
    
    /**
     * Async with Timeout Example
     * 
     * Shows how to handle timeouts in async operations
     */
    public static void asyncWithTimeoutExample() {
        System.out.println("=== Async with Timeout Example ===");
        
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .maxTokens(10)  // Very small to get quick response
            .build();
        
        CompletableFuture<ResultMessage> future = ClaudeCode.queryAsync("Tell me about Java", options);
        
        try {
            // Try to get result with a 5-second timeout
            ResultMessage result = future.get(5, TimeUnit.SECONDS);
            System.out.println("Response received: " + extractText(result));
        } catch (TimeoutException e) {
            System.out.println("Request timed out after 5 seconds");
            future.cancel(true);  // Cancel the operation
        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    /**
     * Async Chaining Example
     * 
     * Demonstrates chaining async operations
     */
    public static void asyncChainingExample() throws Exception {
        System.out.println("=== Async Chaining Example ===");
        System.out.println("Chaining multiple operations...\n");
        
        // Chain operations: ask a question, then ask a follow-up based on the response
        CompletableFuture<String> chain = ClaudeCode
            .queryAsync("Name a programming language")
            .thenCompose(result -> {
                String language = extractText(result);
                System.out.println("First response: " + language);
                
                // Ask a follow-up question based on the response
                String followUp = "Tell me one key feature of " + language.split("\n")[0];
                System.out.println("Follow-up question: " + followUp);
                
                return ClaudeCode.queryAsync(followUp);
            })
            .thenApply(result -> {
                String feature = extractText(result);
                System.out.println("Follow-up response: " + feature);
                return feature;
            });
        
        // Wait for the chain to complete
        String finalResult = chain.get(30, TimeUnit.SECONDS);
        System.out.println("\nChain completed successfully!");
        System.out.println();
    }
    
    /**
     * Async Error Handling Example
     * 
     * Shows proper error handling in async operations
     */
    public static void asyncErrorHandlingExample() {
        System.out.println("=== Async Error Handling Example ===");
        
        // Create options that might cause an issue
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .workingDirectory("/nonexistent/directory")
            .toolPermission(PermissionMode.DENY)  // Deny all tools
            .build();
        
        CompletableFuture<ResultMessage> future = ClaudeCode
            .queryAsync("Create a file called test.txt", options)
            .handle((result, error) -> {
                if (error != null) {
                    System.out.println("Error occurred: " + error.getMessage());
                    // Return a default result
                    ResultMessage errorResult = new ResultMessage();
                    errorResult.setError("Operation failed: " + error.getMessage());
                    return errorResult;
                }
                return result;
            });
        
        try {
            ResultMessage result = future.get(10, TimeUnit.SECONDS);
            if (result.getError() != null) {
                System.out.println("Operation failed: " + result.getError());
            } else {
                System.out.println("Success: " + extractText(result));
            }
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    /**
     * Helper method to extract text from result
     */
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