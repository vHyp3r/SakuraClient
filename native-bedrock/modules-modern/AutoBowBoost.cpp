#include "AutoBowBoost.h"

namespace sakura::bedrock::modern {

AutoBowBoost::AutoBowBoost()
    : Module({"AutoBowBoost", "MOVEMENT", "HIGH",
              "Fires a bow straight down for the knockback boost.", 0}) {
    add_number("Pitch", "Look angle used for the shot.", 89, 60, 90, 1, "deg");
    add_number("Charge", "Milliseconds the bow is held.", 800, 200, 2000, 50, "ms");
    add_number("Delay", "Milliseconds between boosts.", 1500, 500, 5000, 100, "ms");
}

void AutoBowBoost::tick(ModuleContext& context) {
    auto& bridge = context.game;
    if ((!bridge.moving() || charge_at_ != 0) && release_at_ == 0) return;
    if (charge_at_ == 0 && release_at_ == 0) {
        if (!elapsed(context.now_ms, last_boost_, static_cast<std::uint64_t>(std::lround(number("Delay")))) ||
            bridge.count("minecraft:bow") == 0) return;
        const int slot = bridge.find_slot("minecraft:bow");
        if (slot < 0) return;
        bridge.select_slot(slot);
        bridge.set_rotation({bridge.rotation().yaw, static_cast<float>(number("Pitch"))}, true);
        bridge.use_item();
        charge_at_ = context.now_ms;
        release_at_ = context.now_ms + static_cast<std::uint64_t>(std::lround(number("Charge")));
        return;
    }
    if (release_at_ != 0 && context.now_ms >= release_at_) {
        bridge.use_item();
        charge_at_ = 0;
        release_at_ = 0;
        last_boost_ = context.now_ms;
    }
}

void AutoBowBoost::on_disable() {
    charge_at_ = 0;
    release_at_ = 0;
}

}
