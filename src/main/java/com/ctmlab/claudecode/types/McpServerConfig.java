package com.ctmlab.claudecode.types;

/**
 * Base configuration for MCP servers.
 */
public class McpServerConfig {
    protected String type;
    protected String name;
    
    public McpServerConfig() {}
    
    public McpServerConfig(String type, String name) {
        this.type = type;
        this.name = name;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
}