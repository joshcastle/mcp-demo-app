# Lab 5: Signaling Tool Risk with `@McpAnnotations`

**Module:** 3 — Security Wards, Metadata & Governance  
**Goal:** Add accurate `@McpTool.McpAnnotations` behavioral risk metadata to all 4 Tool Forge tools and verify the `annotations` payload in MCP Inspector.

---

## Scenario

In Lab 4, we saw the **Security Gap**: `destroy_artifact` looked structurally identical to `welcome_to_the_forge` over JSON-RPC. Now that we have walked through MCP Tool Annotations (`readOnlyHint`, `destructiveHint`, `openWorldHint`, `idempotentHint`), it's time to classify every tool in **The Tool Forge** accurately so MCP Hosts can tailor confirmation UX and safety policies.

---

## Requirements

Update every `@McpTool` across:
- **`src/main/java/<your-base-package>/tools/ArsenalTools.java`** *(e.g., `src/main/java/com/codemash/workshop/mcp/demo_server/tools/ArsenalTools.java`)*
- **`src/main/java/<your-base-package>/tools/DiceTools.java`** *(e.g., `src/main/java/com/codemash/workshop/mcp/demo_server/tools/DiceTools.java`)*

Add an `annotations = @McpTool.McpAnnotations(...)` block to each tool.

Before coding, think through each tool and decide the right boolean value for each hint:

| Tool | `readOnlyHint` | `destructiveHint` | `openWorldHint` | `idempotentHint` |
| :--- | :---: | :---: | :---: | :---: |
| `welcome_to_the_forge` | `?` | `?` | `?` | *(optional)* |
| `forge_weapon` | `?` | `?` | `?` | *(optional)* |
| `roll_d20` | `?` | `?` | `?` | `?` |
| `destroy_artifact` | `?` | `?` | `?` | *(discuss!)* |

### Guiding Questions
1. **`welcome_to_the_forge`:** Does it mutate any state or talk to external systems?
2. **`forge_weapon`:** It creates/adds a new weapon (mutates state), but does it *destroy* existing data?
3. **`roll_d20`:** Does rolling a die mutate server state (`readOnlyHint`)? If a client calls it twice, does it return the same deterministic outcome (`idempotentHint`)?
4. **`destroy_artifact`:** It permanently deletes an artifact from the vault. Should `destructiveHint` be `true`? *(Bonus discussion: Should `idempotentHint` be left unset, `true`, or `false` when retrying a delete?)*
5. **`openWorldHint`:** Do any of our 4 local Forge tools reach out to external, unbounded systems (public internet, third-party APIs)?

> **Security Reminder:** Annotations are **advisory and untrusted**—they improve host UX and confirmation prompts, but they *never* replace server-side authorization, validation, or audit logging!

---

## Verify in MCP Inspector

1. Restart your Spring Boot server (`./mvnw spring-boot:run` or `.\mvnw.cmd spring-boot:run`).
2. Reconnect MCP Inspector (`http://127.0.0.1:8080/mcp`) and click **List Tools**.
3. Open the JSON-RPC history pane and inspect the `tools/list` response payload.
4. Confirm that every one of your 4 tools now includes an `"annotations"` object with the exact hints you configured:
   - `welcome_to_the_forge`
   - `forge_weapon`
   - `roll_d20`
   - `destroy_artifact`

---

## Need a Hint or Ready to Check Your Answers?

We will review the full annotations table together on the next slide! You can also peek at the cumulative solution snapshot:
- [`solution/ArsenalTools.java`](solution/ArsenalTools.java) → `src/main/java/<your-base-package>/tools/ArsenalTools.java`
- [`solution/DiceTools.java`](solution/DiceTools.java) → `src/main/java/<your-base-package>/tools/DiceTools.java`

---

**Previous:** [← Lab 4: Destroy Artifact](../lab-04-destroy-artifact/README.md) | **Next:** [Lab 6: Interactive D20 MCP App →](../lab-06-d20-mcp-app/README.md) | **Back to:** [All Labs](../README.md)
