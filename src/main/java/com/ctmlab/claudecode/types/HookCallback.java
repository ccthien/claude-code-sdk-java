package com.ctmlab.claudecode.types;

import java.util.concurrent.CompletableFuture;

/**
 * Callback interface for hooks.
 */
@FunctionalInterface
public interface HookCallback {
    /**
     * Called when a hook is triggered.
     * 
     * @param context The context of the hook event
     * @return A future that completes when the hook processing is done
     */
    CompletableFuture<Void> execute(HookContext context);
}