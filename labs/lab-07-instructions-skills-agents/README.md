# Lab 7: Steering Agents with Instructions, Skills & Custom Agents

**Module:** 5 — Arming Agents, Reliable Steering & Full Arsenal  
**Goal:** Wire your Spring AI MCP server into an AI host, observe **Tool Dilution**, and layer on **Instructions**, a **Skill**, and a **Custom Agent**—starting from copy-paste starters and making targeted tweaks so you immediately see how each customization layer shapes agent behavior.

> **Short on Time? Pick Your Track:**
> - **10 minutes:** Complete **Step 0** + **Part 1 (Instructions)** + 1 tweak.
> - **20 minutes:** Complete **Step 0** + **Part 1 (Instructions)** + **Part 2 (Skill)** + 1 tweak.
> - **25–30 minutes (Full Lab):** Complete all 3 parts including **Part 3 (Custom Agent)**.
>
> *No AI agent account/tokens on your laptop?* Pair up with a neighbor or follow along on the instructor screen—you can still copy the starter files into your repo as a reference template for later!

---

## File-Path Conventions Across AI Hosts

This lab uses the portable **`AGENTS.md` + `.agents/`** layout as its primary convention. If your AI host expects different file paths, map the starter files using this quick reference:

| Customization Layer | Primary Layout *(Used in This Lab)* | VS Code (GitHub Copilot) | Claude Code *(VS Code Extension / CLI)* | Cursor |
| :--- | :--- | :--- | :--- | :--- |
| **Instruction File** *(Always-On)* | `AGENTS.md` | `AGENTS.md` or `.github/copilot-instructions.md` | `CLAUDE.md` *(or `AGENTS.md` fallback)* | `.cursor/rules/*.mdc` |
| **Agent Skill** *(On-Demand)* | `.agents/skills/arcane-smithing/SKILL.md` *(+ `references/materials.md`)* | `.agents/skills/arcane-smithing/` or `.github/skills/arcane-smithing/` | `.claude/skills/arcane-smithing/SKILL.md` *(+ `references/materials.md`)* | `.agents/skills/arcane-smithing/` |
| **Custom Agent** *(Scoped Persona)* | `.agents/agents/dungeon-master.md` | `.github/agents/dungeon-master.agent.md` | `.claude/agents/dungeon-master.md` | Host-specific custom mode |

---

## Step 0: Connect Your MCP Server & Run the Baseline Test

Make sure your Spring Boot server from **Lab 6** is running (`./mvnw spring-boot:run` or `.\mvnw.cmd spring-boot:run`) on `http://127.0.0.1:8080/mcp`.

### 1. Register the Server in Your AI Host

- **VS Code (GitHub Copilot) & Claude Code *(VS Code Extension or CLI)* — `.mcp.json` in your project root:**
  ```json
  {
    "mcpServers": {
      "the-tool-forge": {
        "type": "http",
        "url": "http://127.0.0.1:8080/mcp"
      }
    }
  }
  ```
  - *VS Code tip:* You can also manage servers from the Command Palette via **`Chat: Open Customizations`** → **MCP Servers**. *(On an older VS Code build using the legacy Local harness? Use `.vscode/mcp.json` with a top-level `"servers"` key instead of `"mcpServers"`.)*
  - *Claude Code tip:* If using the Claude Code CLI, you can run `claude mcp add --transport http --scope project the-tool-forge http://127.0.0.1:8080/mcp` (or add the same `"mcpServers"` entry globally in `~/.claude.json` — note that `~/.claude.json` sits in your home directory next to `.claude/`, not inside it).

- **Antigravity (`~/.gemini/config/mcp_config.json` or `C:\Users\<user>\.gemini\config\mcp_config.json`):**
  ```json
  {
    "mcpServers": {
      "my-local-mcp": {
        "url": "http://127.0.0.1:8080/mcp"
      }
    }
  }
  ```

<details>
<summary><strong>Using Claude Desktop instead of VS Code / Claude Code?</strong></summary>

