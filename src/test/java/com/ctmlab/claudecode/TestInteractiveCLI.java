package com.ctmlab.claudecode;

import java.io.*;
import java.util.concurrent.TimeUnit;

/**
 * Direct test of Claude CLI in interactive mode
 */
public class TestInteractiveCLI {
    
    public static void main(String[] args) {
        System.out.println("=== Testing Claude CLI Interactive Mode ===\n");
        
        try {
            // Start claude in interactive mode
            ProcessBuilder pb = new ProcessBuilder("claude.cmd");
            pb.redirectErrorStream(false);
            Process process = pb.start();
            
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            // Start threads to read output
            Thread outputReader = new Thread(() -> {
                try {
                    char[] buffer = new char[1024];
                    int charsRead;
                    System.out.println("Output reader started...");
                    while ((charsRead = reader.read(buffer)) != -1) {
                        String chunk = new String(buffer, 0, charsRead);
                        System.out.print("[OUT] " + chunk);
                        System.out.flush();
                    }
                } catch (IOException e) {
                    System.err.println("Output reader error: " + e);
                }
            });
            
            Thread errorReaderThread = new Thread(() -> {
                try {
                    String line;
                    System.out.println("Error reader started...");
                    while ((line = errorReader.readLine()) != null) {
                        System.err.println("[ERR] " + line);
                    }
                } catch (IOException e) {
                    System.err.println("Error reader error: " + e);
                }
            });
            
            outputReader.start();
            errorReaderThread.start();
            
            // Wait a bit for initialization
            Thread.sleep(2000);
            
            // Send a simple message
            System.out.println("\nSending message: 'What is 2 + 2?'");
            writer.write("What is 2 + 2? Answer with just the number.");
            writer.newLine();
            writer.flush();
            
            // Wait for response
            System.out.println("Waiting for response...");
            Thread.sleep(10000);
            
            // Send another message
            System.out.println("\nSending message: 'What is 3 + 3?'");
            writer.write("What is 3 + 3? Answer with just the number.");
            writer.newLine();
            writer.flush();
            
            // Wait for response
            Thread.sleep(10000);
            
            // Try to exit
            System.out.println("\nSending exit command...");
            writer.write("exit");
            writer.newLine();
            writer.flush();
            
            // Wait for process to end
            boolean exited = process.waitFor(5, TimeUnit.SECONDS);
            
            if (!exited) {
                System.out.println("\nProcess didn't exit gracefully, destroying...");
                process.destroyForcibly();
            }
            
            System.out.println("\n=== Test Complete ===");
            
        } catch (Exception e) {
            System.err.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}