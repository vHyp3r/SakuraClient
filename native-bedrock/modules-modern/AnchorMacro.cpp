#include "AnchorMacro.h"

namespace sakura::bedrock::modern {

AnchorMacro::AnchorMacro()
    : Module({"AnchorMacro", "COMBAT", "HIGH",
              "Runs the anchor place, charge and detonate steps in order.", 66}) {
    add_number("Range", "Target radius.", 4.0, 1, 6, 0.1);
    add_number("StepDelay", "Milliseconds between steps.", 90, 20, 500, 10, "ms");
    add_boolean("AutoCharge", "Use glowstone before the hit.", true);
}

void AnchorMacro::tick(ModuleContext& context) {
    if (!elapsed(context.now_ms, last_step_, static_cast<std::uint64_t>(std::lround(number("StepDelay"))))) return;
    auto& bridge = context.game;
    const auto target = closest_target(bridge, number("Range"));
    if (!target || !target->player) {
        step_ = 0;
        return;
    }
    const int x = static_cast<int>(std::floor(target->position.x));
    const int y = static_cast<int>(std::floor(target->position.y));
    const int z = static_cast<int>(std::floor(target->position.z));
    last_step_ = context.now_ms;
    switch (step_ % 3) {
    case 0: {
        const int slot = bridge.find_slot("minecraft:respawn_anchor");
        if (slot >= 0) {
            bridge.select_slot(slot);
            bridge.place_block(x, y, z, 1);
        }
        break;
    }
    case 1:
        if (!boolean("AutoCharge")) {
            ++step_;
            return;
        }
        if (const int slot = bridge.find_slot("minecraft:glowstone"); slot >= 0) {
            bridge.select_slot(slot);
            bridge.place_block(x, y, z, 1);
        }
        break;
    default:
        if (const int slot = bridge.find_slot("minecraft:respawn_anchor"); slot >= 0) {
            bridge.select_slot(slot);
            bridge.use_item();
        }
        break;
    }
    ++step_;
}

void AnchorMacro::on_disable() { step_ = 0; }

}
