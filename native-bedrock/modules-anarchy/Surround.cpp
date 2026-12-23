#include "Surround.h"
namespace sakura::bedrock::anarchy {
Surround::Surround()
    : Module({"Surround", "COMBAT", "BLATANT",
              "Places blocks around your feet against crystal damage.", 0}) {
    add_number("Delay", "Milliseconds between placements.", 60, 0, 500, 10, "ms");
    add_boolean("Center", "Move to the middle of the block first.", true);
    add_mode("Block", "Block to place.", "Obsidian", {"Obsidian", "CryingObsidian", "EnderChest"});
}
void Surround::tick(ModuleContext& context) {
    if (!elapsed(context.now_ms, last_place_,
                 static_cast<std::uint64_t>(std::lround(number("Delay"))))) return;
    const auto base = context.game.position();
    const int bx = static_cast<int>(std::floor(boolean("Center") ? base.x + 0.5 : base.x));
    const int by = static_cast<int>(std::floor(base.y));
    const int bz = static_cast<int>(std::floor(boolean("Center") ? base.z + 0.5 : base.z));
    constexpr int sides[4][2] = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    last_place_ = context.now_ms;
    context.game.place_block(bx + sides[0][0], by, bz + sides[0][1], 1);
}
}
