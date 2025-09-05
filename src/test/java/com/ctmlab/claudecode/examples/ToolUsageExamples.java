package com.ctmlab.claudecode.examples;

import com.ctmlab.claudecode.ClaudeCode;
import com.ctmlab.claudecode.types.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Tool usage and permission examples.
 * 
 * Demonstrates how to work with Claude's tools and control permissions,
 * equivalent to the Python SDK's tool examples.
 */
public class ToolUsageExamples {
    
    public static void main(String[] args) {
        // Run tool examples
        basicToolUsageExample();
        toolPermissionsExample();
        customToolPermissionCallbackExample();
        workingDirectoryExample();
        allowedAndDeniedToolsExample();
    }
    
    /**
     * Basic Tool Usage Example
     * 
     * Python equivalent:
     * ```python
     * options = ClaudeCodeOptions(
     *     allowed_tools=["Read", "Write", "Bash"],
     *     permission_mode='acceptEdits'
     * )
     * ```
     */
    public static void basicToolUsageExample() {
        System.out.println("=== Basic Tool Usage Example ===");
        
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .allowedTools(List.of("Read", "Write", "Bash"))
            .toolPermission(PermissionMode.ALLOW)  // Auto-accept tool usage
            .build();
        
        System.out.println("Requesting Claude to create a file...");
        
        ResultMessage result = ClaudeCode.query(
            "Create a hello.py file with a simple Python hello world program",
            options
        ).block();
        
        // Process tool use and results
        if (result != null && result.getContent() != null) {
            for (ContentBlock block : result.getContent()) {
                if (block instanceof ToolUseBlock) {
                    ToolUseBlock toolUse = (ToolUseBlock) block;
                    System.out.println("Tool used: " + toolUse.getName());
                    System.out.println("Tool input: " + toolUse.getInput());
                } else if (block instanceof ToolResultBlock) {
                    ToolResultBlock toolResult = (ToolResultBlock) block;
                    System.out.println("Tool result: " + toolResult.getContent());
                } else if (block instanceof TextBlock) {
                    System.out.println("Claude: " + ((TextBlock) block).getText());
                }
            }
        }
        
        System.out.println();
    }
    
    /**
     * Tool Permissions Example
     * 
     * Demonstrates different permission modes
     */
    public static void toolPermissionsExample() {
        System.out.println("=== Tool Permissions Example ===");
        
        // Example 1: ALLOW - Auto-accept all tools
        System.out.println("\n1. ALLOW mode - Auto-accept all tools:");
        ClaudeCodeOptions allowOptions = ClaudeCodeOptions.builder()
            .toolPermission(PermissionMode.ALLOW)
            .build();
        
        ClaudeCode.query("What files are in the current directory?", allowOptions)
            .doOnNext(result -> System.out.println("With ALLOW: Tools execute automatically"))
            .block();
        
        // Example 2: DENY - Reject all tools
        System.out.println("\n2. DENY mode - Reject all tools:");
        ClaudeCodeOptions denyOptions = ClaudeCodeOptions.builder()
            .toolPermission(PermissionMode.DENY)
            .build();
        
        ClaudeCode.query("What files are in the current directory?", denyOptions)
            .doOnNext(result -> System.out.println("With DENY: Tools are blocked"))
            .block();
        
        // Example 3: ASK - Interactive mode (default)
        System.out.println("\n3. ASK mode - Prompt for each tool (default):");
        ClaudeCodeOptions askOptions = ClaudeCodeOptions.builder()
            .toolPermission(PermissionMode.ASK)
            .build();
        
        System.out.println("With ASK: User would be prompted for permission");
        
        System.out.println();
    }
    
    /**
     * Custom Tool Permission Callback Example
     * 
     * Shows how to implement custom permission logic
     */
    public static void customToolPermissionCallbackExample() {
        System.out.println("=== Custom Tool Permission Callback Example ===");
        
        // Create custom permission callback
        ToolPermissionCallback customCallback = context -> {
            String toolName = context.getToolName();
            Map<String, Object> input = context.getInput();
            
            System.out.println("Permission request for tool: " + toolName);
            System.out.println("Tool input: " + input);
            
            // Custom logic: Allow Read, deny Write, ask for others
            if ("Read".equals(toolName)) {
                System.out.println("-> Automatically allowing Read");
                return CompletableFuture.completedFuture(PermissionResult.allow());
            } else if ("Write".equals(toolName)) {
                System.out.println("-> Automatically denying Write");
                return CompletableFuture.completedFuture(
                    PermissionResult.deny("Writing is not allowed in this session")
                );
            } else {
                System.out.println("-> Would prompt user for: " + toolName);
                // In real implementation, would prompt user
                return CompletableFuture.completedFuture(PermissionResult.allow());
            }
        };
        
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .toolPermissionCallback(customCallback)
            .build();
        
        System.out.println("\nTesting custom permissions:");
        ClaudeCode.query("Read the README file and then create a summary.txt", options)
            .doOnNext(result -> {
                if (result.getError() != null) {
                    System.out.println("Error: " + result.getError());
                }
            })
            .block();
        
        System.out.println();
    }
    
    /**
     * Working Directory Example
     * 
     * Python equivalent:
     * ```python
     * options = ClaudeCodeOptions(cwd="/path/to/project")
     * ```
     */
    public static void workingDirectoryExample() {
        System.out.println("=== Working Directory Example ===");
        
        String projectPath = System.getProperty("user.dir");
        
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .workingDirectory(projectPath)
            .toolPermission(PermissionMode.ALLOW)
            .build();
        
        System.out.println("Working directory set to: " + projectPath);
        
        ResultMessage result = ClaudeCode.query(
            "What's the current working directory and list any Java files you can see?",
            options
        ).block();
        
        if (result != null && result.getContent() != null) {
            for (ContentBlock block : result.getContent()) {
                if (block instanceof TextBlock) {
                    System.out.println("Claude: " + ((TextBlock) block).getText());
                }
            }
        }
        
        System.out.println();
    }
    
    /**
     * Allowed and Denied Tools Example
     * 
     * Shows fine-grained tool control
     */
    public static void allowedAndDeniedToolsExample() {
        System.out.println("=== Allowed and Denied Tools Example ===");
        
        // Configure specific allowed and denied tools
        ClaudeCodeOptions options = ClaudeCodeOptions.builder()
            .allowedTools(List.of("Read", "Glob", "Grep"))  // Only allow read operations
            .deniedTools(List.of("Write", "Edit", "Bash"))  // Explicitly deny modifications
            .toolPermission(PermissionMode.ALLOW)  // Auto-allow the allowed tools
            .allowEdit(false)  // Additional safety: disable editing
            .build();
        
        System.out.println("Configuration:");
        System.out.println("- Allowed tools: Read, Glob, Grep");
        System.out.println("- Denied tools: Write, Edit, Bash");
        System.out.println("- Edit operations: Disabled\n");
        
        // Test with a query that would normally use Write
        ResultMessage result = ClaudeCode.query(
            "Analyze the project structure and create a summary",
            options
        ).block();
        
        if (result != null && result.getContent() != null) {
            boolean hasToolUse = false;
            for (ContentBlock block : result.getContent()) {
                if (block instanceof ToolUseBlock) {
                    ToolUseBlock tool = (ToolUseBlock) block;
                    System.out.println("Tool attempted: " + tool.getName());
                    hasToolUse = true;
                } else if (block instanceof TextBlock) {
                    TextBlock text = (TextBlock) block;
                    if (!hasToolUse) {
                        System.out.println("Response: " + text.getText());
                    }
                }
            }
        }
        
        System.out.println();
    }
}