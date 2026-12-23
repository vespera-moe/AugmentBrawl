# Architecture and state ownership

[Workflow](README.md) · **English** · [한국어](ko/architecture.md) · [Gameplay changes](gameplay.md)

## Keep the dependency boundary

The [Paper package](../src/main/java/moe/vespera/augmentbrawl/) owns players, worlds, inventory, networking and UI. The [core package](../src/main/java/moe/vespera/augmentbrawl/core/) uses Java types, arena-relative `Vec` coordinates, the match clock and seeded randomness. Keep Bukkit, packet classes, file access and wall-clock timers on the Paper side.

```text
Commands / Menus → Lobby / Settings → Game → Draft → Loadout
Inputs / Kit     → Battle → Motion / Techniques / Flights / ArrowRain / Fields
                         → Combat → WeaponHits / Defenses / OnHit
                              ↓
                         Arena contract
                              ↓
                         PaperArena → world, collision, visuals, effects
Game / Fighter → Cooldown / Readout → Hud / CooldownHud / HealthBars
```

Extend [Arena](../src/main/java/moe/vespera/augmentbrawl/core/Arena.java) when a rule needs a new observation or world action. Implement the Paper side in [PaperArena](../src/main/java/moe/vespera/augmentbrawl/PaperArena.java) and exercise the contract with [Fixture](../src/test/java/moe/vespera/augmentbrawl/core/Fixture.java). Keep game and world mutation on the main thread.

## Choose the lifetime before adding a field

| Lifetime | Owner | Example and reset rule |
| --- | --- | --- |
| Between matches | `Settings`, `PlayerState`, `Feedback` | Saved rules, restoration data and personal preferences have separate keys. A new match takes copies of `Rules` and `Tuning`. |
| Match | [Fighter](../src/main/java/moe/vespera/augmentbrawl/core/Fighter.java), `Loadout`, [MatchProgress](../src/main/java/moe/vespera/augmentbrawl/core/MatchProgress.java) | Picks, scores, damage, growth and partial mining progress persist through deaths, rounds and overtime. A new roster starts fresh. |
| Round | [RoundState](../src/main/java/moe/vespera/augmentbrawl/core/RoundState.java) | Participant status, respawn deadline, first contribution, ordinary and per-target cooldowns survive a respawn. `startRound` replaces the object. `startRematch` carries only Phoenix's spent flag from the previous overtime battle. |
| Life | [Life](../src/main/java/moe/vespera/augmentbrawl/core/Life.java) | `spawn` increments the fighter's serial and replaces HP, shields, hit immunity, marks, movement, rewind history and feedback. Unwound Sword's target interval lives on the victim. |
| Attack | `Path`, `Volley`, `Flights`, `Combat.Rocket` | A volley shares target limits and critical rolls. One rocket owns one detonation. Carry the original branch through delayed effects. |
| Viewer and tick | `EffectAudience.View` | Packet and particle limits reset each tick. Keep warnings visible when decoration is reduced. |

For example, Growth Rings adds to `MatchProgress`, uses `RoundState.contributed` to select the first award, and changes the HP available on the next spawn. It does not grant an immediate heal. Test these together in [FighterLifecycleTest](../src/test/java/moe/vespera/augmentbrawl/core/FighterLifecycleTest.java).

## Follow one tick

1. [AugmentBrawl](../src/main/java/moe/vespera/augmentbrawl/AugmentBrawl.java) captures poses and held bows while fighting. It calls [Game.tick](../src/main/java/moe/vespera/augmentbrawl/core/Game.java) and handles phase changes by epoch.
2. The regular loop is `COUNTDOWN → PICK → FIGHT → ROUND_END`. More picks or rounds can repeat. A final tie starts `OVERTIME` for the leaders. A simultaneous elimination follows the configured tie rule. `RESULT` leads to `CLOSED`.
3. During a fight, [Battle.tick](../src/main/java/moe/vespera/augmentbrawl/core/Battle.java) updates the border, respawns, history and environment, then techniques, motion and combat per living player. Due tasks, fields and flights follow in that order. Paper updates the arena, kit and HUD.
4. Use `Battle.react` for queued reactions, `after` for round work and `laterLife` for work tied to the same living fighter. Check the other participant's serial separately when needed. Guard a new `Path.child` against re-entry by the same fighter and augment. Closing the battle must discard pending work and call `Arena.clearRound`.

## Trace one sword hit

`Inputs.attack` checks eligibility and suppresses duplicate vanilla damage. It samples the charge before resetting the weapon. `Combat.swing` checks reach and hit intervals, then queues the direct hit.

[WeaponHits](../src/main/java/moe/vespera/augmentbrawl/core/WeaponHits.java) resolves the critical roll, weapon bonuses, first contact and weapon-specific effects. [Combat.impact](../src/main/java/moe/vespera/augmentbrawl/core/Combat.java) runs defenses, absorbs shields, deducts actual HP and credits damage. It reports the hit to Paper before resolving Phoenix or death and then surviving attackers' and defenders' reactions. Keep `absorbed` and `lost` separate. Lifesteal uses only lost HP.

For a missing hurt sound, inspect `PaperArena.hit → Effects.hit` first. For a missing damage event, inspect the hit gates and `Combat.impact`. Compare with [HitResolutionTest](../src/test/java/moe/vespera/augmentbrawl/core/HitResolutionTest.java).

## Recover safely

- Save each player's state before applying the kit. Restore on exit, shutdown or a failed start. Preserve the journal on a failed restore so reconnect or `/ab restore` can retry.
- `ArenaWorld` checks ownership of the dedicated world. Keep its marker, collision map and temporary terrain ledger consistent. Clean up on round exit, including early stops.
- `Reports.record` snapshots completed non-practice results on the main thread. Background I/O writes JSON under `results/`. Keep Bukkit objects out of the worker. No external database is required.
