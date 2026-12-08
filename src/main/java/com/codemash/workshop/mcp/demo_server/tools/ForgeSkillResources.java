package com.codemash.workshop.mcp.demo_server.tools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.ai.mcp.annotation.context.MetaProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class ForgeSkillResources {

    public static final String SKILL_URI = "skill://arcane-smithing/SKILL.md";
    public static final String MATERIALS_URI = "skill://arcane-smithing/references/materials.md";

    private static final String MARKDOWN_MIME_TYPE = "text/markdown";

    @McpResource(
        uri = SKILL_URI,
        name = "arcane-smithing",
        description = "Agent Skill playbook for the Forge Master's multi-step arcane smithing ritual (welcome -> roll_d20 -> forge_weapon / gated destroy_artifact).",
        mimeType = MARKDOWN_MIME_TYPE,
        metaProvider = ArcaneSmithingSkillMetaProvider.class
    )
    public String getArcaneSmithingSkill() {
        return readClasspathText("skills/arcane-smithing/SKILL.md");
    }

    @McpResource(
        uri = MATERIALS_URI,
        name = "arcane-smithing/references/materials.md",
        description = "Reference table of canonical Forge materials, rarity, and crafting guidance for the arcane-smithing skill.",
        mimeType = MARKDOWN_MIME_TYPE
    )
    public String getMaterialsReference() {
        return readClasspathText("skills/arcane-smithing/references/materials.md");
    }

    private static String readClasspathText(String path) {
        try {
            return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load MCP skill resource: " + path, e);
        }
    }

    public static final class ArcaneSmithingSkillMetaProvider implements MetaProvider {
        @Override
        public Map<String, Object> getMeta() {
            return Map.of(
                "skill", Map.of(
                    "name", "arcane-smithing",
                    "entrypoint", SKILL_URI,
                    "references", List.of(MATERIALS_URI)
                )
            );
        }
    }
}
