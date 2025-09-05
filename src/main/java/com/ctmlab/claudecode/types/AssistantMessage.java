package com.ctmlab.claudecode.types;

import java.util.List;

/**
 * Represents a message from the assistant (Claude).
 */
public class AssistantMessage extends Message {
    
    private List<ContentBlock> contentBlocks;
    
    public AssistantMessage() {
        super("assistant", null);
    }
    
    public AssistantMessage(Object content) {
        super("assistant", content);
    }
    
    public List<ContentBlock> getContentBlocks() {
        return contentBlocks;
    }
    
    public void setContentBlocks(List<ContentBlock> contentBlocks) {
        this.contentBlocks = contentBlocks;
    }
    
    // Builder pattern
    public static class AssistantMessageBuilder {
        private String role = "assistant";
        private Object content;
        private List<ContentBlock> contentBlocks;
        
        public AssistantMessageBuilder role(String role) {
            this.role = role;
            return this;
        }
        
        public AssistantMessageBuilder content(Object content) {
            this.content = content;
            return this;
        }
        
        public AssistantMessageBuilder contentBlocks(List<ContentBlock> contentBlocks) {
            this.contentBlocks = contentBlocks;
            return this;
        }
        
        public AssistantMessage build() {
            AssistantMessage message = new AssistantMessage(content);
            message.setRole(role);
            message.setContentBlocks(contentBlocks);
            return message;
        }
    }
    
    public static AssistantMessageBuilder builder() {
        return new AssistantMessageBuilder();
    }
}