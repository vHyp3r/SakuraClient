#include "AutoHitCrystal.h"

#include <cctype>

namespace sakura::bedrock::modern {
namespace {
bool is_crystal(std::string name) {
    std::transform(name.begin(), name.end(), name.begin(),
        [](unsigned char c) { return static_cast<char>(std::tolower(c)); });
    return name.find("end_crystal") != std::string::npos;
}
}

AutoHitCrystal::AutoHitCrystal()
    : Module({"AutoHitCrystal", "COMBAT", "HIGH",
              "Only detonates a crystal when it sits on the target.", 0}) {
    add_number("Range", "Crystal reach.", 4.5, 1, 6, 0.1);
    add_number("Delay", "Milliseconds between hits.", 120, 0, 1000, 10, "ms");
    add_number("AimSlack", "Degrees of aim error allowed.", 3, 0, 20, 0.5, "deg");
    add_mode("Rotation", "How the aim is handled.", "Silent", {"Silent", "Client", "None"});
    add_boolean("PlayersOnly", "Ignore animals and mobs.", true);
}

void AutoHitCrystal::tick(ModuleContext& context) {
    if (!elapsed(context.now_ms, last_hit_, static_cast<std::uint64_t>(std::lround(number("Delay"))))) return;
    auto& bridge = context.game;
    std::optional<EntityRef> crystal;
    for (const auto& entity : bridge.entities(number("Range"))) {
        if (is_crystal(entity.name)) {
            crystal = entity;
            break;
        }
    }
    if (!crystal) return;
    const auto target = closest_target(bridge, number("Range"));
    if (!target || (boolean("PlayersOnly") && !target->player)) return;
    if (angle_to(bridge, *crystal) > number("AimSlack")) {
        if (mode_is("Rotation", "None")) return;
        bridge.set_rotation(rotation_to(bridge, *crystal), mode_is("Rotation", "Silent"));
    }
    last_hit_ = context.now_ms;
    bridge.attack(*crystal);
}

}
