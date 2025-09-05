package com.ctmlab.claudecode.exceptions;

/**
 * Exception thrown when there are process-related errors.
 */
public class ProcessException extends ClaudeSDKException {
    
    public ProcessException(String message) {
        super(message);
    }
    
    public ProcessException(String message, Throwable cause) {
        super(message, cause);
    }
}