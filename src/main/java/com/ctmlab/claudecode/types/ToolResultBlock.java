package com.ctmlab.claudecode.types;

/**
 * Represents a tool result content block.
 */
public class ToolResultBlock extends ContentBlock {
    
    private String toolUseId;
    private Object content;
    private Boolean isError;
    
    public ToolResultBlock() {
        super("tool_result");
    }
    
    // Getters and Setters
    public String getToolUseId() {
        return toolUseId;
    }
    
    public void setToolUseId(String toolUseId) {
        this.toolUseId = toolUseId;
    }
    
    public Object getContent() {
        return content;
    }
    
    public void setContent(Object content) {
        this.content = content;
    }
    
    public Boolean getIsError() {
        return isError;
    }
    
    public void setIsError(Boolean isError) {
        this.isError = isError;
    }
    
    // Builder
    public static class ToolResultBlockBuilder {
        private String toolUseId;
        private Object content;
        private Boolean isError;
        
        public ToolResultBlockBuilder toolUseId(String toolUseId) {
            this.toolUseId = toolUseId;
            return this;
        }
        
        public ToolResultBlockBuilder content(Object content) {
            this.content = content;
            return this;
        }
        
        public ToolResultBlockBuilder isError(Boolean isError) {
            this.isError = isError;
            return this;
        }
        
        public ToolResultBlock build() {
            ToolResultBlock block = new ToolResultBlock();
            block.toolUseId = toolUseId;
            block.content = content;
            block.isError = isError;
            return block;
        }
    }
    
    public static ToolResultBlockBuilder builder() {
        return new ToolResultBlockBuilder();
    }
}