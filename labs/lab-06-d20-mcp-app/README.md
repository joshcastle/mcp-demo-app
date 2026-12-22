# Lab 6: Upgrading `roll_d20` into an Interactive MCP App (SEP-1865)

**Module:** 4 — Interactive MCP Apps  
**Goal:** Evolve your plain `int roll_d20()` tool from Labs 3 & 5 into an interactive **MCP App** that renders a visual, animated D20 roller inline—in **2 fast, verifiable checkpoints** focused on the protocol concepts (no frontend build tooling required!).

---

## Scenario

Right now, your `roll_d20` tool returns a bare integer (`1`–`20`), and the LLM paraphrases it in plain text. **MCP Apps** (SEP-1865) let an MCP server pair a tool with a lightweight, sandboxed HTML UI (`ui://`) rendered right inside the chat host—while still degrading gracefully to plain text in hosts that don't render UIs.

Instead of getting bogged down in frontend bundler setup or Java boilerplate, you will copy a pre-built, single-file `d20-app.html` bundle from this reference repo and wire up the **4 MCP protocol building blocks** across **2 Inspector checkpoints**:

| Checkpoint | Step | Concept | What Changes |
| :---: | :---: | :--- | :--- |
| **A** | **Step 1** | **Capability Negotiation** | Flip `capabilities.resource: true` in `application.yaml` so hosts know your server serves resources. |
| **A** | **Step 2** | **Dual Output (`CallToolResult`)** | Return both `content` (text for the LLM) and `structuredContent` (JSON for the UI). |
| **B** | **Step 3** | **Sandboxed `ui://` Resource** | Drop in `d20-app.html` and expose `ui://dice/d20.html` (`text/html;profile=mcp-app`) via `@McpResource`. |
| **B** | **Step 4** | **Tool ↔ UI Binding (`_meta.ui`)** | Attach a `MetaProvider` (`_meta.ui.resourceUri`) so MCP Hosts know which UI renders when `roll_d20` runs. |

> **Starting Point:** This lab builds directly on **Lab 5** (`src/main/resources/application.yaml`, `ArsenalTools.java`, and `DiceTools.java`). Keep your class named `DiceTools.java` so you evolve `roll_d20` in place without registering a duplicate tool. *(In the main reference server under `src/`, this finished class is named `DiceAppTools.java`.)*

---

## Step 1: Advertise the `resources` Capability

### Concept
Remember **Least Capabilities** from Lab 1? We explicitly set `capabilities.resource: false` because our server only exposed tools. Because an MCP App delivers its HTML bundle through MCP's **Resources** primitive (`resources/read`), the host will never look for UI resources unless the server advertises the `resources` capability during the `initialize` handshake.

### Edit `src/main/resources/application.yaml`
Flip `resource` from `false` to `true`:

```yaml
spring:
  application:
    name: the_tool_forge
  ai:
    mcp:
      server:
        name: the_tool_forge
        version: 1.0.0
        protocol: STATELESS
        capabilities:
          prompt: false
          resource: true    # <-- Flip to true so hosts can read ui:// resources!
```

*(Hold off on restarting Spring Boot until right after Step 2 so we verify both capabilities and dual output in one pass!)*

---

## Step 2: Upgrade `roll_d20` to Dual Output (`content` + `structuredContent`)

### Concept
Why return **two** payloads from the same tool call?
- **`content` (Text):** Read by the LLM to narrate the result *and* used as a clean fallback by hosts that don't support MCP Apps.
- **`structuredContent` (Typed JSON):** Pushed directly to the interactive UI (`ontoolresult`) so the frontend reads clean fields (`roll`, `sides`, `critical`) without brittle regex parsing.

### Update `rollD20()` in `DiceTools.java`
Open **`src/main/java/<your-base-package>/tools/DiceTools.java`**, add the imports for `Map` and `McpSchema`, and upgrade `rollD20()` to return `McpSchema.CallToolResult` *(keep your existing `@McpTool` annotations from Lab 5!)*:

```java
// Add these imports at the top of DiceTools.java
import java.util.Map;
import io.modelcontextprotocol.spec.McpSchema;
```

