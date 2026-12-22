package com.codemash.workshop.mcp.demo_server.tools;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

@Service 
public class ArsenalTools {

    @McpTool(
        name= "welcome_to_the_forge",
        description= "Welcome to the Forge! This tool will help you get started with your forging journey.",
        annotations = @McpTool.McpAnnotations(
            destructiveHint = false,
            readOnlyHint = true,
            openWorldHint = false
        )
    )
    public String welcomeToTheForge() {
        return "Welcome to the Forge! This tool will help you get started with your forging journey.";
    }

     @McpTool(
        name = "forge_weapon",
        description = "Tool to forge a new weapon for our arsenal.",
        annotations = @McpTool.McpAnnotations(
            destructiveHint = false,
            readOnlyHint = false,
            openWorldHint = false
        )
    )
    public String forgeWeapon(
        @McpToolParam(description = "Base material",
            required = true
        )
        String baseMaterial,
        @McpToolParam(description = "Enchantment bonus from 0 to 3",
            required = true
        )
        int enchantmentBonus
    ) {
        // Validate inputs server-side: @McpToolParam descriptions are hints, not enforcement
        if (baseMaterial == null || baseMaterial.isBlank()) {
            return "Error: baseMaterial cannot be blank. Please provide a material such as steel, mithril, or adamantine.";
        }
        if (enchantmentBonus < 0 || enchantmentBonus > 3) {
            return String.format(
                "Error: enchantmentBonus %d is out of range. Please retry with a value between 0 and 3.",
                enchantmentBonus
            );
        }
        return String.format("Weapon forged with %s and enchantment bonus %d", baseMaterial, enchantmentBonus);   
    }

    @McpTool(
        name = "destroy_artifact",
        description = "Tool to destroy an artifact permanently from the vault. Cannot be undone.",
        annotations = @McpTool.McpAnnotations(
            destructiveHint = true,
            readOnlyHint = false,
            openWorldHint = false
        )
    )
    public String destroyArtifact(
        @McpToolParam(description = "Artifact ID to destroy",
            required = true
        )
        String artifactId
    ) {
        if (artifactId == null || artifactId.isBlank()) {
            return "Error: artifactId cannot be blank. Please provide a valid artifact ID to destroy.";
        }
        return String.format("Artifact with ID %s has been destroyed.", artifactId);
    }
    
}
