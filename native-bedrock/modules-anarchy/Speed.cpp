#include "Speed.h"
namespace sakura::bedrock::anarchy {
Speed::Speed()
    : Module({"Speed", "MOVEMENT", "BLATANT", "Raises your movement speed on the ground.", 0}) {
    add_number("Multiplier", "Speed multiplier.", 1.4, 1.0, 3.0, 0.05);
    add_mode("Mode", "Where the speed comes from.", "Ground", {"Ground", "Strafe", "Timer"});
}
void Speed::tick(ModuleContext& context) {
    auto& bridge = context.game;
    if (!bridge.moving()) {
        if (mode_is("Mode", "Timer")) bridge.set_timer_multiplier(1.0);
        return;
    }
    if (mode_is("Mode", "Timer")) {
        bridge.set_timer_multiplier(number("Multiplier"));
    } else {
        bridge.set_sprinting(true);
        bridge.send_packet("sakura:speed", "mode=" + mode("Mode") +
                           ";mult=" + number_text("Multiplier"));
    }
}
void Speed::on_disable(ClientBridge* bridge) {
    if (bridge != nullptr) bridge->set_timer_multiplier(1.0);
}
}
