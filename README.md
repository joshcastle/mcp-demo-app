# The Tool Forge — Spring AI MCP Demo Server

A local **Model Context Protocol (MCP)** demo server built with **Spring Boot 4.2** and **Spring AI 2.1** (`spring-ai-starter-mcp-server-webmvc`), exposing standard MCP tools with safety annotations, an interactive **D20 Dice Roller MCP App** (SEP-1865), an **`arcane-smithing` Agent Skill** (`skill://` resources + `.agents/skills/`), and a **`dungeon-master` Custom Agent**.

---

## What Has Been Added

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
- A 31-slide **Slidev** presentation covering MCP fundamentals and every module in `instructor-resources/instructor-notes.md`, complete with Mermaid architecture/sequence diagrams, Shiki Magic Move code walkthroughs, and presenter notes.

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

## Workshop Slides (Slidev): Run, Generate & Host on GitHub Pages

The workshop presentation lives in [`slides/`](slides/) (`slides/slides.md`). *(On Windows PowerShell where script execution policies block `npm.ps1`, use `npm.cmd` in place of `npm`.)*

### 1. Run Locally (Interactive Dev Server)

```bash
# Install dependencies (first time)
npm --prefix slides install

# Start the live Slidev server and open the browser (default: http://localhost:3030)
npm --prefix slides run dev

# Or start without auto-opening a browser tab
npm --prefix slides run serve
```

Useful local URLs while running:
- **Slide Show:** `http://localhost:3030/`
- **Presenter Mode** *(shows instructor notes & timer)*: `http://localhost:3030/presenter/` (or press `P`)
- **Slide Overview:** `http://localhost:3030/overview/` (or press `O`)
- **Browser Exporter:** `http://localhost:3030/export/`

### 2. Generate Static Site & Export Artifacts

Build the production Single-Page App (SPA) into `slides/dist/`:

```bash
# Standard static build (outputs slides/dist/)
npm --prefix slides run build

# Build for a GitHub Pages project subpath (e.g., /mcp-demo-app/)
npm --prefix slides run build -- --base /mcp-demo-app/

# Build and preview the generated SPA locally
npm --prefix slides run build -- --serve
```

Export static copies for sharing or offline fallback:

```bash
# Single self-contained interactive HTML file (no Playwright required)
npm --prefix slides run export -- --format html --output forge-mcp-slides.html

# PDF or PowerPoint exports (requires playwright-chromium once: npm --prefix slides install -D playwright-chromium)
npm --prefix slides run export                                  # PDF (slides/slides-export.pdf)
npm --prefix slides run export -- --with-clicks                 # PDF with each click step
npm --prefix slides run export -- --format pptx                 # Image-based PowerPoint
npm --prefix slides run export -- --format pptx-editable        # Editable PowerPoint shapes
```

### 3. Host on GitHub Pages

Because Slidev builds to a static SPA (including a `404.html` fallback for slide deep links), you can publish the deck automatically from `main` using **GitHub Actions**:

1. In your GitHub repository, go to **Settings → Pages**.
2. Under **Build and deployment → Source**, choose **GitHub Actions**.
3. Create `.github/workflows/deploy-slides.yml`:

```yaml
name: Deploy Slidev Presentation

on:
  push:
    branches: [main]
    paths:
      - 'slides/**'
      - '.github/workflows/deploy-slides.yml'
  workflow_dispatch:

permissions:
  contents: read
  pages: write
  id-token: write

concurrency:
  group: pages
  cancel-in-progress: true

jobs:
  build:
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: slides
    steps:
      - uses: actions/checkout@v4

      - uses: actions/setup-node@v4
        with:
          node-version: '22'
          cache: 'npm'
          cache-dependency-path: slides/package-lock.json

      - name: Install dependencies
        run: npm ci

      - name: Build Slidev SPA
        run: npm run build -- --base /${{ github.event.repository.name }}/

      - uses: actions/configure-pages@v5

      - uses: actions/upload-pages-artifact@v3
        with:
          path: slides/dist

  deploy:
    environment:
      name: github-pages
      url: ${{ steps.deployment.outputs.page_url }}
    runs-on: ubuntu-latest
    needs: build
    steps:
      - name: Deploy to GitHub Pages
        id: deployment
        uses: actions/deploy-pages@v4
```

4. Push to `main` (or trigger **Deploy Slidev Presentation** manually from the **Actions** tab). Your deck will be published at:
   ```text
   https://<github-username>.github.io/<repo-name>/
   ```
   *(For a custom domain or `<username>.github.io` user/org site hosted at root `/`, omit `-- --base /${{ github.event.repository.name }}/`.)*
