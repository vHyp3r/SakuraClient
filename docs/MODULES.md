# Module list

65 modules in six build lines. Risk runs from `NONE` to `BLATANT`. The ceiling of each build line
is enforced in code.

## Sakura Legit - Java + Bedrock - ceiling NONE

No unfair advantage. Display, camera and input comfort only.

| Module | Category | What it does |
|---|---|---|
| ToggleSprint | Movement | Holds sprint while you walk |
| FpsDisplay | HUD | Shows the frame rate |
| Coordinates | HUD | Shows X, Y, Z and the Nether position |
| Keystrokes | HUD | Shows the movement keys |
| ArmorHud | HUD | Shows armour durability left |
| PotionTimers | HUD | Shows potion effects and time left |
| Zoom | Render | Zooms the camera while the key is held |
| ComboCounter | HUD | Counts hits in a row |

## Sakura Ghost - Java + Bedrock - ceiling MEDIUM

Silent help. Built to stay inside what a good player can do.

| Module | Category | Risk | What it does |
|---|---|---|---|
| Hitboxes | Render | LOW | Draws entity hitboxes |
| AimAssist | Combat | MEDIUM | Slowly pulls the aim to a target, silent by default |
| AutoClicker | Combat | MEDIUM | Clicks on a rate with timing spread |
| FastBridge | Movement | MEDIUM | Sneaks at the block edge only |
| SafeWalk | Movement | MEDIUM | Sneaks near a drop |
| WTap | Combat | MEDIUM | Drops sprint for a moment on a hit |
| DTap | Combat | MEDIUM | Stops and restarts sprint quickly on a hit |

## Sakura BlatantAnarchy Bedrock - Bedrock - ceiling BLATANT

For 2b2tpe.org, 2b2tmcpe.org, cpe.ign.gg and other Bedrock anarchy servers.

| Module | Category | What it does |
|---|---|---|
| KillAura | Combat | Attacks the closest entity in range |
| Surround | Combat | Places blocks around your feet |
| AutoTrap | Combat | Boxes the closest player in |
| HoleFiller | Combat | Fills one block holes near you |
| Scaffold | Movement | Places blocks under you while you walk |
| NoFall | Movement | Removes fall damage |
| AntiVoid | Movement | Catches you below a set height |
| AutoLog | Misc | Leaves the server at low health |
| ChunkFinder | World | Counts the chunks you visited |
| Speed | Movement | Raises movement speed |
| Timer | Misc | Scales the tick speed |
| Phase | Movement | Moves you through blocks |

## Sakura BlatantAnarchy Java - Java - ceiling BLATANT

For 2b2t.org, constantiam.net and other Java anarchy servers.

| Module | Category | What it does |
|---|---|---|
| KillAura | Combat | Faces and attacks the closest player |
| Surround | Combat | Wraps your feet in obsidian |
| AutoTrap | Combat | Places obsidian around the closest player |
| HoleFiller | Combat | Fills the holes near you |
| AutoCity | Combat | Breaks the surround of a trapped player |
| Scaffold | Movement | Places blocks under you while you move |
| NoFall | Movement | Sends the ground flag while falling |
| AntiHunger | Player | Hides the sprint and jump flags |
| ChunkFinder | World | Counts the chunks you visited |
| AutoReconnect | Misc | Reconnects after a disconnect |
| Speed | Movement | Raises movement speed |
| Timer | Misc | Scales the tick speed |

## Sakura BedrockModern and Sakura JavaModern - ceiling HIGH

The same 13 modules in both, one file each per edition. Sword, crystal, mace and cart fights.

| Module | Category | What it does |
|---|---|---|
| AutoCrystal | Combat | Places crystals by a target and detonates them |
| AutoHitCrystal | Combat | Detonates a crystal only when it is on the target |
| AnchorMacro | Combat | Places, charges and detonates a respawn anchor |
| AutoMace | Combat | Swings the mace while you fall |
| LungeSwap | Combat | Swaps to a sword after a mace lunge |
| AutoCombo | Combat | Jumps on a rhythm for critical hits |
| TriggerBot | Combat | Hits the entity under the crosshair |
| Reach | Combat | Extends attack reach |
| Hitboxes | Render | Draws entity hitboxes |
| AutoTotem | Inventory | Keeps a totem in the off hand |
| LegitInvTotem | Inventory | Totem swap with a human delay |
| KeyPearl | Player | Throws a pearl on the key press |
| AutoBowBoost | Movement | Shoots a bow down for the boost |

## What each module still needs

Each module has its settings and its logic written against `ClientBridge`. The work left is on the
platform side: `platform-java` and `platform-bedrock` have to fill in the bridge methods they call
(`placeBlock`, `attack`, `setRotation`, `findSlot`, `sendPacket` and so on). See
[PLATFORMS.md](PLATFORMS.md).
