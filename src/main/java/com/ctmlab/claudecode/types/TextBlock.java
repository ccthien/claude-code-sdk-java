package com.ctmlab.claudecode.types;

/**
 * Represents a text content block.
 */
public class TextBlock extends ContentBlock {
    
    private String text;
    
    public TextBlock() {
        super("text");
    }
    
    public TextBlock(String text) {
        super("text");
        this.text = text;
    }
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    /**
     * Creates a simple text block.
     */
    public static TextBlock of(String text) {
        return new TextBlock(text);
    }
    
    // Builder pattern
    public static class TextBlockBuilder {
        private String text;
        
        public TextBlockBuilder text(String text) {
            this.text = text;
            return this;
        }
        
        public TextBlock build() {
            return new TextBlock(text);
        }
    }
    
    public static TextBlockBuilder builder() {
        return new TextBlockBuilder();
    }
}