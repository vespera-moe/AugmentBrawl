# Player and host guide

**English** · [한국어](ko/play.md)

[Guides](README.md) · [Augments and settings](reference.md) · [Balance](balance.md)

## Installation and permissions

Use Paper 1.21.11 and Java 21 on a server whose operator has accepted the [Minecraft EULA](https://www.minecraft.net/eula). Stop the server before putting the JAR in `plugins/`. Start Paper and check the ready message. Creating the arena world can delay the first match.

- Players have `brawl.play` by default. Open the menu with `/ab` or `/augmentbrawl`.
- `brawl.host` controls settings, team assignments, starts and stops. `brawl.admin` also allows practice and configuration reloads. Both default to operators.
- A running regular match is closed to new entrants. Leaving with `/ab leave` or disconnecting ends participation for that match. If automatic restoration fails, run `/ab restore` outside the match.

## First match

| Mode | Steps |
| --- | --- |
| Solo practice | In an empty lobby, an admin runs `/ab practice`. Pick once and try attacks against a stationary target for up to 600 seconds. |
| Three-way free-for-all | Set `/ab set teams 0`. All three run `/ab join`. The host runs `/ab start`. |
| Two vs two | `/ab set teams 2` → everyone joins → `/ab team 1` or `/ab team 2` → `/ab start` |
| One vs three | Use two teams and `/ab set unbalanced 1`. Assign at least one player to each team. |
| Host assignment | `/ab set team-mode 2` then `/ab assign PlayerName 1`. Use `/ab shuffle` to balance and lock assignments. |
| Check or end | `/ab status` reports the state. Hosts can use `/ab stop`. Practice and aborted matches stay out of regular statistics. |

Use the button below a card to reroll its slot. Fight with sword, bow and snowballs. By default `F` and `Shift+F` trigger active cards in acquisition order. Press jump again in midair to spend extra jumps. Check your build with `/ab list` or right-click the star in slot nine.

**Bow timing.** On level ground, aim at the center of a stationary opponent’s torso. Try a half-second draw at 10 blocks, three quarters of a second at 15 blocks and a full second at 20 blocks. At 25 blocks, aim higher. Lead a moving target. See [bow speed and damage](balance.md#bow-speed-and-damage).

## Practice drills

Use the Korean name without spaces, even on an English client. Run each command separately after combat starts. Skip cards already owned. Use `/ab stop` and `/ab practice` to isolate a new test.

| Test | Commands | Expected result |
| --- | --- | --- |
| Giant’s Heart | `/ab give 거인의심장` | Land a fully charged hit on the ground. With no other modifiers, 157 max HP adds 7.85 to the sword’s 12 damage. Wait 2.5 seconds for the next heavy hit. |
| Return | `/ab give 되감는활시위` | A fully drawn arrow returns after 20 blocks in open space. After the last hit it pauses for 0.2 seconds. Sidestep to steer it back. |
| Returning rockets | `/ab give 되감는활시위`, `/ab give 폭죽전문가` | Fully draw the bow and hit a target. A small shard returns after the burst. Shoot into open space to see the intact rocket turn back at 20 blocks. |
| Breach | `/ab give 돌주먹`, `/ab give 폭죽전문가` | Strike a cracked stone brick with a fully charged sword or hit it with a rocket. Each breaks one block. The next shot can pass through. |
| Pursuit | `/ab give 붉은추격`, `/ab give 연속발도` | Land three sword hits in four seconds. Sprint at the bleeding target. After a sprint hit, move forward and swing into open air to dash. |
| Sleep | `/ab give 졸음깃` | A fully drawn shot puts the target to sleep after 0.7 seconds. Damage wakes it. |
| Size | `/ab give 축소엔진` | Check the lower eye level and smaller hitbox with F3+B. |
| Approach | `/ab give 돌파전선` | Sprint three blocks towards a visible enemy with your sword drawn. A moving ring reduces incoming damage from distant arrows and sword waves for two seconds. |
| Sightline | `/ab give 기관총`, `/ab give 부채꼴활`, `/ab give 폭죽전문가` | Hold and release the bow. Check the clear center and a second player’s fireworks view, then turn after firing. |
| Landing | `/ab give 두번째발판`, `/ab give 유성착륙` | Drop at least two blocks. Enemies within four blocks take three damage per block, up to 30. Cooldown is six seconds. |
| Speed | `/ab give 민병대` | Wait three seconds after spawning or losing HP. Attacking or losing only shield retains the 30% speed boost. |
| Terrain | `/ab give 눈길개척자`, `/ab give 벌꿀장화` | Snowball paths freeze for four seconds. Sprinting leaves honey for three seconds. Compare allied and hostile jumps. |
| Reach | `/ab give 반블록의차이`, `/ab give 한칸너머` | Check 4.5-block reach and slower charging. Add `/ab give 태엽풀린검` to test the interval per enemy. |

To give another player Arrow Rain, replace `PlayerName` in `/ab give PlayerName 화살비` with their username. The stationary target never initiates an attack. Test damage reactions and friendly protection with other players.

## Display and sound

Ten hearts and a number show HP. Blue diamonds indicate shields. Visible opponents and practice targets within 24 blocks have overhead bars with a short yellow trail for lost HP. Shield damage alone leaves no trail.

With the pack, cooldown icons above the hearts show seconds remaining and brighten in place when ready. More than ten icons rotate pages every three seconds. See `/ab list` for target-specific limits and effects waiting for another round.

Without the pack, a bar at the top shows cooldowns by name. At four or more timers it switches to short Korean labels, up to six per page. For example, `태엽` means Unwound Sword and `폭죽` means Fireworks Expert. Check `/ab list` for full names.

Arrows point along their flight path even without the resource pack. In practice, use `/ab give 마법공학` and swing your sword at the target. If the blade wave takes HP, the target flashes red and players nearby hear a hurt sound. The wave does not knock the target back.

Particles from your own shots thin out near the crosshair. In a crowded fight, use `/ab fx` to simplify effects on your screen. Danger markers remain visible. Run it again to restore full effects. `/ab sound 35` sets volume to 35%, `/ab sound 0` mutes effects and `/ab sound 100` restores them.

## Upgrading to 2.0.5

From 2.0.3 or 2.0.4, stop Paper, back up the plugin folder and replace the JAR. Restart with the same settings and icon pack.

### Upgrading from 2.0.2 or earlier

Stop Paper, back up the plugin folder and replace the JAR. When the plugin upgrades the old tank settings, it saves the original `augments.yml` as `augments-before-tank.yml`. Review the [changed settings](patches.md#upgrade-2-0-3) and update the optional pack and its hash together. Upgrading from 1.x creates a separate arena world and leaves the old one on disk. If you roll back, restore the matching catalog, JAR and pack together.

## Resource pack

Host `AugmentBrawl-Icons-2.0.5.zip` where clients can reach it. Replace the example host in `server.properties`, keep the path and pack ID, and calculate SHA-1 from the actual ZIP.

```properties
resource-pack=https://example.org/augmentbrawl/icons.zip
resource-pack-id=3d36ef44-8bdb-56e1-ad1b-af258f52f962
resource-pack-sha1=8cc7155c52da50830aa79e093ef2e98d90ac119e
require-resource-pack=false
```

Restart after editing `server.properties`. For local play with `server-ip=127.0.0.1` the plugin serves `http://127.0.0.1:25566/augmentbrawl/icons.zip`. Remote clients need an externally reachable host.

Declining the pack keeps vanilla icons. After a successful download, toggle the custom set with `/ab icons`. For download problems, compare the hosted ZIP with `brawl-icons.zip` inside the JAR.
