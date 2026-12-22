# The Tool Forge — Spring AI MCP Demo Server & Workshop Answer Key

A local **Model Context Protocol (MCP)** reference server and workshop answer key built with **Spring Boot 4.2** and **Spring AI 2.1** (`spring-ai-starter-mcp-server-webmvc`), exposing standard MCP tools with safety annotations, progressive **Workshop Labs** (`labs/`), an interactive **D20 Dice Roller MCP App** (SEP-1865), an **`arcane-smithing` Agent Skill** (`skill://` resources + `.agents/skills/`), and a **`dungeon-master` Custom Agent**.

> **Workshop Attendees:** During the session you will create **your own repository** via [Spring Initializr (`start.spring.io`)](https://start.spring.io) and work through the hands-on labs there. Use this repo as your **reference implementation and answer key**—start at **[`labs/README.md`](labs/README.md)**!

Presentation can be found here: [https://joshcastle.github.io/mcp-demo-app/](https://github.com/joshcastle/mcp-demo-app/blob/main/slides/slides.md)

---

## Hands-On Workshop Labs (`labs/`)

During the slides we walk through generic examples (`hello_world`, `greet_user`, `generate_random_number`, `delete_record`). Each lab below gives you the requirements to build the **Tool Forge** equivalent in your own repo, plus a cumulative `solution/` snapshot of the relevant source files so you can peek at the answers:

- **[Lab 1: Welcome to the Forge](labs/lab-01-welcome-to-the-forge/README.md)** — `application.yaml` + `welcome_to_the_forge`
- **[Lab 2: Forge Weapon](labs/lab-02-forge-weapon/README.md)** — `forge_weapon(baseMaterial, enchantmentBonus)`
- **[Lab 3: Roll d20](labs/lab-03-roll-d20/README.md)** — Basic `roll_d20` returning a random `int` (`1`–`20`)
- **[Lab 4: Destroy Artifact](labs/lab-04-destroy-artifact/README.md)** — `destroy_artifact(artifactId)` & spotting the Security Gap
- **[Lab 5: MCP Safety Annotations](labs/lab-05-mcp-annotations/README.md)** — Adding `@McpTool.McpAnnotations` to all 4 tools

---

## MCP Demo Application Breakdown

### 1. MCP Server Configuration
- **File:** `src/main/resources/application.yaml`
- Exposes a **Stateless Streamable HTTP** MCP endpoint at `http://127.0.0.1:8080/mcp` (`spring.ai.mcp.server.protocol: STATELESS`).
  - *Why `STATELESS`?* With Spring WebMVC + Tomcat, `STREAMABLE` holds open `GET /mcp` SSE streams without flushing headers until an event or keep-alive is written, which can cause clients to hang in a "starting" state. `STATELESS` responds cleanly with `405 Method Not Allowed` to `GET /mcp` (per the MCP Streamable HTTP spec) so clients connect immediately over `POST /mcp`.
- Enables both **Tools** and **Resources** (`capabilities.resource: true`, `capabilities.prompt: false`) so clients can fetch `ui://` MCP App and `skill://` MCP Skill resources.

### 2. Arsenal Tools (`ArsenalTools.java`)
- **File:** `src/main/java/com/codemash/workshop/mcp/demo_server/tools/ArsenalTools.java`
- Demonstrates the progression of MCP tool safety annotations (`@McpTool.McpAnnotations`):

| Tool | Parameters | `readOnlyHint` | `destructiveHint` | `openWorldHint` | Description |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `welcome_to_the_forge` | *(none)* | `true` | `false` | `false` | Returns a welcome message for getting started with the Forge. |
| `forge_weapon` | `baseMaterial` (`string`), `enchantmentBonus` (`int`, 0–3) | `false` | `false` | `false` | Forges a weapon with the given material and enchantment bonus. |
| `destroy_artifact` | `artifactId` (`string`) | `false` | `true` | `false` | Permanently destroys an artifact from the vault (marked destructive). |

### 3. D20 Dice Roller MCP App (`DiceAppTools.java` + `ui/`)
- **Server file:** `src/main/java/com/codemash/workshop/mcp/demo_server/tools/DiceAppTools.java`
- **Bundled UI resource:** `src/main/resources/static/d20-app.html`
- **Frontend sources:** `ui/` (`ui/src/main.ts`, `ui/index.html`, `ui/build.mjs`, `ui/package.json`)

Components:
- **`roll_d20` tool (`@McpTool`):**
  - Rolls a random integer from `1` to `20`.
  - Returns a `CallToolResult` containing both human-readable text `content` (`"Rolled a d20: ..."`) and machine-readable `structuredContent` (`{ "roll": <1-20>, "sides": 20, "critical": "success" | "fail" | "none" }`).
  - Attaches `_meta.ui.resourceUri = "ui://dice/d20.html"` (and legacy `"ui/resourceUri"`) via `D20ToolMetaProvider` so MCP Apps-capable hosts render the interactive UI inline.
- **`ui://dice/d20.html` resource (`@McpResource`):**
  - Served with MIME type `text/html;profile=mcp-app` and `_meta.ui.prefersBorder = false`.
- **Self-contained UI (`ui/`):**
  - Built with `@modelcontextprotocol/ext-apps` (`App`, `applyDocumentTheme`, `applyHostStyleVariables`) and bundled via `esbuild` into a single CSP-safe HTML document (`src/main/resources/static/d20-app.html`).
  - Displays an animated SVG d20 with Natural 20 / Natural 1 badges, recent roll history, host light/dark theme syncing, and a **Roll d20** button that calls `roll_d20` back on the server via `app.callServerTool`.

### 4. `arcane-smithing` Skill (`ForgeSkillResources.java` + `.agents/skills/`)
- **Workspace skill:** `.agents/skills/arcane-smithing/SKILL.md` and `.agents/skills/arcane-smithing/references/materials.md`
- **MCP `skill://` resources:** `src/main/java/com/codemash/workshop/mcp/demo_server/tools/ForgeSkillResources.java` (backed by `src/main/resources/skills/arcane-smithing/`)
- Defines a 4-step **Arcane Smithing Ritual** loaded via progressive disclosure:
  1. Greets new sessions with `welcome_to_the_forge`.
  2. Selects a base material using `references/materials.md` (`iron`, `steel`, `mithril`, `adamantine`, `obsidian`).
  3. Requires a `roll_d20` smithing check to determine the allowed `enchantmentBonus` (`0–3`) or trigger a Natural 1 meltdown.
  4. Forges the weapon via `forge_weapon` and enforces explicit user confirmation before `destroy_artifact`.
- Exposed over MCP at `skill://arcane-smithing/SKILL.md` and `skill://arcane-smithing/references/materials.md` (`text/markdown`) to demonstrate protocol-native skills alongside `ui://` MCP Apps.

### 5. `dungeon-master` Custom Agent (`.agents/agents/dungeon-master.md`)
- Scoped tabletop Dungeon Master persona that runs brisk interactive encounters grounded in the Tool Forge MCP tools (`welcome_to_the_forge`, `roll_d20`, `forge_weapon`, `destroy_artifact`), delegates crafting requests to the `arcane-smithing` skill, and gates destructive actions behind explicit confirmation.

### 6. End-to-End Integration Tests
- **File:** `src/test/java/com/codemash/workshop/mcp/demo_server/DemoServerApplicationTests.java`
- Starts the Spring Boot server on a random port and verifies real JSON-RPC calls over HTTP (`initialize`, `tools/list`, `resources/list`, `resources/read` for both `ui://dice/d20.html` and `skill://arcane-smithing/*`, and `tools/call` for `roll_d20`).

### 7. Instructor Runbook
- **File:** `instructor-resources/instructor-notes.md`
- Full 4-hour workshop runbook including an instructor-led **MCP Apps walkthrough** and an **Advanced / Bonus** guide for bundling the MCP server, MCP App, `arcane-smithing` skill, `dungeon-master` agent, and rules into a single Antigravity plugin.

### 8. Workshop Slide Deck (`slides/`)
- **Files:** `slides/slides.md`, `slides/styles/index.css`, `slides/global-bottom.vue`, `slides/package.json`
- A 34-slide **Slidev** presentation covering MCP fundamentals, generic tool walkthroughs, the 5 Forge labs, security governance, agent steering, and MCP Apps — complete with Mermaid diagrams, Shiki Magic Move code walkthroughs, and presenter notes.

---

## Prerequisites

> **Attending the workshop?** See the full **[Attendee Prerequisites & Setup Guide](PREREQUISITES.md)** for installation links, verification commands, and pre-class dependency caching steps.

- **Java 21+** (project targets Java 21)
- **Node.js 20+ & npm** *(required for MCP Inspector and rebuilding the `ui/` MCP App frontend)*
- **Node.js 22.22+ & npm** *(for running, building, or exporting the `slides/` Slidev deck)*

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

### 2. VS Code

You can add the server at the workspace level or user level:

- **Workspace config:** Create `.vscode/mcp.json` in your repository root:

  ```json
  {
    "servers": {
      "the-tool-forge": {
        "type": "http",
        "url": "http://127.0.0.1:8080/mcp"
      }
    }
  }
  ```

- **Or via the Command Palette (`Ctrl+Shift+P` / `Cmd+Shift+P`):**
  1. Run **MCP: Add Server...**
  2. Choose **HTTP (HTTP or Server-Sent Events)**.
  3. Enter `http://127.0.0.1:8080/mcp` and give it a server name (e.g., `the-tool-forge`).
  4. Choose **Workspace Settings** or **User Settings**.

Use **MCP: List Servers** from the Command Palette to start, stop, restart, or inspect discovered tools and logs.

### 3. Antigravity

Add the server to your global Antigravity MCP configuration file:
- **macOS / Linux:** `~/.gemini/config/mcp_config.json`
- **Windows:** `C:\Users\<username>\.gemini\config\mcp_config.json`
- *(You can also open this file from the UI via **Customizations / MCP Servers** → **View raw config**.)*

```json
{
  "mcpServers": {
    "my-local-mcp": {
      "url": "http://127.0.0.1:8080/mcp"
    }
  }
}
```

Then:
1. Open the **Customizations** tab in Antigravity and restart/refresh `my-local-mcp`.
2. Verify all 4 tools (`welcome_to_the_forge`, `forge_weapon`, `destroy_artifact`, `roll_d20`) appear.
3. Opening this repository as your workspace automatically discovers the `arcane-smithing` skill (`.agents/skills/arcane-smithing/`) and `dungeon-master` custom agent (`.agents/agents/dungeon-master.md`).
4. Try prompts such as:
   - **"Roll a d20"** — runs `roll_d20` and renders the interactive **D20 Dice Roller** MCP App inline.
   - **"Forge me a mithril sword for a dragon fight"** — activates the `arcane-smithing` skill (rolling a d20 first to determine the enchantment bonus, then calling `forge_weapon`).
   - **"Have the dungeon-master run a quick encounter at The Tool Forge"** — delegates to the `dungeon-master` custom agent.

---
