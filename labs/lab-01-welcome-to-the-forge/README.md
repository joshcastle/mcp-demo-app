# Lab 1: Welcome to the Forge (`welcome_to_the_forge`)

**Module:** 2 — Forging a Spring AI MCP Server  
**Goal:** Configure your Spring Boot project as a Streamable HTTP MCP server and implement your first zero-parameter `@McpTool`.

---

## Scenario

Every adventurer entering **The Tool Forge** needs a proper greeting from the Forge Master. Before crafting weapons or rolling dice, let's bring the server online and expose a simple welcome tool that any MCP client can discover and invoke.

---

## Prerequisites

Make sure you have already generated your Spring Boot project from [start.spring.io](https://start.spring.io) with these explicit selections *(Spring Initializr remembers your last-used settings, so double-check each one)*:
- **Project:** Maven | **Language:** Java | **Spring Boot:** 4.2.0 *(or current 4.2.x)*
- **Packaging:** Jar | **Configuration:** YAML | **Java:** 25 *(current LTS)*
- **Recommended Metadata:** Group `com.codemash.workshop.mcp`, Artifact `demo_server` *(matches the `solution/` package verbatim)*
- **Dependencies:** `Spring Web` and `Model Context Protocol Server` (`spring-ai-starter-mcp-server-webmvc`)

> **Offline / Spotty Wi-Fi Fallback:** You can skip `start.spring.io` and copy [`starter/`](../../starter/) into your own folder (e.g., `cp -r starter ../my-tool-forge`)—it already has the exact pre-cached dependencies and `application.yaml` ready to go!

---

## Requirements

### 1. Configure the MCP Server (`src/main/resources/application.yaml`)
Edit `src/main/resources/application.yaml` *(if you accidentally left **Configuration** set to `Properties` on Spring Initializr, delete `application.properties` and create `application.yaml` instead)* with:
- Server name: `the_tool_forge`
- Server version: `1.0.0`
- Protocol: `STATELESS` *(each HTTP `POST` is self-contained with no sticky SSE session—avoiding Tomcat hangs and making local dev and scaling simple)*
- Capabilities: explicitly disable unused primitives (`prompt: false`, `resource: false`) so your server only advertises **Tools**.

### 2. Create `ArsenalTools` and the `welcome_to_the_forge` Tool
Create a Spring `@Service` class at:
- **`src/main/java/<your-base-package>/tools/ArsenalTools.java`** *(for example: `src/main/java/com/codemash/workshop/mcp/demo_server/tools/ArsenalTools.java`)*

*(Make sure `tools` is a subpackage under the package containing your `@SpringBootApplication` class so Spring component scanning discovers it automatically.)*

Add a method annotated with `@McpTool`:
- **Tool Name:** `welcome_to_the_forge`
- **Description:** A clear, human- and LLM-readable description explaining that this tool welcomes the user to the Forge and helps them get started.
- **Parameters:** None (`()`)
- **Return Type:** `String`
- **Behavior:** Return a welcoming message such as:
  `"Welcome to the Forge! This tool will help you get started with your forging journey."`

---

## Verify in MCP Inspector

1. Start your Spring Boot application:
   ```bash
   # macOS / Linux
   ./mvnw spring-boot:run

   # Windows (PowerShell)
   .\mvnw.cmd spring-boot:run
   ```
2. Launch MCP Inspector in a second terminal:
   ```bash
   npx @modelcontextprotocol/inspector
   ```
3. Open the **exact `http://localhost:6274/...` URL printed in your terminal** *(including any `MCP_PROXY_AUTH_TOKEN` query parameter)* if it doesn't auto open, and in the Inspector UI:
   - Set **Transport Type** to **Streamable HTTP**.
   - Set **URL** to `http://127.0.0.1:8080/mcp`.
   - Click **Connect** (radio button slider in top right of MCP server card).
4. Confirm the following:
   - In the JSON-RPC history, `initialize` shows `tools` enabled and does **not** advertise `prompts` or `resources`.
   - Under the **Tools** tab, click **List Tools** and verify `welcome_to_the_forge` appears with an empty input schema.
   - Click **Run Tool** and confirm your welcome message is returned.

---

## Need a Hint?

Peek at the cumulative solution snapshot for this lab:
- [`solution/application.yaml`](solution/application.yaml) → `src/main/resources/application.yaml`
- [`solution/ArsenalTools.java`](solution/ArsenalTools.java) → `src/main/java/<your-base-package>/tools/ArsenalTools.java`

---

**Next:** [Lab 2: Forge Weapon (`forge_weapon`) →](../lab-02-forge-weapon/README.md)
