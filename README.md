# The Tool Forge — Spring AI MCP Demo Server & Workshop Answer Key

A local **Model Context Protocol (MCP)** reference server and workshop answer key built with **Spring Boot 4.2** and **Spring AI 2.1** (`spring-ai-starter-mcp-server-webmvc`), exposing standard MCP tools with safety annotations, progressive **Workshop Labs** (`labs/`), an interactive **D20 Dice Roller MCP App** (SEP-1865), an **`arcane-smithing` Agent Skill** (`skill://` resources + `.agents/skills/`), and a **`dungeon-master` Custom Agent**.

> **Workshop Attendees:** During the session you will create **your own repository** via [Spring Initializr (`start.spring.io`)](https://start.spring.io) *(or copy the offline [`starter/`](starter/) project if conference Wi-Fi is spotty)* and work through the hands-on labs there. Use this repo as your **reference implementation and answer key**—start at **[`labs/README.md`](labs/README.md)**!

Presentation can be found here: [https://joshcastle.github.io/mcp-demo-app/](https://joshcastle.github.io/mcp-demo-app/) *(Markdown source: [`slides/slides.md`](slides/slides.md))*

---

## Prerequisites

> **Attending the workshop?** See the full **[Attendee Prerequisites & Setup Guide](PREREQUISITES.md)** for installation links, verification commands, and pre-class dependency caching steps.

- **Java 25+ (current LTS)** (project targets Java 25)
- **Node.js 20+ (22 LTS recommended) & npm** *(required for MCP Inspector, rebuilding `ui/`, or running `slides/`)*

---

## Hands-On Workshop Labs (`labs/`)

During the slides we walk through generic examples (`hello_world`, `greet_user`, `generate_random_number`, `delete_record`). Each lab below gives you the requirements to build the **Tool Forge** equivalent in your own repo, plus a cumulative `solution/` snapshot of the relevant source files so you can peek at the answers:

- **[Lab 1: Welcome to the Forge](labs/lab-01-welcome-to-the-forge/README.md)** — `application.yaml` + `welcome_to_the_forge`
- **[Lab 2: Forge Weapon](labs/lab-02-forge-weapon/README.md)** — `forge_weapon(baseMaterial, enchantmentBonus)`
- **[Lab 3: Roll d20](labs/lab-03-roll-d20/README.md)** — Basic `roll_d20` returning a random `int` (`1`–`20`)
- **[Lab 4: Destroy Artifact](labs/lab-04-destroy-artifact/README.md)** — `destroy_artifact(artifactId)` & spotting the Security Gap
- **[Lab 5: MCP Safety Annotations](labs/lab-05-mcp-annotations/README.md)** — Adding `@McpTool.McpAnnotations` to all 4 tools
- **[Lab 6: Interactive D20 MCP App](labs/lab-06-d20-mcp-app/README.md)** — Iteratively upgrading `roll_d20` into a visual `ui://` MCP App (SEP-1865)
- **[Lab 7: Instructions, Skills & Custom Agents](labs/lab-07-instructions-skills-agents/README.md)** — Copy-paste & tweak `AGENTS.md`, `arcane-smithing` Skill, and `dungeon-master` Custom Agent


---

## Running & Testing the Server

Start the MCP server locally (listens on `http://127.0.0.1:8080/mcp`):

```bash
# macOS / Linux
./mvnw spring-boot:run

# Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run
```

Run the integration test suite:

```bash
# macOS / Linux
./mvnw test

# Windows (PowerShell / CMD)
.\mvnw.cmd test
```

### Rebuilding the D20 MCP App UI (optional)

If you modify `ui/src/main.ts` or `ui/index.html`, rebuild the single-file bundle (`src/main/resources/static/d20-app.html`) before restarting Spring Boot:

```bash
# Install dependencies once
npm --prefix ui install

# Bundle into src/main/resources/static/d20-app.html
node ui/build.mjs
```

---

## Connecting MCP Clients

Make sure the Spring Boot server is running first (`http://127.0.0.1:8080/mcp`).

### 1. MCP Inspector

Launch the official [MCP Inspector](https://github.com/modelcontextprotocol/inspector):

```bash
npx @modelcontextprotocol/inspector
```

In the Inspector web UI:
1. Set **Transport Type** to **Streamable HTTP**.
2. Set **URL** to `http://127.0.0.1:8080/mcp`.
3. Click **Connect**.
4. Use the **Tools** tab to inspect schemas/annotations and run `welcome_to_the_forge`, `forge_weapon`, `destroy_artifact`, or `roll_d20`, and the **Resources** tab to inspect `ui://dice/d20.html`, `skill://arcane-smithing/SKILL.md`, and `skill://arcane-smithing/references/materials.md`.

### 2. AI Hosts (VS Code Copilot, Claude Code, Antigravity, etc.)

See **[Lab 7: Instructions, Skills & Custom Agents (`Step 0`)](labs/lab-07-instructions-skills-agents/README.md#step-0-connect-your-mcp-server--run-the-baseline-test)** for step-by-step MCP server configuration (including workspace-root `.mcp.json` for **VS Code Copilot** and **Claude Code**, Antigravity's `mcp_config.json`, and Claude Desktop's `mcp-remote` bridge) plus host-specific file paths for instructions, skills, and custom agents.

Once your host is connected to `http://127.0.0.1:8080/mcp` with this repository open, try prompts such as:
- **"Roll a d20"** — runs `roll_d20` and renders the interactive **D20 Dice Roller** MCP App inline *(or degrades cleanly to text in non-UI hosts)*.
- **"Forge me a mithril sword for a dragon fight"** — activates the `arcane-smithing` skill (rolling a d20 first to determine the enchantment bonus, then calling `forge_weapon`).
- **"Have the dungeon-master run a quick encounter at The Tool Forge"** — delegates to the `dungeon-master` custom agent.

---
