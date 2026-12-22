# Lab 3: Roll d20 (`roll_d20`)

**Module:** 2 — Forging a Spring AI MCP Server  
**Goal:** Build a basic dice-rolling MCP tool that returns a real random integer between `1` and `20`.

---

## Scenario

LLMs are notoriously bad at true randomness—if you ask a model to "roll a d20" in plain text, it often picks favorite numbers like `14` or `17` instead of rolling fairly. By exposing `roll_d20` as an MCP tool, we let Java generate a real random roll deterministically on the server.

> **Looking Ahead:** For now, `roll_d20` is just a plain MCP tool returning the rolled integer (`1`–`20`). Later in **Module 4 ([Lab 6](../lab-06-d20-mcp-app/README.md))**, you will iteratively upgrade this exact tool into an interactive **MCP App** with an animated inline D20 UI!

---

## Requirements

Create a new Spring `@Service` class at:
- **`src/main/java/<your-base-package>/tools/DiceTools.java`** *(e.g., `src/main/java/com/codemash/workshop/mcp/demo_server/tools/DiceTools.java`)*

*(Keeping dice tools in a separate class makes it cleaner to upgrade `roll_d20` with an interactive UI later, though placing the method in `src/main/java/<your-base-package>/tools/ArsenalTools.java` also works.)*

Add a `@McpTool` method:

- **Tool Name:** `roll_d20`
- **Description:** A clear description stating that this tool rolls a 20-sided die (`d20`) and returns a random integer from `1` to `20`.
- **Parameters:** None (`()`)
- **Return Type:** `int`
- **Behavior:** Return a random integer between `1` and `20` **inclusive** (for example, using `ThreadLocalRandom.current().nextInt(1, 21)`).

> **Watch the bounds!** `nextInt(origin, bound)` is *inclusive* on `origin` (`1`) and *exclusive* on `bound` (`21`).

---

## Verify in MCP Inspector

1. Restart your Spring Boot server (`./mvnw spring-boot:run` or `.\mvnw.cmd spring-boot:run`).
2. Reconnect MCP Inspector (`http://127.0.0.1:8080/mcp`) and click **List Tools**.
3. Confirm **3 tools** are now discovered across your `@Service` beans:
   - `welcome_to_the_forge`
   - `forge_weapon`
   - `roll_d20`
4. Run `roll_d20` several times in a row and confirm:
   - It returns values between `1` and `20`.
   - Repeated calls return different random results *(remember this non-idempotent behavior—it will matter in Lab 5!)*.

---

## Need a Hint?

Peek at the cumulative solution snapshot for this lab:
- [`solution/ArsenalTools.java`](solution/ArsenalTools.java) → `src/main/java/<your-base-package>/tools/ArsenalTools.java`
- [`solution/DiceTools.java`](solution/DiceTools.java) → `src/main/java/<your-base-package>/tools/DiceTools.java`

---

**Previous:** [← Lab 2: Forge Weapon](../lab-02-forge-weapon/README.md) | **Next:** [Lab 4: Destroy Artifact (`destroy_artifact`) →](../lab-04-destroy-artifact/README.md)
