# Lab 2: Forge Weapon (`forge_weapon`)

**Module:** 2 — Forging a Spring AI MCP Server  
**Goal:** Add a parameterized `@McpTool` using `@McpToolParam` and see how Spring AI reflects Java types and parameter descriptions into an MCP JSON Schema.

---

## Scenario

Now that adventurers can enter the Forge, it's time to fire up the anvil! You will add a tool that accepts a base material (such as `steel`, `mithril`, or `adamantine`) and an enchantment bonus (`0` to `3`) to forge a custom weapon for the arsenal.

---

## Requirements

Open **`src/main/java/<your-base-package>/tools/ArsenalTools.java`** *(e.g., `src/main/java/com/codemash/workshop/mcp/demo_server/tools/ArsenalTools.java`)* and add a new `@McpTool` method alongside `welcome_to_the_forge`:

- **Tool Name:** `forge_weapon`
- **Description:** A clear description explaining that this tool forges a new weapon for the arsenal.
- **Parameters** *(annotated with `@McpToolParam`)*:
  1. `baseMaterial` (`String`)
     - `description`: `"Base material"` (or similar clear guidance)
     - `required`: `true`
  2. `enchantmentBonus` (`int`)
     - `description`: `"Enchantment bonus from 0 to 3"`
     - `required`: `true`
- **Return Type:** `String`
- **Behavior:** Return a formatted confirmation string including both inputs, for example:
  `"Weapon forged with mithril and enchantment bonus 2"`

---

## Verify in MCP Inspector

1. Restart your Spring Boot server (`./mvnw spring-boot:run` or `.\mvnw.cmd spring-boot:run`).
2. Reconnect MCP Inspector (`http://127.0.0.1:8080/mcp`) and click **List Tools**.
3. Confirm both `welcome_to_the_forge` and `forge_weapon` are listed.
4. Select `forge_weapon` and inspect its auto-generated **JSON Schema**:
   - `baseMaterial` should appear as type `string` in `required`.
   - `enchantmentBonus` should appear as type `integer` in `required`.
   - Both parameter descriptions from `@McpToolParam` should appear in the schema — this is the exact metadata an LLM reads when deciding what arguments to pass!
5. Invoke `forge_weapon` with `baseMaterial = "mithril"` and `enchantmentBonus = 2` and verify the output.

---

## Need a Hint?

Peek at the cumulative solution snapshot for this lab:
- [`solution/ArsenalTools.java`](solution/ArsenalTools.java) → `src/main/java/<your-base-package>/tools/ArsenalTools.java`

---

**Previous:** [← Lab 1: Welcome to the Forge](../lab-01-welcome-to-the-forge/README.md) | **Next:** [Lab 3: Roll d20 (`roll_d20`) →](../lab-03-roll-d20/README.md)
