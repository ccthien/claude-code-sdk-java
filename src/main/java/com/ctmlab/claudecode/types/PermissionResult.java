package com.ctmlab.claudecode.types;

/**
 * Result of a permission check.
 */
public class PermissionResult {
    private boolean allowed;
    private String message;
    private PermissionUpdate update;
    
    public PermissionResult() {}
    
    public PermissionResult(boolean allowed, String message) {
        this.allowed = allowed;
        this.message = message;
    }
    
    // Static factory methods
    public static PermissionResult allow() {
        return new PermissionResult(true, null);
    }
    
    public static PermissionResult allow(String message) {
        return new PermissionResult(true, message);
    }
    
    public static PermissionResult deny() {
        return new PermissionResult(false, null);
    }
    
    public static PermissionResult deny(String message) {
        return new PermissionResult(false, message);
    }
    
    // Getters and Setters
    public boolean isAllowed() {
        return allowed;
    }
    
    public void setAllowed(boolean allowed) {
        this.allowed = allowed;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public PermissionUpdate getUpdate() {
        return update;
    }
    
    public void setUpdate(PermissionUpdate update) {
        this.update = update;
    }
}