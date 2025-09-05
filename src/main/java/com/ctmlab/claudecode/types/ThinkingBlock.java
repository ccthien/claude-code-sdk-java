package com.ctmlab.claudecode.types;

/**
 * Represents a thinking content block (Claude's internal reasoning).
 */
public class ThinkingBlock extends ContentBlock {
    
    private String thinking;
    
    public ThinkingBlock() {
        super("thinking");
    }
    
    public String getThinking() {
        return thinking;
    }
    
    public void setThinking(String thinking) {
        this.thinking = thinking;
    }
    
    // Builder
    public static class ThinkingBlockBuilder {
        private String thinking;
        
        public ThinkingBlockBuilder thinking(String thinking) {
            this.thinking = thinking;
            return this;
        }
        
        public ThinkingBlock build() {
            ThinkingBlock block = new ThinkingBlock();
            block.thinking = thinking;
            return block;
        }
    }
    
    public static ThinkingBlockBuilder builder() {
        return new ThinkingBlockBuilder();
    }
}