package com.codemash.workshop.mcp.demo_server.tools;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Service;

@Service
public class DiceTools {

    @McpTool(
        name = "roll_d20",
        description = "Rolls a 20-sided die (d20) and returns a random integer between 1 and 20.",
        annotations = @McpTool.McpAnnotations(
            readOnlyHint = true,
            destructiveHint = false,
            idempotentHint = false,
            openWorldHint = false
        )
    )
    public int rollD20() {
        return ThreadLocalRandom.current().nextInt(1, 21);
    }
}