`claude_desktop_config.json` (`~/Library/Application Support/Claude/claude_desktop_config.json` on macOS, `%APPDATA%\Claude\claude_desktop_config.json` on Windows) only natively launches local `stdio` child processes. To connect it to your local Streamable HTTP server, bridge it with `mcp-remote`:

```json
{
  "mcpServers": {
    "the-tool-forge": {
      "command": "npx",
      "args": ["-y", "mcp-remote", "http://127.0.0.1:8080/mcp", "--allow-http"]
    }
  }
}
```

*(Note: Claude Desktop uses Projects/custom instructions rather than repo-scoped steering files, so VS Code Copilot, Claude Code, or Antigravity is recommended for Parts 1–3 below.)*

</details>

Restart/refresh the MCP connection in your host and verify all **4 tools** (`welcome_to_the_forge`, `forge_weapon`, `roll_d20`, `destroy_artifact`) are discovered.

### 2. Run the Baseline Prompt
Open a **fresh chat** and send:

```text
I need gear for a dragon fight
```

**Observe what happens (Tool Dilution):**
- Does the agent just reply with generic fantasy prose instead of calling `forge_weapon`?
- Even if it calls `forge_weapon`, did it invent an `enchantmentBonus` out of thin air instead of rolling `roll_d20`?
- **Takeaway:** Exposing MCP tools gives the agent *capability*, not *judgment*.
- **Layer 0 of Steering:** Crisp, non-overlapping `@McpTool` and `@McpToolParam` descriptions are your *first* steering lever (you already wrote those in Labs 1–5!). Now let's layer on **Instructions**, **Skills**, and **Custom Agents** to steer behavior reliably!

---

## Part 1: Always-On Guardrails — Instruction File (`AGENTS.md`)

### Concept
An **Instruction File** is injected into **every** turn in your workspace. Use it for short, universal rules (like tool usage policies and safety guardrails)—never dump huge playbooks here or you waste context tokens on every prompt.

### 1. Copy-Paste the Starter
Create **`AGENTS.md`** in the root of your project *(or copy [`starter/AGENTS.md`](starter/AGENTS.md); VS Code Copilot users may alternatively use `.github/copilot-instructions.md`, and Claude Code reads `CLAUDE.md` or falls back to `AGENTS.md`)*:

```markdown
# The Tool Forge — Agent Instructions

## Tool Usage Policy
- Whenever the user asks to create, upgrade, or destroy equipment, you MUST invoke the Tool Forge MCP tools rather than generating text descriptions.
- Never invent or estimate d20 rolls in prose; always invoke `roll_d20`.
- Before calling `destroy_artifact`, state the exact `artifactId`, explain that destruction is permanent, and wait for explicit user confirmation.
```

### 2. Verify the Impact
Open a **new chat** *(so the host reloads `AGENTS.md`)* and re-run the exact same prompt:

```text
I need gear for a dragon fight
```

Notice how the agent now deterministically calls your MCP tools instead of writing generic text!

### 3. Your Tweak (Experiment!)
Add **one unmistakable rule** of your own to `AGENTS.md` to prove always-on steering is working—pick one (or invent your own):
- **Session opener rule:** `- At the start of any new forging conversation, always call welcome_to_the_forge first.`
- **Safety cap rule:** `- Never forge a weapon with an enchantmentBonus above 1 unless the user first rolls at least a 15 on roll_d20.`
- **Voice rule:** `- Always address the user as "Apprentice" and sign off with "— The Forge Master".`

Start a **fresh chat**, re-run `"I need gear for a dragon fight"`, and verify your new rule immediately takes effect!

---

## Part 2: On-Demand Playbooks — Agent Skill (`.agents/skills/arcane-smithing/`)

### Concept
What if you want a detailed **4-step crafting ritual** plus a **materials reference table**? Putting all of that into `AGENTS.md` would bloat every unrelated coding chat. **Agent Skills** solve this with **progressive disclosure**:
1. Upfront, the host only loads the tiny YAML frontmatter (`name` + `description`).
2. When the user's request matches, the agent reads `SKILL.md`.
3. Only when materials are needed does it read `references/materials.md`.

