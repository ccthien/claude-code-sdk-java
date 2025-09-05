package com.ctmlab.claudecode.types;

import java.util.concurrent.CompletableFuture;

/**
 * Callback interface for tool permission decisions.
 */
@FunctionalInterface
public interface ToolPermissionCallback {
    /**
     * Called when Claude wants to use a tool.
     * 
     * @param context The context of the tool use request
     * @return A future containing the permission result
     */
    CompletableFuture<PermissionResult> canUseTool(ToolPermissionContext context);
}