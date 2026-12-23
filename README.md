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
