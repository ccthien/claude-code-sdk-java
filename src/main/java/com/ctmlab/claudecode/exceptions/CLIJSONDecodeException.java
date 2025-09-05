package com.ctmlab.claudecode.exceptions;

/**
 * Exception thrown when there are JSON decoding errors from the CLI.
 */
public class CLIJSONDecodeException extends ClaudeSDKException {
    
    public CLIJSONDecodeException(String message) {
        super(message);
    }
    
    public CLIJSONDecodeException(String message, Throwable cause) {
        super(message, cause);
    }
}