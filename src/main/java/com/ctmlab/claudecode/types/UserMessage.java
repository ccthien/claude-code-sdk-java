package com.ctmlab.claudecode.types;

/**
 * Represents a message from the user.
 */
public class UserMessage extends Message {
    
    public UserMessage() {
        super("user", null);
    }
    
    public UserMessage(Object content) {
        super("user", content);
    }
    
    /**
     * Creates a simple text user message.
     */
    public static UserMessage of(String content) {
        return new UserMessage(content);
    }
}