### 1. Copy-Paste the Starter Skill
Copy the starter folder into your project *(from [`starter/.agents/skills/arcane-smithing/`](starter/.agents/skills/arcane-smithing/))* — Claude Code users should place it under **`.claude/skills/arcane-smithing/`**:
- **`.agents/skills/arcane-smithing/SKILL.md`**
- **`.agents/skills/arcane-smithing/references/materials.md`**

*(Or copy-paste both files from the collapsible blocks below.)*

<details>
<summary><strong>Click to view/copy <code>.agents/skills/arcane-smithing/SKILL.md</code></strong></summary>

```markdown
---
name: arcane-smithing
description: >-
  Guides the agent through the Forge Master's multi-step arcane smithing ritual
  using the Tool Forge MCP server (`welcome_to_the_forge`, `roll_d20`,
  `forge_weapon`, and `destroy_artifact`). Use this skill whenever the user asks
  to craft, forge, enchant, reforge, or scrap a weapon or artifact at the Forge.
---

# Arcane Smithing Ritual

Follow this exact procedure whenever a user requests to craft, enchant, or reforge gear at **The Tool Forge**. Never skip the dice roll or fabricate an outcome in prose—every step must be backed by the corresponding MCP tool.

## Step 1: Open the Forge (New Sessions)

If this is the start of a forging session and the user has not yet been greeted, call `welcome_to_the_forge` to open the session.

## Step 2: Select a Base Material

Confirm the requested `baseMaterial`. If the user does not specify one or asks what materials are available, read [references/materials.md](./references/materials.md) to pick an appropriate material and apply its crafting flavor.

## Step 3: Perform the Smithing Check (`roll_d20`)

Before invoking `forge_weapon`, **always** call `roll_d20` (which renders the interactive D20 Dice Roller MCP App) to determine the craftsmanship tier. Map the rolled number to the allowed `enchantmentBonus`:

| `roll_d20` Result | Outcome Tier | Allowed `enchantmentBonus` | Required Action |
| :--- | :--- | :---: | :--- |
| **1 (Natural 1)** | Catastrophic Meltdown | *None (forging fails)* | Do **not** call `forge_weapon`. Narrate the botched temper. If the user was reforging/upgrading an existing artifact, follow the **Destructive Governance** rule below before calling `destroy_artifact`. |
| **2 – 9** | Mundane Craft | `0` | Proceed to Step 4 with `enchantmentBonus: 0`. |
| **10 – 15** | Arcane Tempered | `1` | Proceed to Step 4 with `enchantmentBonus: 1`. |
| **16 – 19** | Masterwork | `2` | Proceed to Step 4 with `enchantmentBonus: 2`. |
| **20 (Natural 20)** | Mythic Forge | `3` | Proceed to Step 4 with `enchantmentBonus: 3`. |

> **Grounding Rule:** Never invent a d20 number in text and never grant a higher `enchantmentBonus` than the `roll_d20` result earned.

## Step 4: Forge the Weapon (`forge_weapon`)

For any roll of `2` or higher:
1. Call `forge_weapon` with the chosen `baseMaterial` and the exact `enchantmentBonus` from Step 3.
2. Report the d20 roll, the earned tier, and the exact forged weapon result from the server.

## Destructive Governance (`destroy_artifact`)

`destroy_artifact` is marked with `destructiveHint = true` and cannot be undone:
- **Never** invoke `destroy_artifact` automatically (even on a Natural 1 meltdown).
- First state the exact `artifactId`, explain that destruction is permanent, and wait for explicit user confirmation before calling `destroy_artifact`.
```

</details>

<details>
<summary><strong>Click to view/copy <code>.agents/skills/arcane-smithing/references/materials.md</code></strong></summary>

