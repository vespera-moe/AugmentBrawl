# AugmentBrawl

**English** · [한국어](README.ko.md)

**Paper 1.21.11 · Java 21 · 2–16 players · Free-for-all, teams and solo practice**

Everyone starts with the same iron sword and bow. Draft augments between rounds to build your own playstyle. Pair returning arrows with lifesteal, or chain midair jumps into a damaging landing. Mix melee, ranged, movement and defensive cards in any order.

[Latest release](https://github.com/vespera-moe/AugmentBrawl/releases/latest) · [Play guide](docs/play.md) · [99 augments and 36 settings](docs/reference.md) · [Patch notes](docs/patches.md) · [Developer guide](docs/development.md)

[![Silver, Gold and Prism icons in the same order as the augment list](docs/images/augments.png)](docs/reference.md)

## Start a game

1. Build `AugmentBrawl-2.0.5.jar` [from source](#build-from-source) or [verify a published JAR](docs/release.md#verify-a-release). Stop Paper, back up the previous version and leave a single plugin JAR in `plugins/`.
2. Start Paper with Java 21. Check the console for the plugin’s ready message. The game UI is in Korean. The [optional resource pack](docs/play.md#resource-pack) adds icons and a cooldown row. You can play without a client mod or external database.
3. **Solo** — As an admin, run `/ab practice` and choose a card. Once combat starts, use `/ab give 되감는활시위` to get Rewinding Bowstring. Draw your bow fully, fire and move sideways to steer the returning arrow.
4. **Multiplayer** — Have everyone run `/ab join`. The host starts the match with `/ab start`.

## Match basics

With **Stone Fist**, a fully charged sword swing breaks a cracked stone brick. **Fireworks Expert** opens the same gap with a direct rocket hit. Copper supports stay up, so **Alley King** can still pin an enemy against one. Walls reset after each round.

The default match has seven 90-second rounds and allows 30 seconds per pick. Pick twice before round one and once before each subsequent round for eight cards total. Everyone rolls the same grade per pick and receives individual offers. You can pick each augment only once.

| Action | Control |
| --- | --- |
| Reroll an offer | Click below that slot once per pick |
| Check your build or browse all cards | `/ab list` or `/ab cards` |
| Use your first or second active | `F` or `Shift+F` by default |
| Reduce effects or set volume | `/ab fx` or `/ab sound 35` |
| Set up teams | Host runs `/ab set teams 2`. Players use `/ab team 1` or `/ab team 2`. |
| Stop the match | Host runs `/ab stop` |

Kills score three points and assists score one. A tie for first sends the leaders to overtime. The border shrinks and the last side standing wins.

## Build from source

Use JDK 21 and Python 3.11 or newer. On Windows use `gradlew.bat` in place of `./gradlew`.

```sh
./gradlew clean build
python3 -m unittest discover -s deploy/tests
python3 -m deploy.check_build
```

Find the plugin JAR under `build/libs/` and the optional icon pack under `build/distributions/`. Only the JAR goes in `plugins/`.

[Documentation](docs/README.md) · [Balance and configuration](docs/balance.md) · [Releases and deployment](docs/release.md)

AugmentBrawl is an independent minigame. It is not an official Minecraft product and has no approval from Mojang or Microsoft.
