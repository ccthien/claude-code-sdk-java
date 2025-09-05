package com.ctmlab.claudecode.transport;

import com.ctmlab.claudecode.types.Message;
import com.ctmlab.claudecode.types.ResultMessage;

import java.io.Closeable;

/**
 * Transport interface for communication with Claude Code.
 */
public interface Transport extends Closeable {
    /**
     * Connect to the transport.
     *
     * @throws Exception if connection fails
     */
    void connect() throws Exception;
    
    /**
     * Send a message through the transport.
     *
     * @param message The message to send
     * @throws Exception if sending fails
     */
    void send(Message message) throws Exception;
    
    /**
     * Receive a message from the transport.
     *
     * @return The received message, or null if no message available
     * @throws Exception if receiving fails
     */
    ResultMessage receive() throws Exception;
    
    /**
     * Send an interrupt signal.
     *
     * @throws Exception if interrupt fails
     */
    void interrupt() throws Exception;
    
    /**
     * Check if the transport is connected.
     *
     * @return true if connected, false otherwise
     */
    boolean isConnected();
}