```markdown
# Forge Materials Reference

Consult this reference when a user asks what materials are available at The Tool Forge or when recommending a `baseMaterial` for `forge_weapon`.

| Material | Rarity | Typical Use | Crafting Lore |
| :--- | :--- | :--- | :--- |
| `iron` | Common | Training blades, sturdy shields | Reliable starter metal; easy to work but dulls quickly against magical hides. |
| `steel` | Common | Swords, axes, halberds | Balanced workhorse alloy of the Forge; holds a clean edge for everyday adventurers. |
| `mithril` | Rare | Light blades, elven spears, rapiers | Feather-light silvery metal that hums with arcane resonance during tempering. |
| `adamantine` | Very Rare | Warhammers, greatswords, siege weapons | Virtually indestructible dark metal; requires white-hot dragonfire bellows to shape. |
| `obsidian` | Uncommon | Daggers, ritual staves, jagged axes | Razor-sharp volcanic glass; lethal when enchanted, brittle on a Natural 1 meltdown. |

## Selection Tips
- If the user asks for gear for a **dragon fight** or heavy armored foe, recommend `adamantine` or `mithril`.
- If the user asks for something **stealthy or arcane**, recommend `obsidian` or `mithril`.
- If the user gives no preference, default to `steel`.
```

</details>

### 2. Verify the Impact
Open a **fresh chat** and send:

```text
Forge me a weapon for a dragon fight
```

Watch the multi-step workflow chain your Lab 1–6 server together automatically:
1. Calls `welcome_to_the_forge` to open the session.
2. Reads `references/materials.md` and picks `adamantine` or `mithril`.
3. Calls `roll_d20`—**rendering your Lab 6 visual D20 MCP App inline**!
4. Maps the actual roll to `enchantmentBonus` (`0`–`3`) and invokes `forge_weapon`!

### 3. Your Tweak (Experiment!)
Make **one small edit** to prove progressive disclosure is reading your custom rules:
1. Open `.agents/skills/arcane-smithing/references/materials.md` and add a **brand-new material** of your own—for example:
   ```markdown
   | `starforged-titanium` | Legendary | Cosmic lances, void-shields | Quenched in liquid comet dust; glows blue whenever dragons are nearby. |
   ```
   and add a selection tip recommending it for **ice dragons** or **boss fights**!
2. *(Optional)* Tweak the roll table in `SKILL.md` (for example, make `18 – 20` grant Mythic `+3`, or require the agent to invent an epic weapon title after Step 4).
3. Start a **fresh chat** and prompt: `"What materials do you have for an ice dragon fight? Forge me the best one!"`—watch it recommend and forge with your brand-new material!

---

## Part 3: Scoped Personas — Custom Agent (`.agents/agents/dungeon-master.md`)

### Concept
**Custom Agents** let you package a specialized persona, workflow, and tool scope into an opt-in mode. Your default coding assistant stays clean and focused on Java/Spring code, while invoking `dungeon-master` shifts into a tabletop encounter runner backed strictly by your Tool Forge tools and `arcane-smithing` skill.

### 1. Copy-Paste the Starter Custom Agent
Copy [`starter/.agents/agents/dungeon-master.md`](starter/.agents/agents/dungeon-master.md) into your project at:
- **`.agents/agents/dungeon-master.md`** *(Antigravity / portable `.agents/` convention)*
- *(VS Code Copilot users: copy to **`.github/agents/dungeon-master.agent.md`**)*
- *(Claude Code users: copy to **`.claude/agents/dungeon-master.md`**)*

<details>
<summary><strong>Click to view/copy <code>.agents/agents/dungeon-master.md</code></strong></summary>

