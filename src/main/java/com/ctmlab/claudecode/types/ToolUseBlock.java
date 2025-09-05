package com.ctmlab.claudecode.types;

import java.util.Map;

/**
 * Represents a tool use content block.
 */
public class ToolUseBlock extends ContentBlock {
    
    private String id;
    private String name;
    private Map<String, Object> input;
    
    public ToolUseBlock() {
        super("tool_use");
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Map<String, Object> getInput() {
        return input;
    }
    
    public void setInput(Map<String, Object> input) {
        this.input = input;
    }
    
    // Builder
    public static class ToolUseBlockBuilder {
        private String id;
        private String name;
        private Map<String, Object> input;
        
        public ToolUseBlockBuilder id(String id) {
            this.id = id;
            return this;
        }
        
        public ToolUseBlockBuilder name(String name) {
            this.name = name;
            return this;
        }
        
        public ToolUseBlockBuilder input(Map<String, Object> input) {
            this.input = input;
            return this;
        }
        
        public ToolUseBlock build() {
            ToolUseBlock block = new ToolUseBlock();
            block.id = id;
            block.name = name;
            block.input = input;
            return block;
        }
    }
    
    public static ToolUseBlockBuilder builder() {
        return new ToolUseBlockBuilder();
    }
}