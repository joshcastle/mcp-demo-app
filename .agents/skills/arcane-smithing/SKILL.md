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
