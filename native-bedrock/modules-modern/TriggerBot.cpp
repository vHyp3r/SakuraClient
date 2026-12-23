#include "TriggerBot.h"

namespace sakura::bedrock::modern {

TriggerBot::TriggerBot()
    : Module({"TriggerBot", "COMBAT", "HIGH", "Hits the entity under your crosshair.", 0}) {
    add_number("Range", "Maximum hit distance.", 3.0, 1, 6, 0.1);
    add_number("Delay", "Milliseconds between hits.", 90, 0, 500, 10, "ms");
    add_number("Slack", "Degrees of aim error allowed.", 1.5, 0.25, 8, 0.25, "deg");
    add_boolean("PlayersOnly", "Ignore mobs.", true);
}

void TriggerBot::tick(ModuleContext& context) {
    if (!elapsed(context.now_ms, last_hit_, static_cast<std::uint64_t>(std::lround(number("Delay"))))) return;
    auto& bridge = context.game;
    const auto target = bridge.crosshair(number("Range"));
    if (!target || (boolean("PlayersOnly") && !target->player)) return;
    if (!is_looking_at(bridge, *target, number("Slack"))) return;
    last_hit_ = context.now_ms;
    bridge.attack(*target);
}

}
