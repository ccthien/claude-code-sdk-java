package com.ctmlab.claudecode.types;

import java.util.List;
import java.util.Map;

/**
 * Configuration options for Claude Code.
 */
public class ClaudeCodeOptions {
    private String workingDirectory;
    private PermissionMode toolPermission = PermissionMode.ASK;
    private PermissionMode commandPermission = PermissionMode.ASK;
    private List<String> allowedTools;
    private List<String> deniedTools;
    private List<String> allowedCommands;
    private List<String> deniedCommands;
    private Boolean allowEdit = true;
    private Boolean allowBrowser = true;
    private Boolean allowScreenshot = true;
    private Map<String, McpServerConfig> mcpServers;
    private ToolPermissionCallback toolPermissionCallback;
    private List<HookConfig> hooks;
    private Boolean verbose = false;
    private Map<String, String> environment;
    private Integer maxTokens;
    private Double temperature;
    
    public ClaudeCodeOptions() {}
    
    // Getters and Setters
    public String getWorkingDirectory() {
        return workingDirectory;
    }
    
    public void setWorkingDirectory(String workingDirectory) {
        this.workingDirectory = workingDirectory;
    }
    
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
    
    public Boolean getAllowEdit() {
        return allowEdit;
    }
    
    public void setAllowEdit(Boolean allowEdit) {
        this.allowEdit = allowEdit;
    }
    
    public Boolean getAllowBrowser() {
        return allowBrowser;
    }
    
    public void setAllowBrowser(Boolean allowBrowser) {
        this.allowBrowser = allowBrowser;
    }
    
    public Boolean getAllowScreenshot() {
        return allowScreenshot;
    }
    
    public void setAllowScreenshot(Boolean allowScreenshot) {
        this.allowScreenshot = allowScreenshot;
    }
    
    public Map<String, McpServerConfig> getMcpServers() {
        return mcpServers;
    }
    
    public void setMcpServers(Map<String, McpServerConfig> mcpServers) {
        this.mcpServers = mcpServers;
    }
    
    public ToolPermissionCallback getToolPermissionCallback() {
        return toolPermissionCallback;
    }
    
    public void setToolPermissionCallback(ToolPermissionCallback toolPermissionCallback) {
        this.toolPermissionCallback = toolPermissionCallback;
    }
    
    public List<HookConfig> getHooks() {
        return hooks;
    }
    
    public void setHooks(List<HookConfig> hooks) {
        this.hooks = hooks;
    }
    
    public Boolean getVerbose() {
        return verbose;
    }
    
    public void setVerbose(Boolean verbose) {
        this.verbose = verbose;
    }
    
    public Map<String, String> getEnvironment() {
        return environment;
    }
    
    public void setEnvironment(Map<String, String> environment) {
        this.environment = environment;
    }
    
    public Integer getMaxTokens() {
        return maxTokens;
    }
    
    public void setMaxTokens(Integer maxTokens) {
        this.maxTokens = maxTokens;
    }
    
    public Double getTemperature() {
        return temperature;
    }
    
    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }
    
    // Builder pattern
    public static class ClaudeCodeOptionsBuilder {
        private String workingDirectory;
        private PermissionMode toolPermission = PermissionMode.ASK;
        private PermissionMode commandPermission = PermissionMode.ASK;
        private List<String> allowedTools;
        private List<String> deniedTools;
        private List<String> allowedCommands;
        private List<String> deniedCommands;
        private Boolean allowEdit = true;
        private Boolean allowBrowser = true;
        private Boolean allowScreenshot = true;
        private Map<String, McpServerConfig> mcpServers;
        private ToolPermissionCallback toolPermissionCallback;
        private List<HookConfig> hooks;
        private Boolean verbose = false;
        private Map<String, String> environment;
        private Integer maxTokens;
        private Double temperature;
        
        public ClaudeCodeOptionsBuilder workingDirectory(String workingDirectory) {
            this.workingDirectory = workingDirectory;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder toolPermission(PermissionMode toolPermission) {
            this.toolPermission = toolPermission;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder commandPermission(PermissionMode commandPermission) {
            this.commandPermission = commandPermission;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder allowedTools(List<String> allowedTools) {
            this.allowedTools = allowedTools;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder deniedTools(List<String> deniedTools) {
            this.deniedTools = deniedTools;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder allowedCommands(List<String> allowedCommands) {
            this.allowedCommands = allowedCommands;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder deniedCommands(List<String> deniedCommands) {
            this.deniedCommands = deniedCommands;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder allowEdit(Boolean allowEdit) {
            this.allowEdit = allowEdit;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder allowBrowser(Boolean allowBrowser) {
            this.allowBrowser = allowBrowser;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder allowScreenshot(Boolean allowScreenshot) {
            this.allowScreenshot = allowScreenshot;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder mcpServers(Map<String, McpServerConfig> mcpServers) {
            this.mcpServers = mcpServers;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder toolPermissionCallback(ToolPermissionCallback callback) {
            this.toolPermissionCallback = callback;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder hooks(List<HookConfig> hooks) {
            this.hooks = hooks;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder verbose(Boolean verbose) {
            this.verbose = verbose;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder environment(Map<String, String> environment) {
            this.environment = environment;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder maxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
            return this;
        }
        
        public ClaudeCodeOptionsBuilder temperature(Double temperature) {
            this.temperature = temperature;
            return this;
        }
        
        public ClaudeCodeOptions build() {
            ClaudeCodeOptions options = new ClaudeCodeOptions();
            options.workingDirectory = workingDirectory;
            options.toolPermission = toolPermission;
            options.commandPermission = commandPermission;
            options.allowedTools = allowedTools;
            options.deniedTools = deniedTools;
            options.allowedCommands = allowedCommands;
            options.deniedCommands = deniedCommands;
            options.allowEdit = allowEdit;
            options.allowBrowser = allowBrowser;
            options.allowScreenshot = allowScreenshot;
            options.mcpServers = mcpServers;
            options.toolPermissionCallback = toolPermissionCallback;
            options.hooks = hooks;
            options.verbose = verbose;
            options.environment = environment;
            options.maxTokens = maxTokens;
            options.temperature = temperature;
            return options;
        }
    }
    
    public static ClaudeCodeOptionsBuilder builder() {
        return new ClaudeCodeOptionsBuilder();
    }
}