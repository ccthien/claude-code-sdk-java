package com.ctmlab.claudecode.types;

/**
 * Represents a system message for setting context or instructions.
 */
public class SystemMessage extends Message {
    
    public SystemMessage() {
        super("system", null);
    }
    
    public SystemMessage(Object content) {
        super("system", content);
    }
    
    /**
     * Creates a simple text system message.
     */
    public static SystemMessage of(String content) {
        return new SystemMessage(content);
    }
}