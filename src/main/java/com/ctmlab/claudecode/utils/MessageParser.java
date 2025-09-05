package com.ctmlab.claudecode.utils;

import com.ctmlab.claudecode.exceptions.CLIJSONDecodeException;
import com.ctmlab.claudecode.types.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for parsing messages from Claude CLI.
 */
public class MessageParser {
    
    private static final Logger log = LoggerFactory.getLogger(MessageParser.class);
    
    private MessageParser() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Parse a result message from JSON string.
     *
     * @param json The JSON string
     * @param mapper The ObjectMapper to use
     * @return The parsed ResultMessage
     * @throws CLIJSONDecodeException if parsing fails
     */
    public static ResultMessage parseResultMessage(String json, ObjectMapper mapper) throws CLIJSONDecodeException {
        try {
            JsonNode root = mapper.readTree(json);
            
            // Check message type
            String type = root.path("type").asText();
            if (!"result".equals(type) && !"message".equals(type)) {
                log.debug("Ignoring non-result message type: {}", type);
                return null;
            }
            
            ResultMessage.ResultMessageBuilder builder = ResultMessage.builder();
            builder.type(type);
            
            // Parse message content
            if (root.has("message")) {
                JsonNode messageNode = root.get("message");
                AssistantMessage assistantMessage = parseAssistantMessage(messageNode, mapper);
                builder.message(assistantMessage);
            }
            
            // Parse content blocks
            if (root.has("content")) {
                List<ContentBlock> contentBlocks = parseContentBlocks(root.get("content"), mapper);
                builder.content(contentBlocks);
            }
            
            // Parse metadata
            if (root.has("interrupted")) {
                builder.interrupted(root.get("interrupted").asBoolean());
            }
            
            if (root.has("error")) {
                builder.error(root.get("error").asText());
            }
            
            return builder.build();
            
        } catch (JsonProcessingException e) {
            throw new CLIJSONDecodeException("Failed to parse result message: " + json, e);
        } catch (Exception e) {
            throw new CLIJSONDecodeException("Unexpected error parsing result message: " + json, e);
        }
    }
    
    /**
     * Parse an assistant message from JSON node.
     */
    private static AssistantMessage parseAssistantMessage(JsonNode node, ObjectMapper mapper) {
        AssistantMessage.AssistantMessageBuilder builder = AssistantMessage.builder();
        
        if (node.has("role")) {
            builder.role(node.get("role").asText());
        }
        
        if (node.has("content")) {
            JsonNode contentNode = node.get("content");
            if (contentNode.isArray()) {
                List<ContentBlock> blocks = parseContentBlocks(contentNode, mapper);
                builder.contentBlocks(blocks);
                builder.content(blocks);
            } else if (contentNode.isTextual()) {
                builder.content(contentNode.asText());
            }
        }
        
        return builder.build();
    }
    
    /**
     * Parse content blocks from JSON node.
     */
    private static List<ContentBlock> parseContentBlocks(JsonNode node, ObjectMapper mapper) {
        List<ContentBlock> blocks = new ArrayList<>();
        
        if (node.isArray()) {
            for (JsonNode blockNode : node) {
                ContentBlock block = parseContentBlock(blockNode, mapper);
                if (block != null) {
                    blocks.add(block);
                }
            }
        }
        
        return blocks;
    }
    
    /**
     * Parse a single content block from JSON node.
     */
    private static ContentBlock parseContentBlock(JsonNode node, ObjectMapper mapper) {
        String type = node.path("type").asText();
        
        try {
            switch (type) {
                case "text":
                    return TextBlock.builder()
                        .text(node.path("text").asText())
                        .build();
                    
                case "thinking":
                    return ThinkingBlock.builder()
                        .thinking(node.path("thinking").asText())
                        .build();
                    
                case "tool_use":
                    return ToolUseBlock.builder()
                        .id(node.path("id").asText())
                        .name(node.path("name").asText())
                        .input(mapper.convertValue(node.get("input"), mapper.getTypeFactory().constructMapType(
                            java.util.Map.class, String.class, Object.class)))
                        .build();
                    
                case "tool_result":
                    ToolResultBlock.ToolResultBlockBuilder resultBuilder = ToolResultBlock.builder()
                        .toolUseId(node.path("tool_use_id").asText());
                    
                    if (node.has("content")) {
                        resultBuilder.content(mapper.convertValue(node.get("content"), Object.class));
                    }
                    
                    if (node.has("is_error")) {
                        resultBuilder.isError(node.get("is_error").asBoolean());
                    }
                    
                    return resultBuilder.build();
                    
                default:
                    log.warn("Unknown content block type: {}", type);
                    return null;
            }
        } catch (Exception e) {
            log.error("Failed to parse content block of type: {}", type, e);
            return null;
        }
    }
}