# Gameplay changes

[Workflow](README.md) · **English** · [한국어](ko/gameplay.md) · [State ownership](architecture.md)

## Change a card without breaking existing worlds

1. In [Augment](../src/main/java/moe/vespera/augmentbrawl/core/Augment.java), keep the internal key stable. The prefix selects the grade (`S`, `G`, `P`). Append new cards. The cooldown font uses enum order. Choose the Korean name, kind, defaults and template together. Use unique names that also work without spaces in practice commands.
2. Check units and safe ranges in `Tuning.set`. Read counts with `count`, fractions with `pct`, time with `ticks` or `cd`. Keep host options in `Option` and cross-option checks in `Rules`. Trace settings from the menu or command through `Settings` to the next match.
3. Keep existing `config.yml`, `augments.yml` and presets usable. Migrate only recognized formats, retain host overrides and validate the complete result before replacement. Back up the original catalog before rewriting via `LocalFiles`. Cover missing keys, custom values, invalid files and a second reload in `StorageTest`.
4. In [reference-en.txt](../tools/reference-en.txt), use `ID|Name|Effect` for cards and `ENUM_NAME|Label|Choice|Choice` for options with choices. Use names in prose. Update both languages, including the affected examples, then run `./gradlew writeReference` and `./gradlew verifyReference`. Edit the inputs to these generated tables.
5. Review [PackArt](../src/icons/java/PackArt.java), `CooldownArt` and the shared `CooldownFont` for each new icon. Run `./gradlew packIcons`, inspect `build/icons/icons.png` and refresh [the preview](../docs/images/augments.png) if it changed. Verify the icon, menu item and timer refer to the same card.

For a pick, `Game` draws one grade shared by all players. Each `Draft` shuffles the enabled, eligible cards for that player once. Up to three cards are visible. Each slot can reroll once while the pool lasts. `Loadout` prevents duplicates and limits actives to two, on F and Shift+F. Test depleted pools, ownership caps and timeout picks. Revisit count assertions in `CatalogTest`, `DraftTest` and `CooldownTest` when the catalog changes.

## Combat and projectiles

- Decide when the effect expires using the [lifetime table](architecture.md). Define the trigger precisely. A swing, a direct hit, shield absorption and HP loss are distinct events. Use `WeaponHits` for direct weapon bonuses, `Defenses` for mitigation, `OnHit` for reactions and `Techniques` for its special actions. Route damage through `Combat`. Test allies, spawn protection, lethal damage and chained triggers.
- Keep projectile collision in `Flights`. Sweep the travelled segment against blocks and players. Preserve firing position, owner, `Path` and `Volley` where relevant. Test outbound, reflected and returning hits separately. `ArrowRain` handles falling projectiles. `ArrowVisuals` handles their appearance.
- As a regression case, equip Rewinding Bowstring and Fireworks Expert. A spent rocket returns as a shard. It can deal return damage but cannot explode again. Check the impact point, hit count, visual model and discarded tasks after a round ends.

## World and client

- Match `ArenaWorld` geometry with `Terrain` and `CollisionGrid`. Track temporary blocks with `GroundEffects` and `TerrainLedger`. Check overlaps, early removal, ally views, collisions and restoration. Allow a player overtaken by the shrinking border to move back inside via `Arena.constrain`.
- Keep `Cooldown` and `Readout` tied to game state. Verify `Hud`, `CooldownHud` and health bars with the pack accepted and declined. Check the last tick before expiry, the ready state and respawn. For the six-timer text bar, give each timer a distinct Korean label of up to three syllables in `CooldownHud.timerName`.
- Compare the shooter, target and a bystander. `ShotSight` protects the shooter's view. `EffectAudience` budgets rendering per viewer and reserves room for warnings. Respect personal `/ab fx` and `/ab sound` settings in `Feedback`. Test both levels, including a crowded fight. `CrowdTest` measures server-side work. Measure frame rate on a client.
- In an isolated Paper session, try `/ab practice`, `/ab give 되감는활시위`, `/ab give 폭죽전문가`, fire at the dummy, then `/ab stop`. Check restoration of equipment and the arena. Use another client for team interactions.
