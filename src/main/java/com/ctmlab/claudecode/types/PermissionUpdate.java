package com.ctmlab.claudecode.types;

import java.util.List;

/**
 * Updated permission settings after a permission check.
 */
public class PermissionUpdate {
    private PermissionMode toolPermission;
    private PermissionMode commandPermission;
    private List<String> allowedTools;
    private List<String> deniedTools;
    private List<String> allowedCommands;
    private List<String> deniedCommands;
    
    public PermissionUpdate() {}
    
    // Getters and Setters
    public PermissionMode getToolPermission() {
        return toolPermission;
    }
    
    public void setToolPermission(PermissionMode toolPermission) {
        this.toolPermission = toolPermission;
    }
    
    public PermissionMode getCommandPermission() {
        return commandPermission;
    }
    
    public void setCommandPermission(PermissionMode commandPermission) {
        this.commandPermission = commandPermission;
    }
    
    public List<String> getAllowedTools() {
        return allowedTools;
    }
    
    public void setAllowedTools(List<String> allowedTools) {
        this.allowedTools = allowedTools;
    }
    
    public List<String> getDeniedTools() {
        return deniedTools;
    }
    
    public void setDeniedTools(List<String> deniedTools) {
        this.deniedTools = deniedTools;
    }
    
    public List<String> getAllowedCommands() {
        return allowedCommands;
    }
    
    public void setAllowedCommands(List<String> allowedCommands) {
        this.allowedCommands = allowedCommands;
    }
    
    public List<String> getDeniedCommands() {
        return deniedCommands;
    }
    
    public void setDeniedCommands(List<String> deniedCommands) {
        this.deniedCommands = deniedCommands;
    }
}