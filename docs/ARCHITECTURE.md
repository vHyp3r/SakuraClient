# Architecture

```
platform (Fabric mixins / Bedrock host)
        |  implements ClientBridge
        v
   SakuraClient  -----> ModuleManager ---> Module (one file per feature)
        |                    |
        |                    +-- settings (Bool, Number, Mode, Key)
        +-- KeybindManager   +-- ConfigManager (JSON on disk)
        +-- CommandManager   +-- EventBus (TickEvent, ModuleToggleEvent)
        +-- ModuleContext    +-- HudRenderer (text, rect, box, item)
```

## Rules the code keeps

1. **A module never imports a game class.** It only uses `ClientBridge`, `ModuleContext` and core
   types. That is what lets the same module run on Java and Bedrock, and in a test with no game.
2. **Risk is checked on register.** `ModuleManager.register` throws when a module is above its
   build line's ceiling. See `SubSeries.allows(Risk)`.
3. **Target is checked on every tick.** `ModuleManager.loaded()` drops any module whose build line
   does not run on the active edition, so a Bedrock module cannot fire on a Java client.
4. **Silent rotation goes through one flag.** `ClientBridge.setRotation(rotation, silent)`. The
   platform decides what silent means: on Java it sends a look packet and leaves the camera alone;
   on Bedrock it changes the auth input only. Ghost and Silent modules use `silent = true`.
5. **Time is in milliseconds.** Modules use `System.currentTimeMillis()` and `Timers`, never game
   tick counters, so a module behaves the same on 20 TPS and on a timer-scaled client.

## Adding a module

```java
@ModuleInfo(
        name = "MyModule",
        subseries = SubSeries.GHOST,
        category = Category.COMBAT,
        risk = Risk.LOW,
        description = "One line that says what it does.")
public final class MyModule extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", "Radius.", 4.0, 1, 8, 0.5));

    @Override
    public void tick(ModuleContext ctx) {
        ctx.bridge().swing();
    }
}
```

Then add `new MyModule()` to the `Catalogs.all()` of its project. That is all: the registry finds
the metadata from the annotation, the config picks the settings up by name, and the self test
counts the module.

## Settings

| Type | Class | Text form |
|---|---|---|
| on / off | `BoolSetting` | `true` / `false` |
| number | `NumberSetting` | `"4.5"`, snapped to step and clamped to range |
| one of a list | `ModeSetting` | the option name |
| key | `KeySetting` | key code, readable with `KeyNames.name` |

Bad text never throws. `parse` keeps the old value, so a hand edited config cannot stop the client.

## Config file

`config/sakura/subseries.json`

```json
{
  "format": 1,
  "target": "JAVA",
  "modules": {
    "GHOST/SafeWalk": {
      "enabled": true,
      "settings": {
        "Reach": "0.3",
        "Mode": "Sneak"
      }
    }
  }
}
```

## Chat commands

Prefixed with `.`:

```
.subseries                  list the six build lines
.modules [subseries]        list modules
.toggle <module>            turn a module on or off
.on|off <module>            set a module state
.set <module> <setting> <v> change a setting
.bind <module> <key>        set a keybind, for example .bind KeyPearl R
.status                     show active modules
.save | .reload             write or read the config
.panic                      turn every module off
```

A module can be named alone (`KeyPearl`) when the name is unique, or as
`SUBSERIES/Module` (`MODERN_BEDROCK/KeyPearl`).
