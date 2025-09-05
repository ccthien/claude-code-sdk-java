package com.ctmlab.claudecode.transport;

import com.ctmlab.claudecode.exceptions.*;
import com.ctmlab.claudecode.types.*;
import com.ctmlab.claudecode.utils.MessageParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Transport implementation that communicates with Claude Code via subprocess CLI.
 */
public class SubprocessCLITransport implements Transport {
    
    private static final Logger log = LoggerFactory.getLogger(SubprocessCLITransport.class);
    
    private static final String CLAUDE_COMMAND = System.getProperty("os.name").toLowerCase().contains("windows") 
        ? "claude.cmd" : "claude";
    private static final int DEFAULT_TIMEOUT_SECONDS = 30;
    
    private final ClaudeCodeOptions options;
    private final ObjectMapper objectMapper;
    private Process process;
    private BufferedWriter writer;
    private BufferedReader reader;
    private BufferedReader errorReader;
    private final AtomicBoolean connected = new AtomicBoolean(false);
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final BlockingQueue<ResultMessage> messageQueue = new LinkedBlockingQueue<>();
    private Future<?> readerTask;
    
    public SubprocessCLITransport(ClaudeCodeOptions options) {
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
        
        try {
            // Build command
            List<String> command = buildCommand();
            
            // Start process
            ProcessBuilder pb = new ProcessBuilder(command);
            
            // Set working directory if specified
            if (options.getWorkingDirectory() != null) {
                pb.directory(new File(options.getWorkingDirectory()));
            }
            
            // Set environment variables if specified
            if (options.getEnvironment() != null) {
                pb.environment().putAll(options.getEnvironment());
            }
            
            // Start the process
            process = pb.start();
            
            // Set up I/O streams
            writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
            reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            // Start reader thread
            readerTask = executor.submit(this::readMessages);
            
            // Start error reader thread
            executor.submit(this::readErrors);
            
            connected.set(true);
            log.info("Connected to Claude CLI subprocess");
            
        } catch (IOException e) {
            throw new CLINotFoundException("Failed to start Claude CLI. Make sure 'claude' command is available in PATH", e);
        } catch (Exception e) {
            cleanup();
            throw new CLIConnectionException("Failed to connect to Claude CLI", e);
        }
    }
    
    @Override
    public void send(Message message) throws Exception {
        ensureConnected();
        
        try {
            // Convert message to JSON
            Map<String, Object> messageMap = Map.of(
                "type", "message",
                "message", message
            );
            String json = objectMapper.writeValueAsString(messageMap);
            
            // Send to process
            writer.write(json);
            writer.newLine();
            writer.flush();
            
            log.debug("Sent message: {}", json);
        } catch (IOException e) {
            throw new ProcessException("Failed to send message to Claude CLI", e);
        }
    }
    
    @Override
    public ResultMessage receive() throws Exception {
        ensureConnected();
        
        try {
            // Poll with timeout
            ResultMessage message = messageQueue.poll(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (message == null) {
                throw new ClaudeSDKException("Timeout waiting for response from Claude");
            }
            return message;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ClaudeSDKException("Interrupted while waiting for response", e);
        }
    }
    
    @Override
    public void interrupt() throws Exception {
        ensureConnected();
        
        try {
            // Send interrupt signal to process
            if (process != null && process.isAlive()) {
                // Send Ctrl+C signal
                process.destroyForcibly();
                // Reconnect
                cleanup();
                connect();
            }
        } catch (Exception e) {
            throw new ProcessException("Failed to send interrupt signal", e);
        }
    }
    
    @Override
    public boolean isConnected() {
        return connected.get() && process != null && process.isAlive();
    }
    
    @Override
    public void close() throws IOException {
        cleanup();
    }
    
    // Helper methods
    
    private List<String> buildCommand() {
        List<String> command = new ArrayList<>();
        command.add(CLAUDE_COMMAND);
        command.add("--print");  // Non-interactive mode
        command.add("--output-format");
        command.add("json");  // JSON output format
        
        // Add permission mode
        if (options.getToolPermission() != null) {
            String permissionMode = switch (options.getToolPermission()) {
                case ALLOW -> "bypassPermissions";
                case DENY -> "default";  // Will use denied tools list
                case ASK -> "default";
            };
            command.add("--permission-mode");
            command.add(permissionMode);
        }
        
        // Add allowed/denied tools
        if (options.getAllowedTools() != null && !options.getAllowedTools().isEmpty()) {
            command.add("--allowed-tools");
            command.add(String.join(",", options.getAllowedTools()));
        }
        
        if (options.getDeniedTools() != null && !options.getDeniedTools().isEmpty()) {
            command.add("--disallowed-tools");
            command.add(String.join(",", options.getDeniedTools()));
        }
        
        // Add other flags
        if (Boolean.FALSE.equals(options.getAllowEdit())) {
            command.add("--no-edit");
        }
        
        if (Boolean.FALSE.equals(options.getAllowBrowser())) {
            command.add("--no-browser");
        }
        
        if (Boolean.FALSE.equals(options.getAllowScreenshot())) {
            command.add("--no-screenshot");
        }
        
        if (Boolean.TRUE.equals(options.getVerbose())) {
            command.add("--verbose");
        }
        
        if (options.getMaxTokens() != null) {
            command.add("--max-tokens");
            command.add(options.getMaxTokens().toString());
        }
        
        if (options.getTemperature() != null) {
            command.add("--temperature");
            command.add(options.getTemperature().toString());
        }
        
        return command;
    }
    
    private void readMessages() {
        try {
            String line;
            while (connected.get() && (line = reader.readLine()) != null) {
                try {
                    // Parse JSON response
                    ResultMessage message = MessageParser.parseResultMessage(line, objectMapper);
                    if (message != null) {
                        messageQueue.offer(message);
                        log.debug("Received message: {}", line);
                    }
                } catch (Exception e) {
                    log.error("Failed to parse message: {}", line, e);
                }
            }
        } catch (IOException e) {
            if (connected.get()) {
                log.error("Error reading from Claude CLI", e);
            }
        }
    }
    
    private void readErrors() {
        try {
            String line;
            while (connected.get() && (line = errorReader.readLine()) != null) {
                log.error("Claude CLI error: {}", line);
            }
        } catch (IOException e) {
            if (connected.get()) {
                log.error("Error reading error stream", e);
            }
        }
    }
    
    private void ensureConnected() {
        if (!isConnected()) {
            throw new IllegalStateException("Transport is not connected");
        }
    }
    
    private void cleanup() {
        connected.set(false);
        
        // Cancel reader task
        if (readerTask != null) {
            readerTask.cancel(true);
        }
        
        // Close streams
        closeQuietly(writer);
        closeQuietly(reader);
        closeQuietly(errorReader);
        
        // Destroy process
        if (process != null) {
            process.destroyForcibly();
            try {
                process.waitFor(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            process = null;
        }
        
        // Clear queue
        messageQueue.clear();
    }
    
    private void closeQuietly(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException e) {
                log.debug("Error closing resource", e);
            }
        }
    }
}