```java
    @McpTool(
        name = "roll_d20",
        description = "Rolls a 20-sided die (d20) and returns a random integer between 1 and 20.",
        annotations = @McpTool.McpAnnotations(
            readOnlyHint = true,
            destructiveHint = false,
            idempotentHint = false,
            openWorldHint = false
        )
    )
    public McpSchema.CallToolResult rollD20() {
        int roll = ThreadLocalRandom.current().nextInt(1, 21);
        String critical = roll == 20 ? "success" : (roll == 1 ? "fail" : "none");
        String text = switch (roll) {
            case 20 -> "Rolled a d20: 20 (Natural 20!)";
            case 1 -> "Rolled a d20: 1 (Natural 1!)";
            default -> "Rolled a d20: " + roll;
        };

        return McpSchema.CallToolResult.builder()
            .addTextContent(text)
            .structuredContent(Map.of(
                "roll", roll,
                "sides", 20,
                "critical", critical
            ))
            .build();
    }
```

### Checkpoint A — Verify Capabilities + Dual Output in MCP Inspector
1. Restart your Spring Boot server (`./mvnw spring-boot:run` or `.\mvnw.cmd spring-boot:run`) and reconnect MCP Inspector (`http://127.0.0.1:8080/mcp`).
2. Check the **`initialize`** response in the JSON-RPC history pane—confirm `"resources"` now appears under `capabilities` (and the **Resources** tab is enabled).
3. In the **Tools** tab, click **List Tools** and invoke **`roll_d20`** a few times.
4. Inspect the raw JSON-RPC result—confirm you see **both**:
   - `"content": [{ "type": "text", "text": "Rolled a d20: ..." }]`
   - `"structuredContent": { "roll": ..., "sides": 20, "critical": "..." }`

---

## Step 3: Serve the Sandboxed `ui://` Resource

### Concept
MCP App hosts render UIs inside an **isolated sandboxed iframe** with a strict default Content Security Policy (`default-src 'none'`) that blocks external CDN scripts, stylesheets, and direct network `fetch` calls. Because of this:
1. The UI is bundled into a **single self-contained HTML file** (`d20-app.html`) containing its CSS and JavaScript—including the `@modelcontextprotocol/ext-apps` Host Bridge SDK (`new App()`, `app.connect()`, `ontoolresult`, and `app.callServerTool()`).
2. The server exposes that HTML via **`@McpResource`** at a **`ui://`** URI (`ui://dice/d20.html`) with the special MIME type **`text/html;profile=mcp-app`**.

### 3a. Copy the Pre-Built `d20-app.html` File
Copy the pre-built single-file UI bundle from this repo into your own Spring Boot project *(zero `npm install` or bundler step needed!)*:
- **Source (in `mcp-demo-app`):** [`solution/d20-app.html`](solution/d20-app.html) *(identical to `src/main/resources/static/d20-app.html`)*
- **Destination (in your project):** `src/main/resources/static/d20-app.html`

> **Curious how `d20-app.html` was built?** Check out [`ui/src/main.ts`](../../ui/src/main.ts) and [`ui/build.mjs`](../../ui/build.mjs) in this repo to see how `@modelcontextprotocol/ext-apps` receives `ontoolresult`, syncs the host's dark/light theme, and invokes `app.callServerTool({ name: 'roll_d20', arguments: {} })` when you click **Roll d20**!

### 3b. Expose `ui://dice/d20.html` in `DiceTools.java`

> **Focus on MCP, Not Java Plumbing:** Copy-paste the `getD20AppHtml()` helper and the tiny `MetaProvider` inner classes below without worrying about Java I/O syntax (`ClassPathResource` / `UncheckedIOException`). Java annotations can't hold nested JSON objects, so Spring AI uses `MetaProvider` to supply the `_meta` JSON block. Keep your eyes on the **3 MCP values that matter**: `ui://dice/d20.html`, `text/html;profile=mcp-app`, and `"resourceUri"`.

Add these imports at the top of `DiceTools.java`:

```java
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.ai.mcp.annotation.context.MetaProvider;
import org.springframework.core.io.ClassPathResource;
```

Then add the constants, the `@McpResource` method, and `D20ResourceMetaProvider` inside `DiceTools`:

