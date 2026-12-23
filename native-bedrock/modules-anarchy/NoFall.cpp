#include "NoFall.h"
namespace sakura::bedrock::anarchy {
NoFall::NoFall()
    : Module({"NoFall", "MOVEMENT", "BLATANT", "Removes fall damage.", 0}) {
    add_mode("Mode", "How the fall is cancelled.", "Packet", {"Packet", "Water", "Jump"});
    add_boolean("OnlyFalling", "Do nothing while you are on the ground.", true);
}
void NoFall::tick(ModuleContext& context) {
    auto& bridge = context.game;
    if (bridge.on_ground()) {
        falling_ = false;
        return;
    }
    if (boolean("OnlyFalling") && !falling_) falling_ = true;
    if (!falling_) return;
    if (mode_is("Mode", "Water")) bridge.use_item();
    else if (mode_is("Mode", "Jump")) bridge.swing();
    else bridge.send_packet("sakura:nofall", "on_ground=true");
}
}
