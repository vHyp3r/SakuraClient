#include "LungeSwap.h"

namespace sakura::bedrock::modern {

LungeSwap::LungeSwap()
    : Module({"LungeSwap", "COMBAT", "HIGH",
              "Puts your sword in hand after a mace lunge attack.", 0}) {
    add_number("Delay", "Milliseconds before the swap.", 120, 0, 500, 10, "ms");
    add_number("Hold", "Milliseconds the sword stays in hand.", 600, 100, 2000, 50, "ms");
}

void LungeSwap::on_attack(ModuleContext& context) {
    if (swap_at_) return;
    swap_at_ = context.now_ms + static_cast<std::uint64_t>(std::lround(number("Delay")));
    previous_slot_ = context.game.selected_slot();
}

void LungeSwap::tick(ModuleContext& context) {
    if (!swap_at_) return;
    auto& bridge = context.game;
    if (!back_at_ && context.now_ms >= *swap_at_) {
        int slot = bridge.find_slot("minecraft:netherite_sword");
        if (slot < 0) slot = bridge.find_slot("minecraft:diamond_sword");
        if (slot < 0) slot = bridge.find_slot("minecraft:iron_sword");
        if (slot < 0) slot = bridge.find_slot("minecraft:stone_sword");
        if (slot < 0) {
            swap_at_.reset();
            return;
        }
        bridge.select_slot(slot);
        back_at_ = context.now_ms + static_cast<std::uint64_t>(std::lround(number("Hold")));
        return;
    }
    if (back_at_ && context.now_ms >= *back_at_) {
        if (previous_slot_ >= 0) bridge.select_slot(previous_slot_);
        swap_at_.reset();
        back_at_.reset();
    }
}

void LungeSwap::on_disable() {
    swap_at_.reset();
    back_at_.reset();
}

}
