#include "AutoTrap.h"
namespace sakura::bedrock::anarchy {
AutoTrap::AutoTrap()
    : Module({"AutoTrap", "COMBAT", "BLATANT",
              "Places blocks around the closest player to hold it in place.", 0}) {
    add_number("Range", "Target radius, in blocks.", 5, 2, 8, 0.5);
    add_number("Delay", "Milliseconds between placements.", 80, 20, 500, 10, "ms");
}
void AutoTrap::tick(ModuleContext& context) {
    if (!elapsed(context.now_ms, last_place_,
                 static_cast<std::uint64_t>(std::lround(number("Delay"))))) return;
    auto& bridge = context.game;
    const auto target = closest_target(bridge, number("Range"));
    if (!target) return;
    const int x = static_cast<int>(std::floor(target->position.x));
    const int y = static_cast<int>(std::floor(target->position.y));
    const int z = static_cast<int>(std::floor(target->position.z));
    last_place_ = context.now_ms;
    bridge.place_block(x, y, z, 1);
    bridge.place_block(x, y + 1, z, 1);
    bridge.place_block(x + 1, y, z, 1);
    bridge.place_block(x - 1, y, z, 1);
    bridge.place_block(x, y, z + 1, 1);
    bridge.place_block(x, y, z - 1, 1);
}
}
