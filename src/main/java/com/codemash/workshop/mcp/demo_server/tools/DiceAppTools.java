package com.codemash.workshop.mcp.demo_server.tools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.context.MetaProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class DiceAppTools {

    public static final String APP_URI = "ui://dice/d20.html";
    private static final String APP_MIME_TYPE = "text/html;profile=mcp-app";
    private static final String APP_RESOURCE_PATH = "static/d20-app.html";

    @McpResource(
        uri = APP_URI,
        name = "D20 Dice Roller UI",
        description = "Interactive UI to roll a 20-sided die (d20) and display the result.",
        mimeType = APP_MIME_TYPE,
        metaProvider = D20ResourceMetaProvider.class
    )
    public String getD20AppHtml() {
        try {
            return new ClassPathResource(APP_RESOURCE_PATH).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load MCP App HTML resource: " + APP_RESOURCE_PATH, e);
        }
    }

    @McpTool(
        name = "roll_d20",
        description = "Rolls a 20-sided die (d20) and displays the result in an interactive D20 Dice Roller UI.",
        annotations = @McpTool.McpAnnotations(
            readOnlyHint = true,
            destructiveHint = false,
            idempotentHint = false,
            openWorldHint = false
        ),
        metaProvider = D20ToolMetaProvider.class
    )
    public McpSchema.CallToolResult rollD20() {
        int roll = ThreadLocalRandom.current().nextInt(1, 21);
        String critical = roll == 20 ? "success" : (roll == 1 ? "fail" : "none");
        String text = switch (roll) {
            case 20 -> "Rolled a d20: 20 (Natural 20!)";
            case 1 -> "Rolled a d20: 1 (Natural 1!)";
            default -> "Rolled a d20: " + roll;
        };

        return McpSchema.CallToolResult.builder()
            .addTextContent(text)
            .structuredContent(Map.of(
                "roll", roll,
                "sides", 20,
                "critical", critical
            ))
            .build();
    }

    public static final class D20ToolMetaProvider implements MetaProvider {
        @Override
        public Map<String, Object> getMeta() {
            return Map.of(
                "ui", Map.of("resourceUri", APP_URI),
                "ui/resourceUri", APP_URI
            );
        }
    }

    public static final class D20ResourceMetaProvider implements MetaProvider {
        @Override
        public Map<String, Object> getMeta() {
            return Map.of(
                "ui", Map.of("prefersBorder", false)
            );
        }
    }
}
