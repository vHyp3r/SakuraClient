#include "LegitInvTotem.h"

#include <random>

namespace sakura::bedrock::modern {
namespace {
std::uint64_t human_delay(double delay) {
    static thread_local std::mt19937 engine(std::random_device{}());
    std::uniform_real_distribution<double> jitter(0.0, 0.5);
    return static_cast<std::uint64_t>(std::lround(delay * (1.0 + jitter(engine))));
}
}

LegitInvTotem::LegitInvTotem()
    : Module({"LegitInvTotem", "INVENTORY", "MEDIUM",
              "Swaps a totem into your off hand with a human delay.", 0}) {
    add_number("Delay", "Milliseconds before the swap.", 250, 60, 1000, 20, "ms");
    add_number("Check", "Milliseconds between checks.", 500, 100, 2000, 50, "ms");
    add_boolean("OnlyLowHealth", "Wait until your health is low.", true);
    add_number("Health", "Swap below this health, in hearts.", 8, 1, 20, 0.5);
}

void LegitInvTotem::tick(ModuleContext& context) {
    if (!elapsed(context.now_ms, last_check_, static_cast<std::uint64_t>(std::lround(number("Check"))))) return;
    last_check_ = context.now_ms;
    auto& bridge = context.game;
    if (boolean("OnlyLowHealth") && bridge.health() > number("Health")) return;
    if (bridge.count("minecraft:totem_of_undying") == 0) return;
    if (!swap_at_) {
        swap_at_ = context.now_ms + human_delay(number("Delay"));
        return;
    }
    if (context.now_ms >= *swap_at_) {
        bridge.swap_offhand("minecraft:totem_of_undying");
        swap_at_.reset();
    }
}

void LegitInvTotem::on_disable() { swap_at_.reset(); }

}
