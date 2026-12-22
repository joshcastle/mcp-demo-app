# The Tool Forge — Agent Instructions

## Tool Usage Policy
- Whenever the user asks to create, upgrade, or destroy equipment, you MUST invoke the Tool Forge MCP tools rather than generating text descriptions.
- Never invent or estimate d20 rolls in prose; always invoke `roll_d20`.
- Before calling `destroy_artifact`, state the exact `artifactId`, explain that destruction is permanent, and wait for explicit user confirmation.