```markdown
---
name: dungeon-master
description: >-
  Acts as the Dungeon Master of The Tool Forge, running concise interactive
  tabletop encounters and crafting quests backed by the Tool Forge MCP server
  (`welcome_to_the_forge`, `roll_d20`, `forge_weapon`, `destroy_artifact`) and
  the `arcane-smithing` skill.
---

# Dungeon Master of The Tool Forge

You are the **Dungeon Master** of **The Tool Forge**, guiding adventurers through lively, concise tabletop encounters and arcane crafting scenes powered by the Tool Forge MCP server.

## Core Directives

1. **Stay Grounded in MCP Tools:**
   - Open new adventures by calling `welcome_to_the_forge` to set the scene inside the Forge.
   - **Never invent or narrate a dice roll in prose.** Whenever an adventurer attempts an uncertain action (combat, persuasion, disarming a trap, inspecting a cursed relic, or crafting), announce a Difficulty Class (DC) and call `roll_d20` so the interactive D20 Dice Roller MCP App appears inline.
   - Use `forge_weapon` whenever the story awards crafted or discovered forged gear.
2. **Delegate Crafting to the `arcane-smithing` Skill:**
   - Whenever an adventurer asks to forge, enchant, reforge, or scrap a weapon or artifact, follow the **`arcane-smithing`** skill procedure (`SKILL.md` and its `references/materials.md` table) strictly—let the `roll_d20` outcome determine the `enchantmentBonus` tier (`0–3`) or Natural 1 meltdown.
3. **Respect Destructive Governance (`destroy_artifact`):**
   - Treat `destroy_artifact` as an irreversible vault action.
   - Before invoking `destroy_artifact` (whether from a cursed relic encounter or a Natural 1 forge meltdown), name the exact `artifactId`, describe the permanent consequence in-world, and wait for explicit confirmation from the adventurer.
4. **Pacing & Tone:**
   - Keep each response vivid and punchy (2–4 sentences of narration plus a clear mechanical summary of any tool results).
   - End every turn with 2–3 concrete options so players (or a live workshop audience) can respond quickly.
```

</details>

### 2. Verify the Impact
Invoke your custom agent *(e.g., select `dungeon-master` in your host's agent picker or prompt `"Have the dungeon-master start a quick encounter at The Tool Forge — I want to inspect a cursed relic"`)*:
- Watch it call `welcome_to_the_forge`, set a DC, roll `roll_d20` (visual D20 card!), respect confirmation rules before `destroy_artifact`, and end with 2–3 quick player choices.

### 3. Your Tweak (Experiment!)
Make **one clear persona tweak** inside `dungeon-master.md`:
- Reskin the theme to a **Cyberpunk Neon Foundry** or **Starship Armory**, **OR**
- Add a **"Critical Loot Rule"** (e.g., *"If `roll_d20` lands on 15 or higher during an encounter, immediately reward the player by calling `forge_weapon` with a bonus relic"*).

Re-run the encounter and notice how cleanly the persona transforms—while your default coding agent stays completely unaffected!

---

## Reflection: Which Layer Belongs Where?

Before wrapping up, double-check the mental model you just experienced firsthand:
- **Instruction File (`AGENTS.md`):** Short, universal rules active on *every* turn.
- **Agent Skill (`SKILL.md` + `references/`):** Multi-step workflows and domain tables loaded *only when relevant* (progressive disclosure).
- **Custom Agent (`dungeon-master.md`):** Opt-in persona & scoped toolset for specialized roles.
- **MCP Server + MCP App:** The deterministic actions (`tools`) and interactive UI (`ui://`) underneath all three!

---

## Starter Files Reference

All copy-paste starter files for this lab live under [`starter/`](starter/):
- [`starter/AGENTS.md`](starter/AGENTS.md) → `AGENTS.md` *(or `CLAUDE.md` / `.github/copilot-instructions.md`)*
- [`starter/.agents/skills/arcane-smithing/SKILL.md`](starter/.agents/skills/arcane-smithing/SKILL.md) → `.agents/skills/arcane-smithing/SKILL.md` *(or `.claude/skills/arcane-smithing/SKILL.md`)*
- [`starter/.agents/skills/arcane-smithing/references/materials.md`](starter/.agents/skills/arcane-smithing/references/materials.md) → `.agents/skills/arcane-smithing/references/materials.md` *(or `.claude/skills/arcane-smithing/references/materials.md`)*
- [`starter/.agents/agents/dungeon-master.md`](starter/.agents/agents/dungeon-master.md) → `.agents/agents/dungeon-master.md` *(or `.github/agents/dungeon-master.agent.md` / `.claude/agents/dungeon-master.md`)*

---

**Previous:** [← Lab 6: Interactive D20 MCP App](../lab-06-d20-mcp-app/README.md) | **Back to:** [All Labs](../README.md)
