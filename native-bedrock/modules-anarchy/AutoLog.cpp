#include "AutoLog.h"
namespace sakura::bedrock::anarchy {
AutoLog::AutoLog()
    : Module({"AutoLog", "MISC", "BLATANT",
              "Disconnects when a player is close and your health is low.", 0}) {
    add_number("Range", "Player detection radius.", 8, 2, 32, 1);
    add_number("Health", "Disconnect below this health, in hearts.", 8, 1, 20, 0.5);
    add_boolean("Announce", "Say a message before leaving.", true);
}
void AutoLog::tick(ModuleContext& context) {
    if (fired_) return;
    auto& bridge = context.game;
    const auto near = closest_target(bridge, number("Range"));
    if (!near || !near->player || bridge.health() > number("Health")) return;
    fired_ = true;
    if (boolean("Announce")) bridge.send_chat("logging");
    bridge.disconnect();
}
void AutoLog::on_disable() { fired_ = false; }
}
