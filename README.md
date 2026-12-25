# Simple Diving Gear

A simple mod to add diving gear to make working in fluids easier.

## The suits

There are two suits, each with a helmet (plain and lighted), an air/coolant
tank worn on the chest, leggings, and boots:

- **Diving Gear** — for working underwater.
- **Nether Diving Gear** — the same idea, but for lava. The tank holds
  coolant instead of air and keeps you fire resistant while submerged.

How a suit works:

- **Helmet + tank** is the breathing system. While your head is under the
  fluid, the tank drains at exactly the configured rate (see `minutesOfAir`
  below) and keeps you breathing / fire resistant. When your head is out of
  the fluid, the tank refills at `airReturnSpeed` times that rate.
- **Leggings + boots** are the mobility part: wearing both lets you fly/swim
  freely while in the fluid.
- The **lighted helmet** gives night vision while your head is under the
  fluid.
- The suits are heavy: wearing any piece on land slows you down, and wearing
  the tank out of its fluid slows your digging.
- Remaining air/coolant is shown on screen and in the tank's tooltip.
- The helmets are glass on all sides, and wearing one in first person
  shows a subtle glass-helmet frame overlay (configurable, see below).
  When the tank runs low the frame tints red and pulses.

### Built-in enchantments

Each piece carries a built-in enchantment, restored from the original
design. They are intrinsic to the gear: they appear when crafted and in
the creative tab, survive smithing tank upgrades, and are re-applied
while worn, so a grindstone cannot strip them permanently. The pieces
still cannot be enchanted further at a table or anvil.

| Piece | Diving Gear | Nether Diving Gear |
| --- | --- | --- |
| Helmet (incl. lighted) | Respiration I | Fire Protection I |
| Tank | Aqua Affinity | Fire Protection I |
| Pants | Swift Sneak I | Fire Protection I |
| Flippers | Depth Strider I | Fire Protection I |

### Tank upgrades

Both tanks can be upgraded at a smithing table, one tier at a time.
Upgrading preserves the remaining fraction of air/coolant (a half-full
tank stays half-full) and everything else on the tank. The tier and
capacity are shown in the tank's tooltip, and the on-screen counter
reflects the upgraded capacity.

| Tier | Capacity | Template | Addition |
| --- | --- | --- | --- |
| 0 (base) | `minutesOfAir` (default 2 min) | — | — |
| 1 | 4 min | Copper Ingot | Iron Ingot |
| 2 | 8 min | Iron Ingot | Gold Ingot |
| 3 | 16 min | Gold Ingot | Diamond |
| 4 | 40 min | Diamond | Netherite Scrap |
| 5 | 60 min | Netherite Scrap | Netherite Ingot |

`minutesOfAir` remains the base (tier 0) capacity. A tier's effective
capacity is whichever is larger, the tier minutes or `minutesOfAir`, so
upgrading never shrinks a tank — but on a server that already sets
`minutesOfAir` high, the early tiers may not add capacity until the
tier minutes pass the configured value.

## Configuration

Config file: `simpledivegear-common.toml` (on 26.3+: `simpledivegear-local.toml`).

| Option | Default | What it does |
| --- | --- | --- |
| `consumeAir` | `true` | If false, tanks give unlimited air/coolant. |
| `minutesOfAir` | `2` | Minutes of air/coolant in a full base (tier 0) tank (1–60). Upgraded tiers hold at least their tier minutes; see Tank upgrades. |
| `airReturnSpeed` | `2` | Refill speed multiplier when your head is out of the fluid (1–10). |
| `displayAirRemaining` | `true` | Show remaining air/coolant on screen. |
| `airDisplayVerticalAlignment` | `69` | Vertical position of the air display. |
| `airRemainingCustomLocation` | `false` | Use a fully custom display position. |
| `airDisplayCustomX` / `airDisplayCustomY` | `0` / `0` | Custom display position (resolution dependent). |
| `invincibleArmor` | `true` | Helmet, leggings, and boots repair themselves. |
| `helmetOverlay` | `true` | Show the first-person glass-helmet overlay while wearing a helmet. |
| `helmetOverlayOpacity` | `60` | Helmet overlay opacity, in percent (0–100). |
| `helmetOverlayLowAirWarning` | `true` | Tint/pulse the helmet overlay when air/coolant is low. |
| `isDebug` | `false` | Extra debug logging. |

## Supported versions

One codebase (Stonecutter) builds a jar per Minecraft version. Only stable
NeoForge releases are supported:

| Minecraft | NeoForge |
| --- | --- |
| 1.21.1 | 21.1.268 |
| 1.21.3 | 21.3.100 |
| 1.21.4 | 21.4.161 |
| 1.21.5 | 21.5.101 |
| 1.21.8 | 21.8.57 |
| 1.21.10 | 21.10.64 |
| 1.21.11 | 21.11.48 |
| 26.1.2 | 26.1.2.130 |
| 26.2 | 26.2.0.95 |
| 26.3 | 26.3.0.119 |

Download the jar matching your Minecraft version, e.g.
`simpledivegear-11.1.0+mc1.21.1-neoforge.jar`.

## Building

Requires JDK 25 to run Gradle (toolchains provide Java 21 for 1.21.x and
Java 25 for 26.x).

```sh
./gradlew :1.21.1:build   # one version; jar lands in versions/1.21.1/build/libs/
./gradlew build           # all versions
./gradlew :1.21.1:runData # datagen for one version
```

The checked-in source is in 1.21.1 form; Stonecutter conditionals
(`//? if >=...`) adapt it per version at build time.
