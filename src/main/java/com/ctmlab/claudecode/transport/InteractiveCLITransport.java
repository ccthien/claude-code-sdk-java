package com.ctmlab.claudecode.transport;

import com.ctmlab.claudecode.exceptions.*;
import com.ctmlab.claudecode.types.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Transport implementation that communicates with Claude CLI using single calls.
 * Since the CLI doesn't support true interactive mode, we use individual calls
 * and maintain conversation context through message history.
 */
public class InteractiveCLITransport implements Transport {
    
    private static final Logger log = LoggerFactory.getLogger(InteractiveCLITransport.class);
    
    private static final String CLAUDE_COMMAND = System.getProperty("os.name").toLowerCase().contains("windows") 
        ? "claude.cmd" : "claude";
    private static final int DEFAULT_TIMEOUT_SECONDS = 60;
    
    private final ClaudeCodeOptions options;
    private final ObjectMapper objectMapper;
    private final AtomicBoolean connected = new AtomicBoolean(false);
    private final List<Message> conversationHistory = new ArrayList<>();
    
    public InteractiveCLITransport(ClaudeCodeOptions options) {
        this.options = options != null ? options : ClaudeCodeOptions.builder().build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    }
    
    @Override
    public void connect() throws Exception {
        if (connected.get()) {
            throw new IllegalStateException("Already connected");
        }
        
        // Test if Claude CLI is available
        try {
            ProcessBuilder pb = new ProcessBuilder(CLAUDE_COMMAND, "--version");
            Process testProcess = pb.start();
            boolean exited = testProcess.waitFor(5, TimeUnit.SECONDS);
            if (!exited || testProcess.exitValue() != 0) {
                throw new CLINotFoundException("Claude CLI is not available or not functioning properly");
            }
        } catch (IOException e) {
            throw new CLINotFoundException("Failed to find Claude CLI. Make sure 'claude' command is available in PATH", e);
        }
        
        connected.set(true);
        log.info("Ready to communicate with Claude CLI");
    }
    
    @Override
    public void send(Message message) throws Exception {
        ensureConnected();
        
        // Add message to history
        conversationHistory.add(message);
        log.info("Added message to conversation history: {}", extractMessageText(message));
    }
    
    @Override
    public ResultMessage receive() throws Exception {
        ensureConnected();
        
        // Build the command with just the last message (for simplicity)
        String messageText = "";
        if (!conversationHistory.isEmpty()) {
            Message lastMessage = conversationHistory.get(conversationHistory.size() - 1);
            messageText = extractMessageText(lastMessage);
            log.info("Processing message: {}", messageText);
        } else {
            log.info("No messages in history!");
        }
        
        if (messageText.isEmpty()) {
            return ResultMessage.builder()
                .type("result")
                .content(List.of(TextBlock.of("No message to process")))
                .build();
        }
        
        // Call Claude CLI with the message
        try {
            List<String> command = new ArrayList<>();
            command.add(CLAUDE_COMMAND);
            
            ProcessBuilder pb = new ProcessBuilder(command);
            if (options.getWorkingDirectory() != null) {
                pb.directory(new File(options.getWorkingDirectory()));
            }
            if (options.getEnvironment() != null) {
                pb.environment().putAll(options.getEnvironment());
            }
            
            pb.redirectErrorStream(true);
            Process process = pb.start();
            
            // Send the message text via stdin
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()))) {
                writer.write(messageText);
                writer.flush();
            }
            
            // Read the response
            StringBuilder response = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line).append("\n");
                }
            }
            
            boolean completed = process.waitFor(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!completed) {
                process.destroyForcibly();
                throw new ProcessException("Claude CLI timed out");
            }
            
            String responseText = response.toString().trim();
            
            // Log response if verbose
            if (Boolean.TRUE.equals(options.getVerbose())) {
                log.info("Received response: {}", responseText);
            }
            
            // Add assistant response to history
            AssistantMessage assistantMsg = new AssistantMessage(responseText);
            conversationHistory.add(assistantMsg);
            
            return buildResultMessage(responseText);
            
        } catch (IOException e) {
            throw new ProcessException("Failed to communicate with Claude CLI", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ClaudeSDKException("Interrupted while waiting for response", e);
        }
    }
    
    @Override
    public void interrupt() throws Exception {
        // Since we're not maintaining a persistent process, interrupt just clears history
        conversationHistory.clear();
        log.info("Conversation history cleared");
    }
    
    @Override
    public boolean isConnected() {
        return connected.get();
    }
    
    @Override
    public void close() throws IOException {
        connected.set(false);
        conversationHistory.clear();
    }
    
    // Helper methods
    
    private String extractMessageText(Message message) {
        if (message instanceof UserMessage) {
            Object content = message.getContent();
            return content != null ? content.toString() : "";
        } else if (message instanceof SystemMessage) {
            // System messages might be sent as part of the conversation
            Object content = message.getContent();
            return "[System: " + content + "]";
        } else if (message instanceof AssistantMessage) {
            Object content = message.getContent();
            return content != null ? content.toString() : "";
        }
        return message.toString();
    }
    
    private ResultMessage buildResultMessage(String responseText) {
        ResultMessage.ResultMessageBuilder builder = ResultMessage.builder();
        builder.type("result");
        
        List<ContentBlock> contentBlocks = new ArrayList<>();
        
        // Create text block for the response
        if (!responseText.isEmpty()) {
            contentBlocks.add(TextBlock.of(responseText));
        }
        
        builder.content(contentBlocks);
        
        // Build assistant message
        AssistantMessage assistantMessage = AssistantMessage.builder()
            .role("assistant")
            .content(responseText)
            .contentBlocks(contentBlocks)
            .build();
        
        builder.message(assistantMessage);
        
        return builder.build();
    }
    
    private void ensureConnected() {
        if (!isConnected()) {
            throw new IllegalStateException("Transport is not connected");
        }
    }
}