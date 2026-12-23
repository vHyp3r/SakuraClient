# Bedrock host

Bedrock has no mod loader that runs Java. A native host carries `BedrockBridge`
(`platform-bedrock`), so the Java module code can run on Bedrock. This file lists what the host
must provide.

The target version is 1.21.50 (see `gradle.properties`). The newer reference clients (Frost
1.21.82, Solstice 1.21.70, Lexical 1.21.2) show the same shape. No code from them is used here.

## Host shapes

- **Native injector.** A DLL (Windows) or `.so` (Android) loaded into the game process. It reads
  and writes game memory and hooks the game loop and render loop. Good for combat modules.
- **RakNet proxy.** Sits between the client and the server. It reads and writes game packets. Good
  for anarchy block actions.

Both shapes implement `BedrockSession` and hand it to `BedrockBridge`:

| Session call | What it must do |
|---|---|
| `version()` | Return `"1.21.50"` |
| `tick()` | Call once per game tick, before modules run |
| `ping()` | Return the connection round-trip time in ms |
| `send(channel, payload)` | Send a payload on the `sakura:` channel |

The host is native and the bridge is Java. One small call layer (JNI, or a local socket) lets the
host call the bridge and the bridge call back into the host.

The parallel `native-bedrock/` project contains C++17 versions of the Bedrock module packs and a
native `ClientBridge` contract. It builds independently, but it does not yet implement the game
hooks, packet layer, or host ABI described below. A native host must implement that contract
before the C++ modules can run in-game.

`BedrockBridge` today overrides only 5 methods (`setRotation`, `placeBlock`, `breakBlock`,
`entities`, `sendPacket`). The other `ClientBridge` methods still throw. They need overrides too,
backed by the host calls below.

## State the host must read

### Player
- Position and velocity.
- Yaw and pitch (rotation).
- On ground, sneaking, sprinting, moving (move input or held keys).
- Health in half hearts.
- Selected hotbar slot.
- Active status effects.
- Dimension.
- Reach value (client-side limit; see "Rules").

### World
- Block source: block id, solidity and collision shape at `(x, y, z)`. Used by `hasSupport`,
  `placeBlock` and `breakBlock`.
- Actor list for the loaded level: id, name, type, position, velocity, health, alive flag, and
  whether it is a player. Used by `entities` and `crosshair`.
- Block raycast for `lineOfSight`.
- Chunk and sub-chunk data for later block ESP and scaffold checks.

### Inventory
- Hotbar slots 0..8, offhand, four armour slots, and the main inventory.
- Item identifier (for example `minecraft:diamond_sword`), count, and durability.
- These feed `selectedSlot`, `selectSlot`, `count`, `findSlot`, `useSlot`, `swapOffhand` and
  `armorDurability`.

### Network and timing
- Send and observe packets (see next section).
- Frame counter for `fps`.
- Tick scale for `setTimerMultiplier`.
- Connection state and disconnect event.

### Screen
- Render hook with text, rect, outline, 3D box, item icon, text width, screen size. This feeds
  `HudRenderer` when the bridge gets a drawing layer. No current Bedrock module needs it.

## Packets

### Client to server (host sends)

| Packet | Used for |
|---|---|
| `PlayerAuthInput` | Pos, move vector, rotation, and input flags (sneak, sprint, jump). Silent rotation changes only this packet. Movement changes (sprint, sneak, jump) also go here. |
| `InventoryTransaction` (UseItemOn) | `placeBlock`. Needs block position, face, hotbar slot and item. |
| `InventoryTransaction` (UseItem) | `useItem` (pearl, food, crystal and anchor actions). |
| `PlayerAction` | `breakBlock` (`START_BREAK` / `STOP_BREAK`). |
| `MobEquipment` | `selectSlot` (hotbar) and `swapOffhand` (offhand slot). |
| `Interact` | `attack` (attack action) and interact. |
| `Animate` | `swing`. |
| `Text` | `sendChat`, and `sendPacket` on the `sakura:` channel. |

### Server to client (host listens or reads)

| Packet | Gives the host |
|---|---|
| `AddPlayer`, `AddActor`, `RemoveActor` | Entity list and spawn/despawn. |
| `PlayerList` | Name and UUID mapping. |
| `SetActorData`, `SetEntityData` | Health, flags, held item metadata. |
| `MoveActorAbsolute`, `MoveActorDelta`, `SetActorMotion` | Entity position and velocity. |
| `MobEquipment` | Confirmed held slot and offhand item. |
| `InventoryContent`, `InventorySlot` | Inventory state and server corrections. |
| `UpdateBlock`, `LevelChunk`, `SubChunk`, `NetworkChunkPublisherUpdate` | Block state and chunk data. |
| `ChangeDimension` | Dimension change. |
| `Text` | Chat. |
| `Disconnect`, `PlayStatus` | Connection end (needed by AutoReconnect later). |
| `ClientStartItemCooldown` | Item cooldowns. |
| `UpdateAbilities`, `AdventureSettings` | Fly and movement permission checks. |