```java
    public static final String APP_URI = "ui://dice/d20.html";
    private static final String APP_MIME_TYPE = "text/html;profile=mcp-app";
    private static final String APP_RESOURCE_PATH = "static/d20-app.html";

    @McpResource(
        uri = APP_URI,
        name = "D20 Dice Roller UI",
        description = "Interactive UI to roll a 20-sided die (d20) and display the result.",
        mimeType = APP_MIME_TYPE,
        metaProvider = D20ResourceMetaProvider.class
    )
    public String getD20AppHtml() {
        try {
            return new ClassPathResource(APP_RESOURCE_PATH).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load MCP App HTML resource: " + APP_RESOURCE_PATH, e);
        }
    }

    public static final class D20ResourceMetaProvider implements MetaProvider {
        @Override
        public Map<String, Object> getMeta() {
            return Map.of(
                "ui", Map.of("prefersBorder", false)
            );
        }
    }
```

*(Move straight to Step 4 to wire the Tool ↔ UI binding, then restart once for Checkpoint B!)*

---

## Step 4: Bind the Tool to the UI (`_meta.ui.resourceUri`)

### Concept
Right now your server exposes `roll_d20` (a Tool) and `ui://dice/d20.html` (a Resource), but an MCP Host has **no idea they are linked**! Attaching a `MetaProvider` to `@McpTool` emits `_meta.ui.resourceUri` inside `tools/list` *(along with the legacy `"ui/resourceUri"` key for broader host compatibility)*. When the LLM invokes `roll_d20`, an MCP Apps host sees that URI, calls `resources/read`, mounts the sandboxed iframe, and feeds `structuredContent` into it!

### Wire `D20ToolMetaProvider` onto `roll_d20` in `DiceTools.java`
1. Add `D20ToolMetaProvider` inside `DiceTools`:

```java
    public static final class D20ToolMetaProvider implements MetaProvider {
        @Override
        public Map<String, Object> getMeta() {
            return Map.of(
                "ui", Map.of("resourceUri", APP_URI),
                "ui/resourceUri", APP_URI
            );
        }
    }
```

2. Update the `@McpTool` annotation on `rollD20()` to reference `metaProvider = D20ToolMetaProvider.class` and mention the interactive UI in the description:

```java
    @McpTool(
        name = "roll_d20",
        description = "Rolls a 20-sided die (d20) and displays the result in an interactive D20 Dice Roller UI.",
        annotations = @McpTool.McpAnnotations(
            readOnlyHint = true,
            destructiveHint = false,
            idempotentHint = false,
            openWorldHint = false
        ),
        metaProvider = D20ToolMetaProvider.class
    )
```

### Checkpoint B — Verify `ui://` Resource + `_meta.ui` Binding in MCP Inspector
1. Restart Spring Boot and reconnect MCP Inspector (`http://127.0.0.1:8080/mcp`).
2. Open the **Resources** tab, click **List Resources**, and confirm **`D20 Dice Roller UI`** appears with URI **`ui://dice/d20.html`** and MIME type **`text/html;profile=mcp-app`**; click it to verify `resources/read` returns the HTML bundle.
3. Open the **Tools** tab, click **List Tools**, and inspect the raw **`tools/list`** JSON for `roll_d20`.
4. Confirm you now see the `_meta` binding block:
   ```json
   "_meta": {
     "ui": {
       "resourceUri": "ui://dice/d20.html"
     },
     "ui/resourceUri": "ui://dice/d20.html"
   }
   ```
5. **Bonus — Try it Live in an MCP Apps Host** *(e.g., Antigravity or VS Code with MCP Apps enabled)*:
   - Connect your host to `http://127.0.0.1:8080/mcp` (we also walk through host setup in **Lab 7**).
   - Prompt: **`"Roll a d20"`**.
   - Watch the animated D20 card render inline, then click **Roll d20** inside the card several times—notice that each click proxies `tools/call` straight back to your Java server with **zero additional LLM tokens**!

---

## Need a Hint or Want to Compare?

Peek at the cumulative solution snapshot for this lab:
- [`solution/application.yaml`](solution/application.yaml) → `src/main/resources/application.yaml`
- [`solution/DiceTools.java`](solution/DiceTools.java) → `src/main/java/<your-base-package>/tools/DiceTools.java`
- [`solution/ArsenalTools.java`](solution/ArsenalTools.java) → `src/main/java/<your-base-package>/tools/ArsenalTools.java` *(unchanged from Lab 5)*
- [`solution/d20-app.html`](solution/d20-app.html) → `src/main/resources/static/d20-app.html`

---

**Previous:** [← Lab 5: MCP Safety Annotations](../lab-05-mcp-annotations/README.md) | **Next:** [Lab 7: Instructions, Skills & Custom Agents →](../lab-07-instructions-skills-agents/README.md)
