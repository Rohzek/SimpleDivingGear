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

## Configuration

Config file: `simpledivegear-common.toml` (on 26.3+: `simpledivegear-local.toml`).

| Option | Default | What it does |
| --- | --- | --- |
| `consumeAir` | `true` | If false, tanks give unlimited air/coolant. |
| `minutesOfAir` | `2` | Minutes of air/coolant in a full tank (1–60). |
| `airReturnSpeed` | `2` | Refill speed multiplier when your head is out of the fluid (1–10). |
| `displayAirRemaining` | `true` | Show remaining air/coolant on screen. |
| `airDisplayVerticalAlignment` | `69` | Vertical position of the air display. |
| `airRemainingCustomLocation` | `false` | Use a fully custom display position. |
| `airDisplayCustomX` / `airDisplayCustomY` | `0` / `0` | Custom display position (resolution dependent). |
| `invincibleArmor` | `true` | Helmet, leggings, and boots repair themselves. |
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
`simpledivegear-11.0.0+mc1.21.1-neoforge.jar`.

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
