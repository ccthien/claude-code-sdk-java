package com.ctmlab.claudecode.types;

import java.util.Map;

/**
 * Context for tool permission requests.
 */
public class ToolPermissionContext {
    private String toolName;
    private Map<String, Object> input;
    private Message[] messages;
    private Map<String, Object> metadata;
    
    public ToolPermissionContext() {}
    
    // Getters and Setters
    public String getToolName() {
        return toolName;
    }
    
    public void setToolName(String toolName) {
        this.toolName = toolName;
    }
    
    public Map<String, Object> getInput() {
        return input;
    }
    
    public void setInput(Map<String, Object> input) {
        this.input = input;
    }
    
    public Message[] getMessages() {
        return messages;
    }
    
    public void setMessages(Message[] messages) {
        this.messages = messages;
    }
    
    public Map<String, Object> getMetadata() {
        return metadata;
    }
    
    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
}