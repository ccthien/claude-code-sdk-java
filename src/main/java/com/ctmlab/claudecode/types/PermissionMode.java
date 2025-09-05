package com.ctmlab.claudecode.types;

/**
 * Permission modes for Claude Code operations.
 */
public enum PermissionMode {
    /**
     * Allow all operations without prompting.
     */
    ALLOW,
    
    /**
     * Deny all operations.
     */
    DENY,
    
    /**
     * Prompt the user for each operation.
     */
    ASK
}