package com.ctmlab.claudecode.types;

import java.util.List;

/**
 * Represents the result of a Claude query.
 */
public class ResultMessage {
    private String type;
    private AssistantMessage message;
    private List<ContentBlock> content;
    private Boolean interrupted;
    private String error;
    
    public ResultMessage() {}
    
    // Getters and Setters
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public AssistantMessage getMessage() {
        return message;
    }
    
    public void setMessage(AssistantMessage message) {
        this.message = message;
    }
    
    public List<ContentBlock> getContent() {
        return content;
    }
    
    public void setContent(List<ContentBlock> content) {
        this.content = content;
    }
    
    public Boolean getInterrupted() {
        return interrupted;
    }
    
    public void setInterrupted(Boolean interrupted) {
        this.interrupted = interrupted;
    }
    
    public String getError() {
        return error;
    }
    
    public void setError(String error) {
        this.error = error;
    }
    
    // Builder pattern
    public static class ResultMessageBuilder {
        private String type;
        private AssistantMessage message;
        private List<ContentBlock> content;
        private Boolean interrupted;
        private String error;
        
        public ResultMessageBuilder type(String type) {
            this.type = type;
            return this;
        }
        
        public ResultMessageBuilder message(AssistantMessage message) {
            this.message = message;
            return this;
        }
        
        public ResultMessageBuilder content(List<ContentBlock> content) {
            this.content = content;
            return this;
        }
        
        public ResultMessageBuilder interrupted(Boolean interrupted) {
            this.interrupted = interrupted;
            return this;
        }
        
        public ResultMessageBuilder error(String error) {
            this.error = error;
            return this;
        }
        
        public ResultMessage build() {
            ResultMessage msg = new ResultMessage();
            msg.type = type;
            msg.message = message;
            msg.content = content;
            msg.interrupted = interrupted;
            msg.error = error;
            return msg;
        }
    }
    
    public static ResultMessageBuilder builder() {
        return new ResultMessageBuilder();
    }
}