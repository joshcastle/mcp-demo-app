package com.codemash.workshop.mcp.demo_server.tools;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Service;

@Service
public class ArsenalTools {

    @McpTool(
        name = "welcome_to_the_forge",
        description = "Welcome to the Forge! This tool will help you get started with your forging journey."
    )
    public String welcomeToTheForge() {
        return "Welcome to the Forge! This tool will help you get started with your forging journey.";
    }
}
