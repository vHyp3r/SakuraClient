#include "KillAura.h"
namespace sakura::bedrock::anarchy {
KillAura::KillAura()
    : Module({"KillAura", "COMBAT", "BLATANT",
              "Attacks every entity in range on a timer. No rotation needed.", 82}) {
    add_number("Range", "Attack radius, in blocks.", 4.5, 1, 8, 0.1);
    add_number("Cps", "Attacks per second.", 12, 1, 20, 0.5);
    add_boolean("PlayersOnly", "Ignore mobs.", true);
    add_boolean("Swing", "Send the arm swing as well.", true);
}
void KillAura::tick(ModuleContext& context) {
    if (!elapsed(context.now_ms, last_attack_, interval_ms(number("Cps")))) return;
    auto& bridge = context.game;
    const auto target = closest_target(bridge, number("Range"));
    if (!target || (boolean("PlayersOnly") && !target->player)) return;
    last_attack_ = context.now_ms;
    if (boolean("Swing")) bridge.swing();
    bridge.attack(*target);
}
}
