# Workshop Prerequisites & Setup Guide

**Session:** *Forge Your Own AI Arsenal: Building, Testing, and Wielding Custom MCP Servers*  
**Duration:** 4-Hour Hands-On Pre-Compiler Workshop

**Please Note:** These instructions are very thorough to be helpful, do not be intimidated! You really just need a modern IDE ready for Java development with the ability to run a node package. An agent capable of adding an MCP Server is a bonus. 

Read further to be walked through everything!

> **Please complete this setup before arriving at the workshop** (at home or on hotel Wi-Fi). Conference Wi-Fi can throttle large Maven and npm downloads, and completing the pre-cache steps below ensures you can dive straight into building instead of waiting on downloads.

---

## 1. Required Software

| Tool | Minimum Version | Recommended | Why You Need It |
| :--- | :--- | :--- | :--- |
| **Java JDK** | **Java 21** | Java 21 LTS (Temurin, Corretto, Zulu, or Oracle) | Compiles and runs the Spring Boot 4.2 + Spring AI 2.1 MCP server. *Must be a full JDK (`javac`), not a JRE.* |
| **Node.js & npm** | **Node 20+** | **Node 22 LTS** (`22.22+`) | Runs the official **MCP Inspector** (`npx @modelcontextprotocol/inspector`) and reference MCP server (`@modelcontextprotocol/server-everything`). *(Node `22.22+` is also required if you want to run the Slidev slide deck locally.)* |
| **Git** | Any recent version | Latest | Clones the workshop repository and lets you jump cleanly to any checkpoint branch (`step-1-start` → `step-4-steering`). |
| **Maven** *(optional)* | **3.9+** | Bundled `./mvnw` wrapper | The starter repo includes the **Maven Wrapper** (`./mvnw` / `.\mvnw.cmd`), so a global Maven install is optional—though helpful if generating a project from scratch. |
| **IDE / Code Editor** | — | **VS Code** *(or IntelliJ IDEA)* | Writing Java tools, editing `application.yaml`, and wiring your local MCP server in Module 4. |
| **Web Browser** | Modern Chromium / Firefox / Safari | Chrome or Edge | Renders the MCP Inspector web UI (`http://localhost:6274`). |

### Recommended VS Code Extensions *(if using VS Code)*
- **Extension Pack for Java** (`vscjava.vscode-java-pack`)
- **Spring Boot Extension Pack** (`vmware.vscode-boot-dev-pack`)

### Optional (Recommended for Module 4 & Module 5)
- **An MCP-Capable AI Agent Host:** e.g., **VS Code with GitHub Copilot** (signed in with MCP enabled), **Antigravity**, **Cline**, **Cursor**, or **Claude Desktop**.
  - *Don't have a paid AI account or restricted on a work laptop?* No problem! **Modules 1–3 require zero LLM tokens or accounts**—everything is tested deterministically using the local **MCP Inspector**, and you can pair up or follow the live demo for Modules 4–5.

---

## 2. Quick Verification Commands

Run these commands in your terminal to confirm your toolchain is installed and on your `PATH`.

### macOS / Linux (Bash / Zsh)
```bash
java -version
javac -version
echo "JAVA_HOME=$JAVA_HOME"
node -v
npm -v
npx -v
git --version
# Optional (if Maven is installed globally)
mvn -v
```

### Windows (PowerShell)
```powershell
java -version
javac -version
echo "JAVA_HOME=$env:JAVA_HOME"
node -v
npm.cmd -v
npx.cmd -v
git --version
# Optional (if Maven is installed globally)
mvn -v
```

> **Windows PowerShell Tip:** If running `npm` or `npx` fails with `running scripts is disabled on this system`, either use `npm.cmd` / `npx.cmd` (works everywhere without changing policies) or run `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned` once.

### What "Good" Output Looks Like
- `java -version` and `javac -version` both report **`21.x.x`** (or newer, e.g., `24.x` / `25.x`).
- `JAVA_HOME` points to your JDK 21+ installation directory (not an older JDK 11 or 17).
- `node -v` reports **`v20.x.x`** or higher (**`v22.x.x+`** recommended).
- `npm -v`, `npx -v`, and `git --version` print version numbers without errors.

---

## 3. Pre-Class Warm-Up (Beat Conference Wi-Fi!)

Do these three quick steps **before class** so all Java and npm packages are cached locally on your machine.

### Step A: Clone the Workshop Repository
```bash
git clone https://github.com/joshcastle/mcp-demo-app.git
cd mcp-demo-app
```

### Step B: Pre-Download Maven Dependencies & Run the Smoke Test
This downloads Spring Boot 4.2, Spring AI 2.1, and all transitive dependencies into your local `~/.m2` cache and runs an end-to-end JSON-RPC HTTP integration test against the demo server:

```bash
# macOS / Linux
./mvnw test

# Windows (PowerShell / CMD)
.\mvnw.cmd test
```

If you see **`BUILD SUCCESS`**, your Java 21 JDK, Maven cache, Spring Boot startup, and local HTTP loopback are all verified and ready to go!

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
- **Basic terminal & Git usage** (`cd`, running CLI commands, `git checkout`).
- **No prior MCP, Spring AI, or LLM development experience is required!** We start from the raw wire protocol in Module 1 and build up step by step.

---

## 6. Night-Before Checklist

- [ ] **Java 21+ JDK** installed (`java -version` and `javac -version` both >= 21, `JAVA_HOME` set)
- [ ] **Node.js 20+** (22 LTS recommended) & **npm / npx** working
- [ ] **Git** installed and repository cloned (`mcp-demo-app`)
- [ ] **IDE ready** (VS Code + Java & Spring Boot Extension Packs, or IntelliJ IDEA)
- [ ] **`./mvnw test`** (or `.\mvnw.cmd test`) ran to **`BUILD SUCCESS`** (Maven dependencies cached!)
- [ ] **`@modelcontextprotocol/inspector`** and **`@modelcontextprotocol/server-everything`** pre-cached via `npx`
- [ ] *(Optional)* MCP-capable AI host installed and signed in (VS Code Copilot / Antigravity / Cline / Cursor)
- [ ] Laptop charger packed!
