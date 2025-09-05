package com.ctmlab.claudecode.types;

import java.util.Map;

/**
 * Context information provided to hooks.
 */
public class HookContext {
    private String eventType;
    private String toolName;
    private Map<String, Object> toolInput;
    private Object toolResult;
    private Message currentMessage;
    private Message[] messages;
    private Map<String, Object> metadata;
    
    public HookContext() {}
    
    // Getters and Setters
    public String getEventType() {
        return eventType;
    }
    
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }
    
    public String getToolName() {
        return toolName;
    }
    
    public void setToolName(String toolName) {
        this.toolName = toolName;
    }
    
    public Map<String, Object> getToolInput() {
        return toolInput;
    }
    
    public void setToolInput(Map<String, Object> toolInput) {
        this.toolInput = toolInput;
    }
    
    public Object getToolResult() {
        return toolResult;
    }
    
    public void setToolResult(Object toolResult) {
        this.toolResult = toolResult;
    }
    
    public Message getCurrentMessage() {
        return currentMessage;
    }
    
    public void setCurrentMessage(Message currentMessage) {
        this.currentMessage = currentMessage;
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