#include "AutoCrystal.h"

#include <cctype>

namespace sakura::bedrock::modern {
namespace {
bool contains_crystal(std::string name) {
    std::transform(name.begin(), name.end(), name.begin(),
        [](unsigned char c) { return static_cast<char>(std::tolower(c)); });
    return name.find("end_crystal") != std::string::npos;
}
}

AutoCrystal::AutoCrystal()
    : Module({"AutoCrystal", "COMBAT", "HIGH",
              "Places end crystals beside a target and detonates them.", 71}) {
    add_number("BreakRange", "How far to reach a crystal.", 4.5, 1, 6, 0.1);
    add_number("PlaceRange", "How far to place a crystal.", 4.0, 1, 6, 0.1);
    add_number("Delay", "Milliseconds between actions.", 100, 0, 1000, 10, "ms");
    add_number("MinDamage", "Skip a crystal that hits for less.", 4, 0, 20, 1);
    add_boolean("Place", "Place crystals, not just break them.", true);
    add_boolean("Break", "Detonate crystals near the target.", true);
}

void AutoCrystal::tick(ModuleContext& context) {
    const auto delay = static_cast<std::uint64_t>(std::lround(number("Delay")));
    if (!elapsed(context.now_ms, last_action_, delay)) return;
    auto& bridge = context.game;
    const auto target = closest_target(bridge, number("BreakRange") + 2.0);
    if (!target || !target->player) return;

    std::optional<EntityRef> crystal;
    for (const auto& entity : bridge.entities(number("BreakRange"))) {
        if (contains_crystal(entity.name)) {
            crystal = entity;
            break;
        }
    }
    if (boolean("Break") && crystal) {
        last_action_ = context.now_ms;
        bridge.attack(*crystal);
        return;
    }
    if (!boolean("Place") || bridge.count("minecraft:end_crystal") == 0) return;
    const int x = static_cast<int>(std::floor(target->position.x));
    const int y = static_cast<int>(std::floor(target->position.y)) - 1;
    const int z = static_cast<int>(std::floor(target->position.z));
    last_action_ = context.now_ms;
    if (bridge.count("minecraft:obsidian") > 0) bridge.place_block(x, y, z, 1);
    const int slot = bridge.find_slot("minecraft:end_crystal");
    if (slot >= 0) {
        bridge.select_slot(slot);
        bridge.place_block(x, y + 1, z, 1);
    }
}

}
