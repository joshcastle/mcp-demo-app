# Workshop Labs — The Tool Forge

Welcome to the hands-on labs for **Forge Your Own AI Arsenal**!

During the presentation, we walk through generic examples (`hello_world`, `greet_user`, `generate_random_number`, and `delete_record`). In these labs, you will apply those same concepts in **your own Spring Boot project** (created via [Spring Initializr](https://start.spring.io) — or copied from the offline [`starter/`](../starter/) fallback if conference Wi-Fi is spotty) to build **The Tool Forge** MCP server piece by piece.

> **How to use this repository:** Treat `mcp-demo-app` as your **reference guide and answer key**. Each lab folder below contains a requirements checklist (`README.md`) and a `solution/` snapshot showing the relevant Java/config files at the end of that lab so you can peek whenever you get stuck.

---

## Lab Progression

| Lab | Module | Tool / Topic | What You Will Build |
| :--- | :---: | :--- | :--- |
| **[Lab 1: Welcome to the Forge](lab-01-welcome-to-the-forge/README.md)** | Module 2 | `welcome_to_the_forge` | Configure Streamable HTTP (`application.yaml`) and build your first zero-parameter `@McpTool`. |
| **[Lab 2: Forge Weapon](lab-02-forge-weapon/README.md)** | Module 2 | `forge_weapon` | Add a parameterized `@McpTool` using `@McpToolParam` and inspect the generated JSON Schema. |
| **[Lab 3: Roll d20](lab-03-roll-d20/README.md)** | Module 2 | `roll_d20` | Create a basic dice-rolling tool returning a random integer from `1` to `20` *(foundation for Lab 6's interactive MCP App)*. |
| **[Lab 4: Destroy Artifact](lab-04-destroy-artifact/README.md)** | Module 2 | `destroy_artifact` | Add an irreversible vault deletion tool *(without safety annotations yet)* and observe the **Security Gap** in MCP Inspector. |
| **[Lab 5: MCP Safety Annotations](lab-05-mcp-annotations/README.md)** | Module 3 | `@McpAnnotations` | Classify all 4 Tool Forge tools with behavioral risk hints (`readOnlyHint`, `destructiveHint`, `openWorldHint`, `idempotentHint`). |
| **[Lab 6: Interactive D20 MCP App](lab-06-d20-mcp-app/README.md)** | Module 4 | MCP Apps (`ui://`) | Iteratively upgrade `roll_d20` into a visual, animated D20 MCP App (`capabilities.resource`, dual output, `@McpResource`, and `_meta.ui`). |
| **[Lab 7: Instructions, Skills & Custom Agents](lab-07-instructions-skills-agents/README.md)** | Module 5 | Agent Steering | Connect your server to an AI host, then copy-paste & tweak `AGENTS.md`, the `arcane-smithing` Skill, and the `dungeon-master` Custom Agent. |

---

## Scope of Lab Snapshots

Labs 1–6 each include a cumulative `solution/` snapshot containing only the relevant source files up to that point in the workshop. Place them at these relative paths inside your own Spring Boot project (substituting `<your-base-package>` with the Group + Artifact package you chose on Spring Initializr, e.g., `com/codemash/workshop/mcp/demo_server`):

> **Copying from `solution/`?** If you chose a custom Group/Artifact on Spring Initializr, **keep your own `package ...;` line at line 1** when pasting from `solution/`—otherwise Spring Boot component scanning will not discover your `@Service` tools! *(Using [`starter/`](../starter/) or Group `com.codemash.workshop.mcp` / Artifact `demo_server` matches the snapshots verbatim.)*

- `src/main/resources/application.yaml`
- `src/main/resources/static/d20-app.html` *(Lab 6)*
- `src/main/java/<your-base-package>/tools/ArsenalTools.java`
- `src/main/java/<your-base-package>/tools/DiceTools.java`

Lab 7 includes copy-paste `starter/` templates (`AGENTS.md`, `.agents/skills/arcane-smithing/`, and `.agents/agents/dungeon-master.md`) designed for you to drop into your repository root and tweak!

