# Working on AugmentBrawl

[Project instructions](../AGENTS.md) · **English** · [한국어](ko/README.md)

Start in the repository root. Use Java 21, the checked-in Gradle wrapper, Paper 1.21.11 and Python 3.11 or newer. Use `gradlew.bat` on Windows.

## Pick the right path

| If the task changes… | Start here | Useful tests |
| --- | --- | --- |
| Lobby, teams, offers or overtime | [Match flow](architecture.md), `Game`, `Draft`, `Loadout`, `Teams` | `GameTest`, `DraftTest`, `PaperTest` |
| Health, stacking, damage or time limits | [State and combat](architecture.md), [augment changes](gameplay.md) | `FighterLifecycleTest`, `HitResolutionTest`, `CombatTest`, `TankTest`, `CooldownTest` |
| Arrows, sword techniques, movement or terrain | [Gameplay changes](gameplay.md) | `RangedTest`, `TechniquesTest`, `MotionTest`, `TerrainTest`, `PaperObstructionTest` |
| Particle density, hit feedback, HUD or icons | [Presentation](gameplay.md) | `EffectsTest`, `ShotSightTest`, `ArrowVisualsTest`, `CooldownHudTest`, `IconPackTest` |
| Saved settings, recovery or statistics | [State ownership](architecture.md), `Settings`, `PlayerState`, `Reports` | `StorageTest`, `PaperTest` |
| Build, GitHub Actions or installation | [Release process](release.md) | `deploy/tests`, `deploy.check_build` |

## From a report to a verified change

1. Check `git status --short --branch`. State the observable case, including the mode, cards, host overrides, timing and point of view that matter. Distinguish a confirmed decision from a suggestion. Resolve consequential ambiguity with the user.
2. Follow the input to the rule, then the output to the player. Inspect other callers and saved data before changing a contract. For a bug, reproduce it with a focused test. For a refactor, capture existing behavior first.
3. Edit the owner of the rule. Test the main case, a boundary and a conflicting combination. For timed effects, include the tick before expiry and the expiry tick. Check the old behavior still works for uninvolved players.
4. Review the diff, including new files. Report what changed, what ran, what was only simulated and any unverified behavior. Keep a local build, publication and live deployment distinct.

Run focused checks while iterating. For example, to check a change to direct hits and respawns, run

```sh
./gradlew test --tests '*HitResolutionTest' --tests '*FighterLifecycleTest'
```

Before handing off a build, run the [CI checks](../.github/workflows/release.yml) locally.

```sh
python3 -m unittest discover -s deploy/tests
./gradlew --no-daemon clean build
python3 -m deploy.check_build
git diff --check
git status --short
```

For a guide-only edit, run `./gradlew verifyReference` and follow the affected links. A unit test can verify a packet or a timer. Use an isolated Paper session for actual controls, sound, first-person visibility and reconnect behavior. Keep production out of experiments.

## Write for the reader

- Use the **augment name** in READMEs, guides, tables, diagrams, gallery labels, examples, patch notes and release text. Use the name from that version for historical notes. Keep codes such as `S02` and `G01` in internal material, implementation and machine keys. Omit parenthetical codes.
- Lead with something a player can try. Example — “With Rewinding Bowstring and Fireworks Expert, a rocket that already burst returns as a shard.” In practice commands, use the Korean name without spaces, e.g. `/ab give 되감는활시위`. In a settings example, name the section by its comment and show only the edited field.
- Keep English and Korean aligned across [README](../README.md), [README.ko](../README.ko.md), [guides](../docs/README.md) and [Korean guides](../docs/ko/README.md). Update both editions of these instructions when a dependency or workflow changes.
- Public guides describe the product. Keep decisions, working notes, investigations and live data in the owner's designated private workspace. Record the decision, reason, risk, outstanding review and confirmation time there. Omit private paths, addresses, player records and credentials from commits.

## Collaboration

Preserve user changes and contributor authorship. For requested commits, use the project’s personal signing identity and an English Conventional Commit subject. Review locally unless publication is authorized. A request for a review does not authorize comments, PRs or issues in another repository. For an authorized backend or infrastructure PR, include a `사용자 결정사항` section separating confirmed decisions from proposals. If none were confirmed, say `확인된 사용자 결정사항 없음`.

Before introducing any environment variable, obtain explicit approval for its name, purpose, location and environments. For deployment timing and consequences, follow the [release process](release.md).
