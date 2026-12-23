#include "AutoMace.h"

namespace sakura::bedrock::modern {

AutoMace::AutoMace()
    : Module({"AutoMace", "COMBAT", "HIGH", "Attacks with the mace while falling.", 0}) {
    add_number("Range", "Attack radius.", 4.0, 1, 6, 0.1);
    add_number("Delay", "Milliseconds between swings.", 150, 50, 1000, 10, "ms");
    add_boolean("NeedFall", "Only hit while falling.", true);
}

void AutoMace::tick(ModuleContext& context) {
    if (!elapsed(context.now_ms, last_swing_, static_cast<std::uint64_t>(std::lround(number("Delay"))))) return;
    auto& bridge = context.game;
    if (boolean("NeedFall") && bridge.on_ground()) return;
    const int mace = bridge.find_slot("minecraft:mace");
    if (mace < 0) return;
    const auto target = closest_target(bridge, number("Range"));
    if (!target || !target->player) return;
    last_swing_ = context.now_ms;
    bridge.select_slot(mace);
    bridge.set_rotation(rotation_to(bridge, *target), true);
    bridge.attack(*target);
}

}
