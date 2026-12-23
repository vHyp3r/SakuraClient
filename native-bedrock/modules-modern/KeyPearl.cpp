#include "KeyPearl.h"

namespace sakura::bedrock::modern {

KeyPearl::KeyPearl()
    : Module({"KeyPearl", "PLAYER", "HIGH", "Throws an ender pearl when you press its key.", 82}) {
    add_number("Delay", "Milliseconds before the throw.", 0, 0, 300, 10, "ms");
    add_boolean("SwitchBack", "Return to your old hotbar slot after the throw.", true);
}

void KeyPearl::on_enable() {
    throw_at_.reset();
}

void KeyPearl::tick(ModuleContext& context) {
    if (!throw_at_) {
        throw_at_ = context.now_ms + static_cast<std::uint64_t>(std::lround(number("Delay")));
    }
    if (context.now_ms < *throw_at_) return;
    auto& bridge = context.game;
    const int slot = bridge.find_slot("minecraft:ender_pearl");
    if (slot < 0) {
        bridge.notify("KeyPearl: no ender pearl");
        set_enabled(false, &bridge);
        return;
    }
    previous_slot_ = bridge.selected_slot();
    bridge.select_slot(slot);
    bridge.use_item();
    if (boolean("SwitchBack") && previous_slot_ >= 0) bridge.select_slot(previous_slot_);
    throw_at_.reset();
    set_enabled(false, &bridge);
}

void KeyPearl::on_disable() { throw_at_.reset(); }

}
