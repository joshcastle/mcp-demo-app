# Offline Starter Project — The Tool Forge

Use this blank Spring Boot + Spring AI MCP starter project if [Spring Initializr (`start.spring.io`)](https://start.spring.io) is unavailable or conference Wi-Fi is slow.

It uses the **exact same Spring Boot and Spring AI versions** as the root `mcp-demo-app` repository, so if you ran `./mvnw test` during pre-class setup, every dependency is already cached in your local `~/.m2` repository!

## Quick Start

1. Copy this `starter/` directory outside `mcp-demo-app` into your own workspace folder:
   ```bash
   # macOS / Linux
   cp -r starter ../my-tool-forge
   cd ../my-tool-forge

   # Windows (PowerShell)
   Copy-Item -Recurse starter ..\my-tool-forge
   Set-Location ..\my-tool-forge
   ```
2. Open `my-tool-forge` in your IDE and start **[Lab 1: Welcome to the Forge](../labs/lab-01-welcome-to-the-forge/README.md)**.
3. Run your server (add `-o` for **offline mode** if conference Wi-Fi is down):
   ```bash
   # macOS / Linux
   ./mvnw -o spring-boot:run

   # Windows (PowerShell)
   .\mvnw.cmd -o spring-boot:run
   ```