A native injector can read much of this state from game memory instead of the packet stream.
Read it from the same snapshot each tick so the modules see one version of the world.

## Bridge method map

| `ClientBridge` call | Host action |
|---|---|
| `position`, `eyePosition`, `rotation` | Read player fields. |
| `setRotation(r, silent)` | Write `r` into `PlayerAuthInput` only when `silent` is true. Also move the camera when false. |
| `onGround`, `sneaking`, `sprinting`, `moving`, `health`, `dimension` | Read player/level fields. |
| `setSneaking`, `setSprinting` | Set input flags in `PlayerAuthInput` and the local flags. |
| `jump` | Set the jump input flag for one tick. |
| `reach`, `setReach` | Keep a client-side value and limit the host's own checks. Bedrock has no vanilla reach field. |
| `disconnect` | Close the connection and return to the main menu. |
| `entities(radius)` | Filter the actor list by distance and build `EntityRef` rows. |
| `crosshair(maxDistance)` | Raycast from the eye along the rotation to the nearest actor. |
| `hasSupport(fwd, side)` | Read the block under the player position plus offsets. |
| `lineOfSight(from, target)` | Block raycast between the two points. |
| `selectedSlot`, `selectSlot` | Read/set the hotbar slot; send `MobEquipment`. |
| `count`, `findSlot` | Scan inventory items by identifier. |
| `useSlot(slot, toOffhand)`, `swapOffhand(itemId)` | Move the item and send `InventoryTransaction` or `MobEquipment`. |
| `swing` | Send `Animate`. |
| `attack(target)` | Send `Interact` with the target's runtime id. |
| `useItem` | Send `InventoryTransaction` (UseItem). |
| `placeBlock(x, y, z, face)` | Send `InventoryTransaction` (UseItemOn). |
| `breakBlock(x, y, z)` | Send `PlayerAction` start/stop break. |
| `sendChat(msg)` | Send `Text`. |
| `sendPacket(channel, payload)` | Send `Text` with the channel prefix. |
| `setTimerMultiplier(m)` | Scale the client tick step. The server may correct it. |
| `fps`, `ping` | Read frame counter and connection round-trip. |
| `armorDurability`, `effects` | Read armour items and the status effect list. |
| `setZoom(m)` | Multiply camera field of view. |
| `notify(msg)` | Chat line or on-screen toast. |
| `hud` | Return a `HudRenderer` backed by the render hook. |

## Rules

1. **One tick, one snapshot.** Update the host state first, then call `session.tick()`, then apply
   queued module changes at the end of the tick. Do not read a field and send a packet from two
   threads.
2. **Send on the game thread.** The packet send path is not thread safe.
3. **One `PlayerAuthInput` per tick.** Merge position, move vector and rotation into one packet.
4. **Silent rotation only touches `PlayerAuthInput`.** The local camera must stay still. When the
   server sends back a correction, restore the server-side position but keep the module angle.
5. **Do not send block actions while a container screen is open.** The server rejects them and may
   flag the client.
6. **Version-specific data stays in the host.** Offsets and signatures for 1.21.50 must be found for
   1.21.50. The reference clients cover other versions (1.21.2, 1.21.70, 1.21.82). Do not copy
   their tables.
7. **Reach and timer limits are visible.** The host owns the real limit. `setReach` and
   `setTimerMultiplier` are client-side requests. The server validates both and will punish
   blatant values. The anarchy build lines expect that.

## First milestone

Get a host that can support these calls, in this order:

1. Read player and world state: `position`, `rotation`, `onGround`, `health`, `sneaking`,
   `sprinting`, `selectedSlot`, `entities`, `fps`, `ping`.
2. Send: `setRotation` (silent and normal), `swing`, `attack`, `sendChat`.
3. Send block and inventory actions: `selectSlot`, `useItem`, `placeBlock`, `breakBlock`,
   `swapOffhand`, plus `hasSupport`.
4. Read the rest: `moving`, `crosshair`, `lineOfSight`, `dimension`, `reach`, `effects`,
   `armorDurability`.
5. Add `setTimerMultiplier`, `setZoom` and a `HudRenderer` after that.
