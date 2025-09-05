package com.ctmlab.claudecode.types;

import java.util.function.Predicate;

/**
 * Configuration for a hook.
 */
public class HookConfig {
    private String type;
    private Predicate<HookContext> matcher;
    private HookCallback callback;
    private String name;
    private boolean enabled = true;
    
    public HookConfig() {}
    
    // Getters and Setters
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public Predicate<HookContext> getMatcher() {
        return matcher;
    }
    
    public void setMatcher(Predicate<HookContext> matcher) {
        this.matcher = matcher;
    }
    
    public HookCallback getCallback() {
        return callback;
    }
    
    public void setCallback(HookCallback callback) {
        this.callback = callback;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}