package com.ctmlab.claudecode.exceptions;

/**
 * Exception thrown when the Claude CLI is not found.
 */
public class CLINotFoundException extends ClaudeSDKException {
    
    public CLINotFoundException(String message) {
        super(message);
    }
    
    public CLINotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}