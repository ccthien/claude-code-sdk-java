package com.ctmlab.claudecode;

import java.io.*;
import java.util.concurrent.TimeUnit;

/**
 * Simple test to verify Claude CLI interaction works
 */
public class SimpleTest {
    
    public static void main(String[] args) {
        System.out.println("Claude Code SDK Java - Simple Test");
        System.out.println("===================================");
        
        // Test 1: Check if claude command exists
        testClaudeCommand();
        
        // Test 2: Test simple message sending
        testSimpleMessage();
    }
    
    private static void testClaudeCommand() {
        System.out.println("\n1. Testing Claude CLI availability...");
        try {
            // On Windows, try with .cmd extension
            String claudeCmd = System.getProperty("os.name").toLowerCase().contains("windows") 
                ? "claude.cmd" : "claude";
            ProcessBuilder pb = new ProcessBuilder(claudeCmd, "--version");
            Process process = pb.start();
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("   Claude Version: " + line);
            }
            
            boolean finished = process.waitFor(5, TimeUnit.SECONDS);
            if (finished && process.exitValue() == 0) {
                System.out.println("   ✓ Claude CLI is available");
            } else {
                System.out.println("   ✗ Claude CLI check failed");
            }
        } catch (IOException e) {
            System.out.println("   ✗ Claude CLI not found: " + e.getMessage());
            System.out.println("   Please ensure 'claude' command is installed and in PATH");
        } catch (Exception e) {
            System.out.println("   ✗ Error: " + e.getMessage());
        }
    }
    
    private static void testSimpleMessage() {
        System.out.println("\n2. Testing simple message to Claude...");
        try {
            // Start claude process
            String claudeCmd = System.getProperty("os.name").toLowerCase().contains("windows") 
                ? "claude.cmd" : "claude";
            ProcessBuilder pb = new ProcessBuilder(claudeCmd, "What is 2 + 2?");
            pb.redirectErrorStream(true);
            Process process = pb.start();
            
            // Read response
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            System.out.println("   Response from Claude:");
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("   " + line);
            }
            
            boolean finished = process.waitFor(30, TimeUnit.SECONDS);
            if (finished) {
                System.out.println("   ✓ Message test completed");
            } else {
                System.out.println("   ✗ Message test timed out");
                process.destroyForcibly();
            }
        } catch (IOException e) {
            System.out.println("   ✗ Failed to send message: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("   ✗ Error: " + e.getMessage());
        }
    }
}