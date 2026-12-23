#include "Timer.h"
namespace sakura::bedrock::anarchy {
Timer::Timer()
    : Module({"Timer", "MISC", "BLATANT", "Scales the client tick speed.", 0}) {
    add_number("Speed", "Tick multiplier.", 1.2, 0.1, 5.0, 0.05);
}
void Timer::tick(ModuleContext& context) {
    context.game.set_timer_multiplier(number("Speed"));
}
void Timer::on_disable(ClientBridge* bridge) {
    if (bridge != nullptr) bridge->set_timer_multiplier(1.0);
}
}
