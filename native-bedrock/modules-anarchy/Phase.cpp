#include "Phase.h"
namespace sakura::bedrock::anarchy {
Phase::Phase()
    : Module({"Phase", "MOVEMENT", "BLATANT", "Moves you through solid blocks.", 0}) {
    add_mode("Mode", "How the block is passed.", "Pearl", {"Pearl", "Packet", "Clip"});
    add_number("Distance", "Blocks to move forward.", 1.0, 0.5, 5.0, 0.5);
}
void Phase::tick(ModuleContext& context) {
    auto& bridge = context.game;
    if (!bridge.moving()) return;
    if (mode_is("Mode", "Pearl")) {
        if (bridge.count("minecraft:ender_pearl") > 0) bridge.use_item();
    } else if (mode_is("Mode", "Packet")) {
        bridge.send_packet("sakura:phase", "distance=" + number_text("Distance"));
    } else {
        bridge.send_packet("sakura:clip", "distance=" + number_text("Distance"));
    }
}
}
