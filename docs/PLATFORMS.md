# Platform notes

Both platform projects are shapes. They compile, but every bridge method that needs the game
throws `UnsupportedOperationException("Not wired to ... yet: ...")`. That is on purpose: a half
finished port must fail loudly, not do nothing.

## Java Edition - `platform-java`

1. Add Fabric Loom to `platform-java/build.gradle.kts`. The comment at the top of that file has
   the plugin and dependency lines for 1.21.4.
2. Add a `fabric.mod.json` and a `ClientModInitializer`.
3. In the mod initializer:

```java
SakuraClient client = new SakuraClient(new JavaBridge(player, world));
client.installAll(io.sakura.subseries.legit.Catalogs.all());
client.installAll(io.sakura.subseries.ghost.Catalogs.all());
client.installAll(io.sakura.subseries.modern.java.Catalogs.all());
client.start();
```

4. Mixins to add:
   - `MinecraftClientMixin`: call `client.tick()` from `tick`, and `client.frame()` from `render`.
   - `KeyboardMixin`: call `client.key(key)` on a key press.
   - `ChatScreenMixin`: call `client.chat(message)` on send.
   - `ClientPlayerInteractionManagerMixin`: call `client.modules().postAttack(client.context())`
     after an attack, so WTap, DTap, AutoCombo and LungeSwap react.
   - `ClientPlayNetworkHandlerMixin`: call `AutoReconnect.onDisconnect()` on a disconnect.
5. Fill the methods in `JavaBridge`. The comments name the game call for each one.

## Bedrock Edition - `platform-bedrock`

Bedrock has no mod loader that runs Java code. A host has to carry the bridge. Two shapes work:

- **Native injector** (Onix style). A launcher loads a native library into Minecraft for Windows
  or Android. The library owns the game loop and calls into the Java side for every bridge method.
- **Proxy** (RakNet level). The proxy reads and writes game packets. It answers the bridge from
  the packet stream. This shape fits anarchy servers best, because placing and breaking blocks
  already goes through packets.

The host implements `BedrockSession` (send a payload, tick, ping, version) and hands it to
`BedrockBridge`. Everything else is the same as Java.

## What the bridge must get right

| Method | Java | Bedrock |
|---|---|---|
| `setRotation(r, true)` | Look packet only, camera untouched | `PlayerAuthInput` only, camera untouched |
| `placeBlock` | `PlayerInteractBlockC2SPacket` | `InventoryTransaction`, UseItemOn |
| `breakBlock` | `PlayerActionC2SPacket` | `PlayerAction`, START_BREAK |
| `swapOffhand` | `ClickSlotC2SPacket`, button 40 | `MobEquipment`, slot = offhand |
| `setTimerMultiplier` | scale the tick delta | scale the client tick step |
| `sendPacket` | `CustomPayloadC2SPacket` on `sakura:<name>` | text packet on the same channel |
