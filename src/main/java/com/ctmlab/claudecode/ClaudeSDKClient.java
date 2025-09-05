package com.ctmlab.claudecode;

import com.ctmlab.claudecode.exceptions.CLIConnectionException;
import com.ctmlab.claudecode.exceptions.ClaudeSDKException;
import com.ctmlab.claudecode.transport.Transport;
import com.ctmlab.claudecode.transport.InteractiveCLITransport;
import com.ctmlab.claudecode.types.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.io.Closeable;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Client for bidirectional, interactive conversations with Claude Code.
 *
 * This client provides full control over the conversation flow with support
 * for streaming, interrupts, and dynamic message sending. For simple one-shot
 * queries, consider using the ClaudeCode.query() method instead.
 *
 * Key features:
 * - Bidirectional: Send and receive messages at any time
 * - Stateful: Maintains conversation context across messages
 * - Interactive: Send follow-ups based on responses
 * - Control flow: Support for interrupts and session management
 *
 * Example - Interactive conversation:
 * <pre>{@code
 * try (ClaudeSDKClient client = new ClaudeSDKClient()) {
 *     client.connect().block();
 *     
 *     // Send initial message
 *     client.query("Let's solve a math problem step by step").block();
 *     
 *     // Receive and process responses
 *     client.receiveMessages()
 *         .takeWhile(msg -> !msg.getContent().toString().toLowerCase().contains("ready"))
 *         .subscribe(System.out::println);
 *     
 *     // Send follow-up based on response
 *     client.query("What's 15% of 80?").block();
 * }
 * }</pre>
 */
public class ClaudeSDKClient implements Closeable {
    
    private static final Logger log = LoggerFactory.getLogger(ClaudeSDKClient.class);
    
    private final ClaudeCodeOptions options;
    private Transport transport;
    private final AtomicBoolean connected = new AtomicBoolean(false);
    private final Sinks.Many<Message> messageSink = Sinks.many().multicast().onBackpressureBuffer();
    private final Sinks.Many<ResultMessage> resultSink = Sinks.many().multicast().onBackpressureBuffer();
    
    /**
     * Initialize Claude SDK client with default options.
     */
    public ClaudeSDKClient() {
        this(ClaudeCodeOptions.builder().build());
    }
    
    /**
     * Initialize Claude SDK client with custom options.
     *
     * @param options Configuration options for the client
     */
    public ClaudeSDKClient(ClaudeCodeOptions options) {
        this.options = options != null ? options : ClaudeCodeOptions.builder().build();
    }
    
    /**
     * Connect to Claude Code with an empty message stream for interactive use.
     *
     * @return A Mono that completes when connected
     * @throws CLIConnectionException if connection fails
     */
    public Mono<Void> connect() {
        return connect(Flux.empty());
    }
    
    /**
     * Connect to Claude Code with an initial message stream.
     *
     * @param messages Initial messages to send
     * @return A Mono that completes when connected
     * @throws CLIConnectionException if connection fails
     */
    public Mono<Void> connect(Flux<Message> messages) {
        return Mono.fromRunnable(() -> {
            if (connected.getAndSet(true)) {
                throw new IllegalStateException("Client is already connected");
            }
            
            try {
                // Initialize transport with interactive mode
                transport = new InteractiveCLITransport(options);
                transport.connect();
                
                // Send initial messages if provided (do this first, before starting message processing)
                messages.doOnNext(msg -> {
                    try {
                        transport.send(msg);
                    } catch (Exception e) {
                        throw new RuntimeException(new ClaudeSDKException("Failed to send initial message", e));
                    }
                }).blockLast(); // Block to ensure all messages are sent
                
                // Start message processing after messages are sent
                startMessageProcessing();
                
                log.info("Connected to Claude Code");
            } catch (Exception e) {
                connected.set(false);
                throw new RuntimeException(new CLIConnectionException("Failed to connect to Claude Code", e));
            }
        });
    }
    
    /**
     * Send a query message to Claude.
     *
     * @param content The message content
     * @return A Mono that completes when the message is sent
     */
    public Mono<Void> query(String content) {
        return query(UserMessage.of(content));
    }
    
    /**
     * Send a message to Claude.
     *
     * @param message The message to send
     * @return A Mono that completes when the message is sent
     */
    public Mono<Void> query(Message message) {
        return Mono.fromRunnable(() -> sendMessage(message));
    }
    
    /**
     * Receive messages from Claude.
     *
     * @return A Flux of messages from Claude
     */
    public Flux<ResultMessage> receiveMessages() {
        ensureConnected();
        return resultSink.asFlux();
    }
    
    /**
     * Interrupt the current Claude operation.
     *
     * @return A Mono that completes when the interrupt is sent
     */
    public Mono<Void> interrupt() {
        return Mono.fromRunnable(() -> {
            ensureConnected();
            try {
                transport.interrupt();
                log.info("Sent interrupt signal");
            } catch (Exception e) {
                throw new RuntimeException(new ClaudeSDKException("Failed to send interrupt", e));
            }
        });
    }
    
    /**
     * Disconnect from Claude Code.
     *
     * @return A Mono that completes when disconnected
     */
    public Mono<Void> disconnect() {
        return Mono.fromRunnable(() -> {
            if (!connected.getAndSet(false)) {
                return;
            }
            
            try {
                if (transport != null) {
                    transport.close();
                    transport = null;
                }
                
                messageSink.tryEmitComplete();
                resultSink.tryEmitComplete();
                
                log.info("Disconnected from Claude Code");
            } catch (Exception e) {
                log.error("Error during disconnect", e);
            }
        });
    }
    
    /**
     * Check if the client is connected.
     *
     * @return true if connected, false otherwise
     */
    public boolean isConnected() {
        return connected.get();
    }
    
    /**
     * Get the current options.
     *
     * @return The client options
     */
    public ClaudeCodeOptions getOptions() {
        return options;
    }
    
    @Override
    public void close() throws IOException {
        disconnect().block();
    }
    
    // Helper methods
    
    private void sendMessage(Message message) {
        ensureConnected();
        try {
            transport.send(message);
            messageSink.tryEmitNext(message);
        } catch (Exception e) {
            throw new RuntimeException(new ClaudeSDKException("Failed to send message", e));
        }
    }
    
    private void startMessageProcessing() {
        CompletableFuture.runAsync(() -> {
            while (connected.get() && transport != null) {
                try {
                    ResultMessage result = transport.receive();
                    if (result != null) {
                        resultSink.tryEmitNext(result);
                    }
                } catch (Exception e) {
                    if (connected.get()) {
                        log.error("Error receiving message", e);
                        resultSink.tryEmitError(e);
                    }
                    break;
                }
            }
        });
    }
    
    private void ensureConnected() {
        if (!connected.get()) {
            throw new IllegalStateException("Client is not connected. Call connect() first.");
        }
    }
}