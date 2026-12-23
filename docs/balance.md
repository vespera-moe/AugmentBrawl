# Balance and configuration

**English** · [한국어](ko/balance.md)

[Guides](README.md) · [Defaults](reference.md) · [Patch history](patches.md)

## Choose where to change a value

| Goal | Change | Effective time |
| --- | --- | --- |
| Short match | `/ab set rounds 3` and `/ab set round-seconds 45` or `/ab preset fast` | Next match |
| Use the default pick timer | `/ab set pick-seconds 30` | 30 seconds per pick |
| Grade weights | `/ab odds 35 45 20` or `/ab odds 0 0 100` for Prism only | Update all three together, totaling 100 |
| Slower border | `/ab set shrink 90` | Overtime lasts 90 seconds before the border reaches minimum width |
| Reusable rules | `/ab save friends` then `/ab preset friends` | Restores lobby rules only |
| Server rules and card numbers | `config.yml` and `augments.yml` under `plugins/AugmentBrawl/` | Admin runs `/ab reload` in the lobby |
| Code, new cards or shipped defaults | Publish a stable release | Replace the tested JAR and restart |

In the host menu left-click increases, right-click decreases and Shift-click resets. Built-in presets are `default`, `fast`, `growth` and `prism`. Save temporary lobby settings before reloading because the reload replaces them.

### Try a 12% penalty

Back up both YAML files. Find **Half a Block** (`반 블록의 차이`) in the comments of `augments.yml`. Change only the `attackPenalty` line in that section from 10 to 12. Keep the existing section key and indentation.

```yaml
  attackPenalty: 12.0
```

1. Use whole percentage points for penalties and seconds for `cd`, `wait`, `duration` and `interval`. Run `/ab reload` in the lobby. If validation fails, check field names, types, ranges and grade totals.
2. Run `/ab practice`, pick a card and use `/ab give 반블록의차이`. Add One Block Further with `/ab give 한칸너머`. Without other modifiers, the charge rate is `1.6 × 0.88 × 0.80 = 1.1264` per second.
3. Restore the backup and reload to undo the experiment. Lobby presets leave card YAML intact.

## Reach and attack speed

Sword damage is `base damage × charge²`. A half-charged sword with base damage 12 deals 3 before defenses. Zero charge deals no damage. Unwound Sword uses the separate rule below. Charge rate and the interval between hits on one enemy are independent.

| Cards | Reach in blocks | Speed factor | Full charges/s | Unwound Sword max hits/s per enemy |
| --- | ---: | ---: | ---: | ---: |
| None | 3 | 1.00 | 1.6 | 4 |
| Half a Block | 3.5 | 0.90 | 1.44 | 3.6 |
| One Block Further | 4 | 0.80 | 1.28 | 3.2 |
| Both | 4.5 | 0.72 | 1.152 | 2.88 |

- Add the 15% from Warm Up and 30% from Golden Rhythm first. With both reach cards the result is `1.6 × 1.45 × 0.9 × 0.8 = 1.6704` charges/s. The combined penalty is 28%.
- Unwound Sword skips charging and uses 45% damage. Half the positive speed bonus multiplies damage. Reach penalties extend the per-target interval to `0.25 / 0.72 ≈ 0.347` seconds with both cards. Consecutive hits on the first eligible tick carry fractional ticks forward. Late hits cannot bank attacks.
- Default immunity for ordinary hits lasts five ticks per attacker. Shared or longer immunity can reduce actual hit rates.

## Bow speed and damage

For a manual shot, let `t` be the fraction of a one-second draw, capped at 1. Launch speed is `3.2 × t` blocks per tick. Damage still uses `maximum bow damage × (t² + 2t) / 3`. Shorter draws now lose less speed while keeping their original damage.

| Draw | Launch speed (blocks/tick) | Base damage |
| --- | ---: | ---: |
| 0.5 seconds | 1.6 | 5 |
| 0.75 seconds | 2.4 | 8.25 |
| 1 second | 3.2 | 12 |

Machine Gun keeps its own speed of 2.8 blocks per tick. Wind Fletching raises manual and automatic speeds by 30% to 4.16 at full draw and 3.64 on automatic shots. Rewinding Bowstring returns at up to 2.4 blocks per tick. Gravity, drag and collision size are unchanged.

## Combinations

| Mechanic | Default behavior |
| --- | --- |
| Critical hits | Lucky Shard, Bullseye and Red Dice add 20, 30 and 50 percentage points for 100% total. The multiplier becomes `1.5 + 0.35 + 0.25 = 2.1` without a set bonus. |
| Jumping | Second Step, Cloud Steps and Sky Ladder add one, two and three jumps. Including takeoff that is seven. Landing refills jumps. |
| Growth | Growth Rings grants +6 max HP for the first kill or assist per regular round, then +3 per kill and +2 per assist. Deep Vein grants two max HP and 0.5 sword and arrow damage per ten hits. Both grow without a separate cap until match end. |
| High Ground Hunter and Giant’s Heart | Against an enemy one block higher, a fully charged sword hit from the ground with the heavy hit ready deals `12 × 1.2 + 157 × 0.05 = 22.25` before defenses. High Ground Hunter only boosts the weapon hit. |
| Defense and lifesteal | Apply attacker weakening, Miner’s Helmet, other defenses, shields and HP in that order by default. Lifesteal uses actual HP loss, excluding absorption and overkill. |
| Returning fan | Fan Bow deals 80% centrally and 45% per side, capped at 125% per enemy. Rewinding Bowstring returns at 55% with its own cap. Base damage 12 can yield `12 × 1.25 × 1.55 = 23.25`. |
| Border | Outside players lose 9% max HP every ten ticks and can return. After the shrink ends, multiply by `1 + seconds since completion / 10`. |

## Validation and migration

[Option](../src/main/java/moe/vespera/augmentbrawl/core/Option.java) defines lobby limits. [Tuning](../src/main/java/moe/vespera/augmentbrawl/core/Tuning.java) validates card values. Most durations use `round(seconds × 20)` ticks.

- `attackPenalty` accepts 0–99. `reduction`, `resist`, `slow` and `penalty` accept 0–100. `jumps` accepts integers 1–12 and `arrows` integers 3–45.
- `interval` accepts 0.05–60 seconds. Most `cd` fields accept 0–600. Machine Gun’s `cd` and Arrow Rain’s `delay` require at least 0.05 seconds.
- `enabled: false` removes a card. Leave at least one enabled card in each grade with positive weight.
- See the [2.0.3 upgrade notes](patches.md#upgrade-2-0-3) for retired fields and changes to old defaults. Check older Rewinding Bowstring files for `range: 12` and change it to 20 if desired. [Settings](../src/main/java/moe/vespera/augmentbrawl/Settings.java) removes obsolete Homeguard keys, fills a missing `wait` with 3 and adds missing ranged cards and attack penalties without overwriting custom values.

## Interpret results

Change one value at a time with the same equipment and distance. Compare pick rates with win rates among owners. `results/summary.json` mixes early and late picks and different builds. Check `results/matches/` before attributing a win rate to one card. `/ab set trace 1` adds combat records under `results/combat/`. Keep player names and UUIDs private.
