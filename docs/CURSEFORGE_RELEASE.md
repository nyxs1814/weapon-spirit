# CurseForge release copy — Weapon Spirit

> Ready-to-paste English text for the CurseForge project page.
> Build: `build/libs/weapon_spirit-0.3.1.1-forge-1.20.1.jar` · Minecraft 1.20.1 · Forge 47.3.0

---

## Project name

**Weapon Spirit**

Shorter alternative if the 64-character limit is tight: `Weapon Spirit — Living Weapon Enchantment`

---

## Summary (one sentence, for the preview card)

> **Every sword and bow can awaken as a Weapon Spirit that talks to you, grows with every kill, returns when loyal, and eventually tears holes in reality with its own ultimate.**

---

## Short description (optional, for the "About" intro)

Weapon Spirit is a Forge mod that turns an ordinary enchantment into a relationship. Enchant a weapon
with **Life**, awaken it with blood, and it gains a personality of its own — Tsundere, Sunny, Cold or
Yandere — with two dialogue tiers that switch as your kill count grows. Weapons level through named
stages, roll randomized perks, guard you from lethal blows, fly back to your hand, and at 10,000 kills
unlock a signature ultimate you can cast with a key.

---

## Changelog (0.3.1 — release)

> 完整中英对照见 `CHANGELOG_0.3.1_RELEASE.md`；下面这段是给 CurseForge 文件字段用的精简版。

```
0.3.1  (release)

Fixes
- Yandere bow ultimate: black hole reverted to a fixed-distance trigger at cast time
  (casting spawns it ~20 blocks ahead along your look/aim point). Pull radius stays at 14 blocks.
- Quick Draw (疾弦): now auto-fires exactly one arrow per draw when rapid fire is off
  (previously it re-fired every tick, which made the bow jitter and stall). Releases on let-go.
- Removed leftover black-hole arrow tagging code paths that are no longer used.

Verified
- Unit tests: 78/78
- In-game GameTests: 52/52
- Client smoke run: normal (26 scripted screenshots)
```

### Earlier rounds in this preview series

```
0.3.0-beta
- Quick Draw decoupled from the rapid-fire toggle; Quick Draw bonus capped at +150%
- Rapid fire reworked: keeps the bow drawn and fires on a cooldown instead of stopping
  the use state every shot (no more one-shot-then-jitter)
- Deadly Shot: the extra arrow is now fired from an orbiting "funnel" (persona-colored)
  instead of doubling the original arrow's damage

0.2.9-beta
- Ghost arrow fix: realign freshly spawned arrows to the crosshair with zero spread
- Black hole pull radius 7 → 14 blocks
```

---

## Feature highlights (for the page body)

- **Living enchantment** — Life I/II on swords, bows, crossbows and tridents; never from an enchanting
  table, only from librarians, End City and Bastion loot.
- **Four personalities, two dialogue tiers** — Tsundere / Sunny / Cold / Yandere, each with a low-affinity
  and a high-affinity set (switches at 1,000 kills) plus tips, milestones and boss one-liners.
- **Named growth stages** — 0 / 100 / 1k / 10k / 20k / 30k / 40k / 50k kills, each personality with its
  own stage names; 2-level weapons gain one extra stage.
- **Randomized perks** with rarity colors (common / rare / epic / legendary) and a reroll economy.
- **Ultimates at 10,000 kills** — ranged and melee variants that genuinely differ:
  Sunny drops a single giant light pillar that follows you (melee) or a rain of pillars (bow);
  Cold erases mob AI inside a following frost domain (melee) or fires orbiting cannons (bow);
  Tsundere cleaves terrain / fires a long piercing beam; Yandere opens a screen-warping black hole.
- **Loyalty** — awakened weapons with vanilla Loyalty fly back to their owner.
- **Protection** — the spirit can take a lethal hit for you once.

---

## Technical

