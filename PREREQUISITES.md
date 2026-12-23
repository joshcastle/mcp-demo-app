# Workshop Prerequisites & Setup Guide

**Session:** *Forge Your Own AI Arsenal: Building, Testing, and Wielding Custom MCP Servers*  
**Duration:** 4-Hour Hands-On Pre-Compiler Workshop

**Please Note:** These instructions are very thorough to be helpful—do not be intimidated! You really just need a modern IDE ready for Java 25 (LTS) development and the ability to run a Node package. An MCP-capable AI agent with credits/tokens is a nice-to-have bonus.

> **How you will work during class:** You will generate **your own Spring Boot project** via [Spring Initializr (`start.spring.io`)](https://start.spring.io) and build your MCP server there. If conference Wi-Fi is slow or unavailable, this repo also includes a ready-to-copy offline **[`starter/`](starter/)** project using the exact same pre-cached dependencies! Treat `mcp-demo-app` as your **reference guide and lab answer key** (see [`labs/`](labs/README.md)).

> **Please complete this setup before arriving at the workshop** (at home or on hotel Wi-Fi). Conference Wi-Fi can throttle large Maven and npm downloads, and completing the pre-cache steps below ensures you can dive straight into building instead of waiting on downloads.

---

## 1. Required Software

| Tool | Minimum Version | Recommended | Why You Need It |
| :--- | :--- | :--- | :--- |
| **[Java JDK (Adoptium Temurin)](https://adoptium.net/temurin/releases/?version=25)** | **Java 25** | Java 25 LTS ([Temurin](https://adoptium.net/temurin/releases/?version=25), [Corretto](https://aws.amazon.com/corretto/), [Zulu](https://www.azul.com/downloads/?version=java-25-lts), or [Oracle](https://www.oracle.com/java/technologies/downloads/#java25)) | Compiles and runs the Spring Boot 4.2 + Spring AI 2.1 MCP server. *Must be a full JDK (`javac`), not a JRE.* |
| **[Node.js & npm](https://nodejs.org/en/download)** | **Node 20+** | **Node 22 LTS** | Runs the official **[MCP Inspector](https://github.com/modelcontextprotocol/inspector)** and reference MCP server (`@modelcontextprotocol/server-everything`). |
| **[Git](https://git-scm.com/downloads)** | Any recent version | Latest | Clones this reference & answer-key repository (`mcp-demo-app`) and tracks your own workshop project. |
| **[Maven](https://maven.apache.org/download.cgi)** *(optional)* | **3.9+** | Bundled `./mvnw` wrapper | Projects from [Spring Initializr](https://start.spring.io) and this repo include the Maven Wrapper (`./mvnw` / `.\mvnw.cmd`), so a global Maven install is optional. |
| **IDE / Code Editor** | Latest | **[VS Code](https://code.visualstudio.com/)** | Writing Java tools, editing `application.yaml`, and wiring your local MCP server in Module 5. |
| **Web Browser** | Modern Chromium / Firefox / Safari | **[Chrome](https://www.google.com/chrome/)** or **[Edge](https://www.microsoft.com/edge)** | Renders the MCP Inspector web UI (open the exact `http://localhost:6274/...` URL printed in your terminal, including any auth token parameter). |

### Recommended VS Code Extensions *(if using VS Code)*
- **[Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack)** (`vscjava.vscode-java-pack`)
- **[Spring Boot Extension Pack](https://marketplace.visualstudio.com/items?itemName=vmware.vscode-boot-dev-pack)** (`vmware.vscode-boot-dev-pack`)

### Nice to Have *(Recommended for Modules 4 & 5)*
- **An MCP-Capable AI Agent with credits/tokens to use:** e.g., **[VS Code with GitHub Copilot](https://code.visualstudio.com/docs/copilot/overview)**, **[Claude Code](https://code.claude.com/docs/en/overview)** *(VS Code extension or CLI)*, **Antigravity**, **[Cursor](https://www.cursor.com/)**, or **[Claude Desktop](https://claude.ai/download)**.
  - *Don't have a paid AI account or restricted on a work laptop?* No problem! **Modules 1–4 (Labs 1–6) require zero LLM tokens or accounts**—everything including the MCP App protocol wiring is tested deterministically in the local **MCP Inspector**, and you can pair up or follow the live demo for Module 5 (Lab 7).

---

## 2. Quick Verification

> **Windows PowerShell Tip:** If running `npm` or `npx` fails with `running scripts is disabled on this system`, either use `npm.cmd` / `npx.cmd` (works everywhere without changing policies) or run `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned` once.

### Expected "Good" Output Reference

| Check | Command | What Good Output Looks Like |
| :--- | :--- | :--- |
| **Java Runtime** | `java -version` | `openjdk version "25.0.x"` (or newer, e.g., `26.x`) |
| **Java Compiler (JDK)** | `javac -version` | `javac 25.0.x` (matches `java -version` — confirms full JDK, not JRE) |
| **JDK Environment Var** | `echo "JAVA_HOME=$JAVA_HOME"` *(Win: `$env:JAVA_HOME`)* | Non-empty path pointing to your JDK 25+ install directory |
| **Node.js** | `node -v` | `v20.x.x` or higher (`v22.x.x+` recommended) |
| **npm & npx** | `npm -v` & `npx -v` *(Win: `npm.cmd` / `npx.cmd`)* | Version numbers (e.g., `10.x.x`) with no execution-policy errors |
| **Git** | `git --version` | `git version 2.x.x` |
| **Maven *(optional)*** | `mvn -v` | `Apache Maven 3.9.x` using Java `25+` *(optional if using `./mvnw`)* |

---

## 3. Pre-Class Warm-Up (Beat Conference Wi-Fi!)

Do these three quick steps **before class** so all Java and npm packages are cached locally on your machine.

### Step A: Clone the Reference & Answer-Key Repository
```bash
git clone https://github.com/joshcastle/mcp-demo-app.git
cd mcp-demo-app
```
*(During the workshop you will create your own fresh project via [Spring Initializr](https://start.spring.io) or copy the offline [`starter/`](starter/) fallback; cloning this repo gives you offline access to the starter project, lab requirements, answer snapshots in [`labs/`](labs/README.md), and pre-caches Maven dependencies.)*

### Step B: Pre-Download Maven Dependencies & Run the Smoke Test
This downloads Spring Boot 4.2, Spring AI 2.1, and all transitive dependencies into your local `~/.m2` cache so your Spring Initializr project builds instantaneously in class:

```bash
# macOS / Linux
./mvnw test

# Windows (PowerShell / CMD)
.\mvnw.cmd test
```

If you see **`BUILD SUCCESS`**, your Java 25 JDK, Maven cache, Spring Boot startup, and local HTTP loopback are all verified and ready to go!

### Step C: Pre-Cache MCP Inspector & Reference Server (`npx`)
Pre-warm your npm cache so `npx` launches instantly during Module 1:

```bash
# macOS / Linux
npx -y @modelcontextprotocol/inspector --help
npx -y @modelcontextprotocol/server-everything streamableHttp
# Once you see it listening on port 3001, press Ctrl+C to stop it.

# Windows (PowerShell)
npx.cmd -y @modelcontextprotocol/inspector --help
npx.cmd -y @modelcontextprotocol/server-everything streamableHttp
# Once you see it listening on port 3001, press Ctrl+C to stop it.
```

---

## 4. Network, Ports & Laptop Readiness

- **Available Local Ports:** Make sure nothing is occupying these ports on `127.0.0.1` / `localhost`:
  - **`3001`** — Reference MCP server (`server-everything`, Module 1)
  - **`8080`** — Your Spring Boot MCP server (`http://127.0.0.1:8080/mcp`, Modules 2–5)
  - **`6274` & `6277`** — MCP Inspector web UI and local proxy server
  - *Quick port check:*
    - macOS / Linux: `lsof -i :8080`
    - Windows PowerShell: `Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue`
- **Corporate Laptops, VPNs & Proxies:**
  - Disconnect from corporate VPNs if they intercept `localhost` / `127.0.0.1` traffic or block Maven Central / npmjs.org.
  - If your company laptop uses a custom SSL proxy certificate or blocks `npx`, pre-running **Step B** and **Step C** above before class will catch issues early.
- **Power & Comfort:** Bring your **laptop charger**—running an IDE, Spring Boot, and a browser for 4 hours drains batteries quickly.

---

## 5. Helpful Background Knowledge *(Not Strictly Required)*

- **Basic Java & Spring Boot familiarity** (`@Service`, annotations, `application.yaml`, Maven).
- **Basic HTTP & JSON comfort** (understanding JSON objects, HTTP `POST`, and `localhost` ports).
- **Basic terminal & Git usage** (`cd`, running CLI commands).
- **No prior MCP, Spring AI, or LLM development experience is required!** We start from the raw wire protocol in Module 1 and build up step by step.

---

## 6. Night-Before Checklist

- [ ] **Java 25+ (LTS) JDK** installed (`java -version` and `javac -version` both >= 25, `JAVA_HOME` set)
- [ ] **Node.js 20+** (22 LTS recommended) & **npm / npx** working
- [ ] **Git** installed and reference repository cloned (`mcp-demo-app`)
- [ ] **IDE ready** ([VS Code](https://code.visualstudio.com/) + Java & Spring Boot Extension Packs)
- [ ] **`./mvnw test`** (or `.\mvnw.cmd test`) ran to **`BUILD SUCCESS`** (Maven dependencies cached!)
- [ ] **`@modelcontextprotocol/inspector`** and **`@modelcontextprotocol/server-everything`** pre-cached via `npx`
- [ ] *(Nice to have)* MCP-capable AI agent with credits/tokens ready (VS Code Copilot / Claude Code / Antigravity / Cursor)
- [ ] Laptop charger packed!
