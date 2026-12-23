#include "AntiVoid.h"

namespace sakura::bedrock::anarchy {
AntiVoid::AntiVoid()
    : Module({"AntiVoid", "MOVEMENT", "BLATANT",
              "Places a block under you when you fall below the set height.", 0}) {
    add_number("Height", "Block below this Y is caught.", 0, -64, 64, 1);
    add_boolean("NeedBlock", "Only act when you carry the block.", true);
}
void AntiVoid::tick(ModuleContext& context) {
    auto& bridge = context.game;
    const auto position = bridge.position();
    if (position.y > number("Height")) return;
    constexpr std::string_view block = "minecraft:obsidian";
    if (boolean("NeedBlock") && bridge.count(block) == 0) {
        bridge.notify("AntiVoid: no minecraft:obsidian in the hotbar");
        return;
    }
    bridge.place_block(static_cast<int>(std::floor(position.x)),
                       static_cast<int>(std::floor(position.y)) - 1,
                       static_cast<int>(std::floor(position.z)), 1);
}
}
