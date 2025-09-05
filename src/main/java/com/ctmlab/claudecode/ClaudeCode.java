package com.ctmlab.claudecode;

import com.ctmlab.claudecode.exceptions.ClaudeSDKException;
import com.ctmlab.claudecode.types.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Main entry point for the Claude Code SDK.
 * 
 * Provides convenient static methods for one-shot queries and
 * factory methods for creating clients.
 *
 * Example - Simple query:
 * <pre>{@code
 * ResultMessage result = ClaudeCode.query("What is 2 + 2?").block();
 * System.out.println(result.getContent());
 * }</pre>
 *
 * Example - Query with options:
 * <pre>{@code
 * ClaudeCodeOptions options = ClaudeCodeOptions.builder()
 *     .workingDirectory("/my/project")
 *     .toolPermission(PermissionMode.ALLOW)
 *     .build();
 * 
 * ResultMessage result = ClaudeCode.query("Run the tests", options).block();
 * }</pre>
 *
 * Example - Multiple messages:
 * <pre>{@code
 * List<Message> messages = List.of(
 *     SystemMessage.of("You are a helpful assistant"),
 *     UserMessage.of("What's the capital of France?")
 * );
 * 
 * ResultMessage result = ClaudeCode.query(messages).block();
 * }</pre>
 */
public class ClaudeCode {
    
    private ClaudeCode() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Send a simple text query to Claude Code.
     *
     * @param prompt The query prompt
     * @return A Mono containing the result
     */
    public static Mono<ResultMessage> query(String prompt) {
        return query(prompt, null);
    }
    
    /**
     * Send a text query to Claude Code with custom options.
     *
     * @param prompt The query prompt
     * @param options Configuration options
     * @return A Mono containing the result
     */
    public static Mono<ResultMessage> query(String prompt, ClaudeCodeOptions options) {
        return query(List.of(UserMessage.of(prompt)), options);
    }
    
    /**
     * Send a single message to Claude Code.
     *
     * @param message The message to send
     * @return A Mono containing the result
     */
    public static Mono<ResultMessage> query(Message message) {
        return query(message, null);
    }
    
    /**
     * Send a single message to Claude Code with custom options.
     *
     * @param message The message to send
     * @param options Configuration options
     * @return A Mono containing the result
     */
    public static Mono<ResultMessage> query(Message message, ClaudeCodeOptions options) {
        return query(List.of(message), options);
    }
    
    /**
     * Send multiple messages to Claude Code.
     *
     * @param messages The messages to send
     * @return A Mono containing the result
     */
    public static Mono<ResultMessage> query(List<Message> messages) {
        return query(messages, null);
    }
    
    /**
     * Send multiple messages to Claude Code with custom options.
     *
     * @param messages The messages to send
     * @param options Configuration options
     * @return A Mono containing the result
     */
    public static Mono<ResultMessage> query(List<Message> messages, ClaudeCodeOptions options) {
        if (messages == null || messages.isEmpty()) {
            return Mono.error(new IllegalArgumentException("Messages cannot be null or empty"));
        }
        
        final ClaudeCodeOptions effectiveOptions = options != null ? options : ClaudeCodeOptions.builder().build();
        
        return Mono.usingWhen(
            // Resource supplier - create and connect client
            Mono.fromCallable(() -> {
                ClaudeSDKClient client = new ClaudeSDKClient(effectiveOptions);
                client.connect(Flux.fromIterable(messages)).block(Duration.ofSeconds(10));
                // Wait a moment for messages to be processed
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return client;
            }),
            // Resource usage - receive the response
            client -> client.receiveMessages()
                .next()
                .timeout(Duration.ofMinutes(5))
                .switchIfEmpty(Mono.error(new ClaudeSDKException("No response received from Claude"))),
            // Resource cleanup - disconnect
            client -> client.disconnect()
        );
    }
    
    /**
     * Send a query asynchronously using CompletableFuture.
     *
     * @param prompt The query prompt
     * @return A CompletableFuture containing the result
     */
    public static CompletableFuture<ResultMessage> queryAsync(String prompt) {
        return query(prompt).toFuture();
    }
    
    /**
     * Send a query asynchronously with custom options.
     *
     * @param prompt The query prompt
     * @param options Configuration options
     * @return A CompletableFuture containing the result
     */
    public static CompletableFuture<ResultMessage> queryAsync(String prompt, ClaudeCodeOptions options) {
        return query(prompt, options).toFuture();
    }
    
    /**
     * Send messages asynchronously.
     *
     * @param messages The messages to send
     * @return A CompletableFuture containing the result
     */
    public static CompletableFuture<ResultMessage> queryAsync(List<Message> messages) {
        return query(messages).toFuture();
    }
    
    /**
     * Send messages asynchronously with custom options.
     *
     * @param messages The messages to send
     * @param options Configuration options
     * @return A CompletableFuture containing the result
     */
    public static CompletableFuture<ResultMessage> queryAsync(List<Message> messages, ClaudeCodeOptions options) {
        return query(messages, options).toFuture();
    }
    
    /**
     * Create a new Claude SDK client with default options.
     *
     * @return A new client instance
     */
    public static ClaudeSDKClient createClient() {
        return new ClaudeSDKClient();
    }
    
    /**
     * Create a new Claude SDK client with custom options.
     *
     * @param options Configuration options
     * @return A new client instance
     */
    public static ClaudeSDKClient createClient(ClaudeCodeOptions options) {
        return new ClaudeSDKClient(options);
    }
    
    /**
     * Get the SDK version.
     *
     * @return The SDK version string
     */
    public static String getVersion() {
        return "0.0.20";
    }
}