| | |
| --- | --- |
| Minecraft | 1.20.1 |
| Loader | Forge 47.3.0 |
| Java | 17 |
| Side | Client + Server (rendering is client-only) |
| Dependencies | None required (Patchouli optional, for the in-game guide) |

---

## AI disclosure (paste into the Description body)

CurseForge has no dedicated "AI content" checkbox in the project wizard, and its moderation policy
*requires* a visible disclaimer mainly for AI-modified **showcase images** that could misrepresent the
mod. To avoid any doubt, say it plainly in the body:

> **AI disclosure:** most of the Java code in this mod was written with generative AI assistance
> (LLM coding assistants) under my direction and design. Several particle textures were generated with
> an image model from specifications I wrote. All dialogue, design decisions, integration, balancing and
> in-game testing were done by me; every asset was reviewed before shipping. The mod does **not**
> generate content at runtime.

If the upload flow offers a per-file AI disclosure dropdown (Minor / Moderate / Significant),
choose **Significant** — the majority of the code was AI-assisted.

## Where each text goes

| CurseForge field | What it is | What to put there |
| --- | --- | --- |
| Project name | title | `Weapon Spirit` |
| Summary | one line under the title (preview card) | the one-sentence summary above |
| Description | the **project page body** ("About This Project") | intro + feature highlights + AI disclosure + license + credits |
| Changelog | per-file field shown under the download | the `0.3.1` changelog block above |

The Description editor **is** the body — it accepts Markdown (or the WYSIWYG toggle) and is what readers
scroll through on the project page. Screenshots and videos are attached separately in the project gallery,
not pasted inside the description.

---

## GitHub Release notes (v0.3.1)

Use this when creating a GitHub Release (tag `v0.3.1`, attach
`weapon_spirit-0.3.1-forge-1.20.1.jar`). GitHub Releases are aimed at developers and modpack
authors; CurseForge is where players download.

```markdown
## Weapon Spirit v0.3.1

First public preview: a living weapon enchantment for Minecraft 1.20.1 (Forge 47.3.0).

### What is included
- **Life enchantment (I/II)** for swords, bows, crossbows and tridents — never from an enchanting table,
  only librarian trades, End City and Bastion loot.
- **Awakening at 100 kills (level II)** → one of four personalities (Tsundere / Sunny / Cold / Yandere),
  each with a low-affinity and a high-affinity dialogue tier that switches at 1,000 kills.
- **Named growth stages** (0 / 100 / 1k / 10k / 20k / 30k / 40k / 50k kills) and randomized perks with
  rarity colours, reroll tokens and epic pity.
- **Four ultimate kits at 10,000 kills**, melee and ranged variants differing by persona
  (following light pillar / frost domain / terrain cleave + piercing beam / blade slash + black hole).
- **Loyalty return** for awakened weapons, **lethal-hit guard**, and the fragments / soul essence /
  humanity repair loop.
- **Patchouli guide** (optional dependency) covering every mechanic.

### Late fixes since the first build
- Quick Draw is decoupled from the rapid-fire toggle and capped at +150 %; rapid fire no longer
  interrupts the bow draw.
- Deadly Shot's extra arrow is fired from a persona-coloured funnel instead of doubling the main arrow.
- Explosive arrows now detonate on block hits too, and inherit the growth / crit / marksman multipliers
  without triggering perk side effects.
- Yandere bow ultimate spawns its black hole at a fixed distance at cast time; pull radius is 14 blocks.
- Panel perk entries and evolution choices are coloured by rarity.

### Verified
- 78 unit tests, 52 in-game GameTests — green in CI on a clean Linux runner
  (JDK 17, `./gradlew build` + `./gradlew runGameTestServer`).

### Known limitations
- Old saves from the `vessel_spirit` modId era do not migrate automatically.
- Enchanting tables cannot offer Loyalty (vanilla restriction); use an anvil.
- Iris / Oculus compatibility untested — disable `[fx] enableWarpPost` if effects look wrong.
```
