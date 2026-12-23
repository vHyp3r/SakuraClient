# Sakura SubSeries

Six build lines of a Minecraft client, kept in one repository of their own and apart from the
main Sakura client.

| Build line | Edition | Risk ceiling | Aimed at |
|---|---|---|---|
| Sakura Legit | Java + Bedrock | none | any server |
| Sakura Ghost | Java + Bedrock | medium | any server |
| Sakura BlatantAnarchy Bedrock | Bedrock | blatant | 2b2tpe.org, 2b2tmcpe.org, cpe.ign.gg |
| Sakura BlatantAnarchy Java | Java | blatant | 2b2t.org, constantiam.net |
| Sakura BedrockModern | Bedrock | high | sword, crystal, mace, cart fights |
| Sakura JavaModern | Java | high | sword, crystal, mace, cart fights |

The risk ceiling is enforced in code. A Legit build cannot load a module above risk `NONE`, and a
module whose build line does not run on the current edition is never ticked.

## Layout

```
core/                    module system, settings, config, keybinds, HUD, command line
modules-legit/           8 modules, no unfair advantage
modules-ghost/           7 modules, silent help
modules-anarchy-bedrock/ 12 modules for Bedrock anarchy servers
modules-anarchy-java/    12 modules for Java anarchy servers
modules-modern-bedrock/  13 combat modules for Bedrock
modules-modern-java/     13 combat modules for Java
native-bedrock/          C++17 Bedrock module port and native bridge contract
platform-java/           bridge for Java Edition (Fabric shape, needs the Minecraft classpath)
platform-bedrock/        bridge for Bedrock Edition (needs an injector or proxy host)
selftest/                runs everything against a fake game, and a console client
docs/                    architecture, module list, porting notes
```

Every module talks to the game through one interface, `core/platform/ClientBridge.java`. That is
why one module file works on both editions, and why the module logic runs in a test with no game.

## Build

Plain javac, no network:

```
./build.sh
```

Self test output ends with `ALL CHECKS PASSED`, or it exits with 1.

Console client, no game needed:

```
./build.sh console JAVA
./build.sh console BEDROCK
```

The Bedrock C++ modules can be compiled independently (no game SDK or host required):

```
cmake -S native-bedrock -B native-bedrock/build
cmake --build native-bedrock/build
ctest --test-dir native-bedrock/build --output-on-failure
```

`native-bedrock` mirrors the two Bedrock Java module catalogs in C++17. Its `ClientBridge`
interface is a contract for a future native host; compiling these modules does not connect them
to Minecraft. A host should pass its bridge to `set_enabled(false, &bridge)` so modules that
change reach or timer scale can restore those values. The existing Java module path and its
`platform-bedrock` bridge shape remain intact.

Gradle, needed once you add the Minecraft dependency:

```
./gradlew build
```

## State of the code

- The framework is complete and tested: registration, risk and target checks, settings, config
  save and load, keybinds, chat commands, HUD drawing calls, tick and render loop.
- Every module file is written, with its settings and its tick logic.
- `platform-java` is wired to a real Fabric 1.21.4 mod: Loom build, `fabric.mod.json`, two mixins,
  and a `JavaBridge` that calls real game classes for movement, rotation, attack, inventory, chat
  and HUD. Some bridge methods are still stubs for now (`useItem`, `placeBlock`, `breakBlock`,
  `sendPacket`, `hasSupport`, `entities`, `setZoom`, `ping`) and need in-game verification.
- `platform-bedrock` is still a **shape, not a working port**. Each method that needs the game
  throws `UnsupportedOperationException` with its own name, so nothing pretends to work.
- Only one edition runs at a time. The module list is filtered by target.

## Before you use this on a server

Every server in the anarchy table bans most of these modules. Use them where the server allows
them, and read the rules of the server you join. Nothing here hides itself from staff.
