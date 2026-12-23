#include "Scaffold.h"
namespace sakura::bedrock::anarchy {
Scaffold::Scaffold()
    : Module({"Scaffold", "MOVEMENT", "BLATANT",
              "Puts a block under you as you move, so you can walk over air.", 0}) {
    add_number("Delay", "Milliseconds between placements.", 50, 0, 300, 10, "ms");
    add_boolean("Tower", "Place a block and jump to go straight up.", false);
}
void Scaffold::tick(ModuleContext& context) {
    if (!elapsed(context.now_ms, last_place_,
                 static_cast<std::uint64_t>(std::lround(number("Delay"))))) return;
    auto& bridge = context.game;
    const auto pos = bridge.position();
    const int x = static_cast<int>(std::floor(pos.x));
    const int y = static_cast<int>(std::floor(pos.y)) - 1;
    const int z = static_cast<int>(std::floor(pos.z));
    if (bridge.has_support(0, 0) && !boolean("Tower")) return;
    last_place_ = context.now_ms;
    bridge.place_block(x, y, z, 1);
}
}
