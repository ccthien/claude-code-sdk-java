package com.ctmlab.claudecode.exceptions;

/**
 * Exception thrown when there are issues connecting to the Claude CLI.
 */
public class CLIConnectionException extends ClaudeSDKException {
    
    public CLIConnectionException(String message) {
        super(message);
    }
    
    public CLIConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}