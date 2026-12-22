# Lab 4: Destroy Artifact (`destroy_artifact`) & The Security Gap

**Module:** 2 — Forging a Spring AI MCP Server  
**Goal:** Add an irreversible destructive tool to the Forge *(intentionally without safety annotations yet)* and inspect the **Security Gap** in the raw JSON-RPC schema.

---

## Scenario

Sometimes a cursed relic or botched weapon must be permanently removed from the vault. In this lab, you will add `destroy_artifact` to `ArsenalTools.java`—and then examine how an MCP Host sees it over the wire compared to your harmless tools.

---

## Requirements

Open **`src/main/java/<your-base-package>/tools/ArsenalTools.java`** *(e.g., `src/main/java/com/codemash/workshop/mcp/demo_server/tools/ArsenalTools.java`)* and add a new `@McpTool` method *(do **not** add `@McpAnnotations` yet—we will tackle that in Lab 5)*:

- **Tool Name:** `destroy_artifact`
- **Description:** Clearly explain that this tool permanently destroys an artifact from the vault and cannot be undone.
- **Parameters** *(annotated with `@McpToolParam`)*:
  1. `artifactId` (`String`)
     - `description`: `"Artifact ID to destroy"`
     - `required`: `true`
- **Return Type:** `String`
- **Behavior:** Validate that `artifactId` is not blank (returning a helpful error message if empty), and otherwise return a confirmation string including the destroyed ID, for example:
  `"Artifact with ID CURSED-01 has been destroyed."`

---

## Verify in MCP Inspector & Spot the Security Gap

1. Restart your Spring Boot server (`./mvnw spring-boot:run` or `.\mvnw.cmd spring-boot:run`).
2. Reconnect MCP Inspector (`http://127.0.0.1:8080/mcp`) and click **List Tools**.
3. Confirm all **4 tools** appear:
   - `welcome_to_the_forge`
   - `forge_weapon`
   - `roll_d20`
   - `destroy_artifact`
4. Invoke `destroy_artifact` with `artifactId = "CURSED-01"` to verify it executes.
5. **Inspect the Raw `tools/list` JSON-RPC Response:**
   Compare the JSON object returned for `destroy_artifact` with `welcome_to_the_forge`.
   - **Reflection Question:** Aside from English prose in `description`, is there *any* structured metadata telling an MCP Host (VS Code, Antigravity, Claude Desktop, etc.) that `destroy_artifact` is dangerous and should prompt for confirmation, while `welcome_to_the_forge` is harmless?
   - Hold onto that thought—we will close this metadata gap in **Module 3 (Lab 5)**!

---

## Need a Hint?

Peek at the cumulative solution snapshot for this lab:
- [`solution/ArsenalTools.java`](solution/ArsenalTools.java) → `src/main/java/<your-base-package>/tools/ArsenalTools.java`
- [`solution/DiceTools.java`](solution/DiceTools.java) → `src/main/java/<your-base-package>/tools/DiceTools.java`

---

**Previous:** [← Lab 3: Roll d20](../lab-03-roll-d20/README.md) | **Next:** [Lab 5: MCP Safety Annotations (`@McpAnnotations`) →](../lab-05-mcp-annotations/README.md)
