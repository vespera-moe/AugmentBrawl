# AugmentBrawl patch notes

**English** · [한국어](ko/patches.md) · [Play guide](play.md) · [All augments](reference.md) · [Balance and settings](balance.md)

[2.0.5](#v2-0-5) · [2.0.4](#v2-0-4) · [2.0.3](#v2-0-3) · [2.0.2](#v2-0-2) · [2.0.1](#v2-0-1) · [2.0.0](#v2-0-0) · [1.8.3](#v1-8-3) · [1.8.2](#v1-8-2)

Each entry uses the defaults for that release. Public releases start at 1.8.2. These releases run on Paper 1.21.11 and Java 21.

<a name="v2-0-5"></a>

## 2.0.5 · Easier bow shots at midrange

2026-12-23 · [Release and downloads](https://github.com/vespera-moe/AugmentBrawl/releases/tag/2.0.5)

**Aim at the center of a stationary opponent’s torso from 15 blocks away and draw for 0.75 seconds.** On level ground, a shot that used to fall short now connects. It still deals 8.25 base damage.

- Fully drawn arrows now travel **3.2 blocks per tick**, up from 2.8, and still deal 12 base damage. Partial draws gain speed in proportion to draw time. You still need to aim higher at long range.
- Arrows fired by **Machine Gun** and arrows returning with **Rewinding Bowstring** travel at the same speeds as before. **Wind Fletching** still adds 30% to launch speed.
- The collection and practice command suggestions show augment names. In practice, type the Korean name without spaces, as in `/ab give 되감는활시위` for Rewinding Bowstring. Existing commands still work.
- Without the pack, four or more cooldowns use short names such as `태엽` for Unwound Sword and `폭죽` for Fireworks Expert. Use `/ab list` for full names and details.

**Upgrading from 2.0.4**

Stop Paper, back up the plugin folder, replace the JAR and restart. Keep your settings and icon pack. Starting with this release, use GitHub’s built-in source downloads in place of the separate source ZIP.

<a name="v2-0-4"></a>

## 2.0.4 · Follow the shard after a rocket bursts

2026-12-18 · [Release and downloads](https://github.com/vespera-moe/AugmentBrawl/releases/tag/2.0.4)

**A rocket that has already exploded now comes back as a small shard.** Watch the purple trail to line up the return hit.

- With **Rewinding Bowstring** and **Fireworks Expert**, a fully drawn shot that hits a player or a wall bursts once. The fragment can still hit enemies on the way back.
- If the rocket reaches 20 blocks without hitting anything, it turns around intact. It can still explode on its first collision, even on the way back.
- The return still deals 55% of the original direct hit. Your own rocket and its blast leave you and your teammates unharmed.

**Upgrading from 2.0.3**

Stop Paper, back up the plugin folder, replace the JAR and restart. Keep your current settings and icon pack. The pack is identical to 2.0.3.

<a name="v2-0-3"></a>

## 2.0.3 · Turn extra health into a harder hit

2026-12-18 · [Release and downloads](https://github.com/vespera-moe/AugmentBrawl/releases/tag/2.0.3)

**Giant’s Heart turns extra health into a heavier sword hit.** With this card alone, you start at 157 HP. A fully charged strike with both feet on the ground deals **19.85 damage** before defenses, up from 14. Add Growth Rings and that hit gets stronger as the match goes on.

- **Giant’s Heart** gives +57 max HP, up from +45. Its old +2 sword damage becomes a heavy hit worth 5% of your max HP on a 2.5-second cooldown. The 8% movement penalty stays. With Unwound Sword, land three grounded hits after the cooldown to trigger it.
- **Growth Rings** grants +6 max HP for your first kill or assist each regular round. After that, kills grant +3 and assists +2. A kill, an assist and another kill add up to **+11 max HP**. There’s no cap or instant heal. You keep the bonus through respawns and into overtime, when growth stops.
- **Oak Heart** gives +34 max HP, up from +26. When a direct arrow costs you HP, your movement speed goes from −4% to +12% for 2.5 seconds. Use the burst to close the gap. It can trigger once every 9 seconds.
- **High Ground Hunter** replaces Uppercut. Hit an enemy at least one block above you for **20% more direct sword or bow damage**. Arrows compare your feet at release with the target’s feet at impact. Jumping off a ledge after shooting won’t increase the damage.

| Defensive augment | Before | Now |
| --- | ---: | ---: |
| Extra Layer · max HP | +14 | +18 |
| Walnut Shell · shield | 9 | 12 |
| Wool Coat · damage reduction on repeat hits from the same enemy within 2 seconds | 12% | 16% |
| Last Button · shield at 40% HP or less | 16 | 22 |

**Upgrading from 2.0.2**

Stop Paper, back up the plugin folder and replace the JAR. If you host the optional icon pack, **update the ZIP and its SHA-1 together** before restarting so players see the new High Ground Hunter icon.

<a name="upgrade-2-0-3"></a>

**What happens to `augments.yml`?** The first upgrade from 2.0.2 saves the original as `augments-before-tank.yml`. Disabled cards stay disabled. Values matching the previous defaults move to the new ones. Compatible custom values carry over.

- High Ground Hunter uses `gap` and `bonus`. The old `lift` and `cd` settings for Uppercut no longer apply.
- Growth Rings splits `hp` into `kill` and `assist`. A custom rate fills both fields unless you already set them separately.
- Giant’s Heart replaces `attack` with `ratio`, `hits` and `cd`. Check the [new defaults](reference.md) if you tuned sword damage.

<a name="v2-0-2"></a>

## 2.0.2 · More time to pick and stronger rewards for a full charge

2026-12-17 · [Release and downloads](https://github.com/vespera-moe/AugmentBrawl/releases/tag/2.0.2)

**The default pick timer doubles from 15 to 30 seconds.** Once the round starts, waiting for your sword to recharge pays off more than it used to.

- **Sword timing.** With the default sword, a half-charged hit drops from 4.8 damage to **3**. A full charge still deals **12**. At zero charge the hit deals no damage. Unwound Sword keeps its own attack rhythm.
- **Arrow trails.** A brighter white trail makes ordinary shots easier to follow. Draw the bow all the way and a gold and white spiral follows the arrow as it leaves the bow.

| Sword charge | 2.0.1 | 2.0.2 |
| --- | ---: | ---: |
| 25% | 3 | 0.75 |
| 50% | 4.8 | 3 |
| 100% | 12 | 12 |

**Upgrading from 2.0.1**

Replace the JAR while Paper is stopped. Keep your world and the 2.0.1 icon pack. **Existing servers keep their saved timer.** Hosts can run `/ab set pick-seconds 30` in the lobby. For a lasting change, set `pick-seconds: 30` in `config.yml` before starting Paper.

<a name="v2-0-1"></a>

## 2.0.1 · Arrows point where they fly and blade hits are easier to read

2026-12-17 · [Release and downloads](https://github.com/vespera-moe/AugmentBrawl/releases/tag/2.0.1)

**You can see a returning arrow turn around.** Arrows now use Minecraft’s 3D model, so the tip points along the flight path even when a shot changes direction.

- Watch a fan of arrows spread, a deflected shot fly back or Arrow Rain fall from above. The model works without the optional pack. Rockets keep their firework model.
- **Hextech Blade** makes the target flash red and plays a hurt sound where the wave hits. A shield that absorbs the entire hit plays the shield sound. This works on practice targets too.
- Damage, hitboxes, knockback and immunity timing stay the same.

**Upgrading from 2.0.0**

Replace the JAR while Paper is stopped. Your settings, world and icon pack carry over. The bundled deployment tool also fixes a problem that could leave the icon pack unavailable after an update or rollback.

<a name="v2-0-0"></a>

## 2.0.0 · Break through cover and build around five new augments

2026-12-17 · [Release and downloads](https://github.com/vespera-moe/AugmentBrawl/releases/tag/2.0.0)

**That cracked wall can now become a firing lane.** Break one brick with a fully charged Stone Fist hit or a direct Fireworks Expert rocket. The next shot can pass through. Copper pillars stay standing, and the wall repairs itself at the end of the round.

The five new augments bring the total to **99**. They all use actions you already know.

- **Crimson Pursuit** makes an enemy bleed after three sword hits. Sprint toward them to close the gap faster.
- **Drowsy Quill** puts an enemy to sleep after a fully drawn shot. Damage wakes them.
- **Breakthrough** protects you from distant arrows and blade waves as you sprint toward an enemy with your sword drawn.
- **Shrink Engine** makes you smaller and harder to hit. Your eye level drops too.
- **Follow-up Slash** lets you dash after a sprint hit. Keep moving forward and swing into open air.

We reworked 16 augments and improved the cues for 41 others. Parry an incoming arrow with Clamshell, sidestep the second strike from Afterimage Sprint or preview how a pick changes your build. The five active skills still use the same two controls.

Thanks to [Seojun Yun](https://github.com/designed-re) for improving [line-of-sight checks](https://github.com/vespera-moe/AugmentBrawl/pull/1) and [collision detection](https://github.com/vespera-moe/AugmentBrawl/pull/2).

<details>
<summary>More changes to existing augments and terrain</summary>

- Stone Fist breaks a cracked stone brick with a fully charged sword strike. Fireworks Expert breaks one with a direct rocket hit. Each has a one-second cooldown. The rocket deals damage before the wall opens. Copper supports, floors and walkways stay intact. Broken blocks return at round end.
- Thick Soles braces you after you stand still. Long Stride rewards jumping from a ledge. Uppercut launches a target on the way up from a jump. Lantern Fairy waits until someone needs healing. Growth Rings grants 3 max HP for the first kill or assist of each regular round and 1 thereafter.
- Swat bees from Beehive with a sword or time a Clamshell swing to deflect a frontal arrow. Sidestep the second strike of Afterimage Sprint. Alley King requires a wall collision. Rewinding Bowstring pauses for 0.2 seconds after its last outgoing hit. Hidden Spring previews the placement. Flood Warning stores a wave for the next sword hit. Glass Bell and Chain Lightning count a rocket’s direct hit and simultaneous blast together.

</details>

**Upgrading from 1.x**

Stop Paper, back up the plugin folder and replace the JAR. Update the optional pack and its SHA-1 together. The arena gets a new world and the old world stays on disk.

The first upgrade saves `augments.yml` as `augments-before-2.0.yml`. Compatible custom settings and disabled cards carry over. The five new cards start enabled.

<a name="upgrade-2-0-0"></a>

**Changes to custom settings.** Thick Soles changes from 30% knockback resistance to 20% normally and 70% when braced. Retired settings include `speed` for Long Stride, `height` and `damage` for Uppercut, and `range` for Alley King. The new arena uses `arena-foundry-id`. Border widths remain 32, 48, 64 and 80 blocks.

<a name="v1-8-3"></a>

## 1.8.3 · English and Korean guides for all 94 augments

2026-12-17 · [Release and downloads](https://github.com/vespera-moe/AugmentBrawl/releases/tag/1.8.3)

**Looking up a card or setting up a match?** The guides now cover all 94 augments and 36 match settings in English and Korean. The game itself still uses Korean.

- **Players** can keep their builds. Card values, commands and controls are the same as in 1.8.2.
- **Server owners** can keep their settings, player data and icon pack. If you already installed 1.8.3, you’re up to date.

**Upgrading from 1.8.2**

Stop Paper, back up the plugin folder and replace the JAR. If your own plugin imports AugmentBrawl classes, update those imports to `moe.vespera.augmentbrawl` and rebuild. The Gradle group is now `moe.vespera`.

The republished 1.8.3 updated both guides and the build tools. The JAR, its signature and the icon pack are identical to the original 1.8.3 files.

<a name="v1-8-2"></a>

## 1.8.2 · First public release and a clearer view when firing

2026-12-17 · [Release and downloads](https://github.com/vespera-moe/AugmentBrawl/releases/tag/1.8.2)

**Start with the same sword and bow as everyone else.** Pick augments between rounds to decide what kind of fighter you become. Try a returning arrow with lifesteal or chain several jumps into a heavy landing.

- Play free-for-all or team matches with **2–16 players**, or practice solo. Choose from 94 augments across Silver, Gold and Prism.
- Your own arrows, snowballs, blade waves and fireworks leave fewer particles around your crosshair. Other players still see the full effects. Incoming attacks and danger warnings stay visible.
- Open `/ab` for the menu. For a group match, everyone runs `/ab join` and the host runs `/ab start`. An admin can try `/ab practice` alone.

**Installation**

Stop Paper, place `AugmentBrawl-1.8.2.jar` in `plugins/` and start the server. The optional resource pack adds icons and cooldowns. Players can join without a client mod.

<details>
<summary>How much clearer was the view? A three-player comparison</summary>

Rapid fan shots and fireworks obscured targets. Filter the shooter’s own effects within about two blocks of their eyes and inside a narrow cone along their current aim. Its radius is `0.18 + 0.055 × forward distance` blocks plus particle spread. Test the segments between trail endpoints too.

Nearby allies, enemies, incoming fire, summons and danger warnings retain their effects. Arrow models and hit detection remain unchanged. Near the crosshair, small side sparks preserve firework sound. Turning away allows full bursts again. No command, pack or tuning change is required.

### Three-client comparison

An isolated Paper 1.21.11 test counted particle packets, each potentially carrying multiple particles. Center counts include the near-eye area and aim cone. These measurements do not measure frame rate.

| Scenario | Viewer and region | 1.8.1 | 1.8.2 |
| --- | --- | ---: | ---: |
| Normal bow | Shooter center | 17 | 0 |
| Returning arrow | Shooter center | 135 | 0 |
| Blade wave | Shooter center | 58 | 0 |
| Five automatic fan shots with fireworks and return | Shooter center | 462 | 0 |
| Same burst | Shooter total | 1,191 | 801 |
| Same burst | Ally / enemy totals | 1,191 / 1,191 | 1,191 / 1,191 |
| Counterattack | Recipient total | 27 | 27 |
| Arrow rain and lightning warnings | Shooter total | 99 | 99 |

Cumulative damage stayed at 109.68 for the shooter, 36 for the opponent and zero for the ally. Field of view and graphics settings affect perceived visibility.

</details>

## Earlier development builds

### 1.8.1 · 2026-12-17 · Sword reach and speed

| Cards | Before | After | Retained |
| --- | --- | --- | --- |
| Half a Block | No penalty | `attackPenalty=10` | +0.5 reach |
| One Block Further | No penalty | `attackPenalty=20` | +1 reach and 15% more damage beyond three blocks |
| Both | 1.6 charges/s | 1.152 charges/s, down 28% | 4.5 reach |
| Both with Unwound Sword | 4 hits/s per enemy | 2.88 hits/s on average at maximum speed | 45% base damage and separate target intervals |

Speed penalties multiply. Migration fills missing penalty fields. Unwound Sword carries fractional ticks to the next eligible hit. See [worked examples](balance.md#reach-and-attack-speed).

### 1.8.0 · 2026-12-17 · Four ranged cards

The pool grew from 90 to 94 cards with 30 Silver, 32 Gold and 32 Prism. Grade weights stayed at 35/45/20. Given a Gold roll and full eligibility, the chance of seeing one specific Gold card in three initial offers changed from `3/30 = 10%` to `3/32 = 9.375%`. The same applies to Prism.

| Card | Initial tuning | Interaction |
| --- | --- | --- |
| Arrow Rain | 0.45s delay, radius 3, 15 arrows in three waves 0.2s apart, 4 damage per wave, 6s cooldown | First collision marks the target. Roofs block waves. Damage is per wave. |
| Hextech Blade | Range 12, 60% sword damage, 1.5s cooldown | Swing in the air to hit the first target. |
| Machine Gun | 45% maximum bow damage every 0.35s | Release ends firing. Rewinding Bowstring applies after one second of draw. |
| Fireworks Expert | 80% direct, 35% splash within 2.5 blocks | Explode only on first collision. Works with Arrow Rain. |

Migration adds missing entries. The resource pack gained four icons and cooldown displays.

### 1.7.0 through 1.4.3 · 2026-12-17

| Version | Change |
| --- | --- |
| 1.7.0 | Show remaining time for actives and passives above HP. Ready icons stay bright. Rotate pages every three seconds past ten slots. Cracked Bell separates shield and burst. |
| 1.6.0 | Expand hit, healing, summon, pick, overtime and result effects. Reserve warnings within per-viewer tick budgets of 64 packets and 320 particles, or 32 and 96 in reduced mode. |
| 1.5.0 | Honey Boots and Thorn Garden use real honey and berries. Owners and allies see safe honeycomb and flowers. Overlapping enemy fields still apply. Suppress duplicate berry damage. |
| 1.4.4 | Distinguish weak, charged and sprint hits by sound. Restore directional reactions while preserving damage calculations. |
| 1.4.3 | Check external pack ID, path, digest and download success before enabling icons. |

### 1.4.2 through 1.0.0 · 2026-12-16

| Version | Change |
| --- | --- |
| 1.4.2 | Storm Forecast strikes the warning point. Chain Lightning strikes the first target and arcs to others. Prevent fire and duplicate lightning damage. |
| 1.4.1 | Snow Trail leaves real ice below snowballs. Both sides slide. Each block reverts after four seconds. |
| 1.4.0 | Homeguard replaces wall running. Remove the three-block sprint, two-second duration and five-second cooldown. Gain 30% speed three seconds after spawning or HP loss. Shield damage preserves it. |
| 1.3.1 | Rewinding Bowstring now travels 20 blocks, up from 12. Return damage stays at 55%. Hits at the turnaround point register more reliably. Check the range in existing YAML files. |
| 1.3.0 | Display ten hearts, numeric HP and visible overhead bars within 24 blocks. HP loss leaves a trail for two ticks then fades over eight. |
| 1.2.0 | Add hit, trigger and phase sounds and particles with individual density and volume controls. |
| 1.1.1 | Fixed the missing arrow that prevented a second shot. Rewinding Bowstring now distinguishes outgoing and returning shots and plays a sound on recovery. |
| 1.1.0 | Introduce the optional local pack and a one-way world border. Allow reentry and deal 9% max HP every half second outside. |
| 1.0.0 | First playable build with 90 cards, free-for-all, teams, host controls, practice, saved results and optional icons. |
