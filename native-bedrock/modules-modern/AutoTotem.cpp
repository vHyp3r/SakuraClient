#include "AutoTotem.h"

namespace sakura::bedrock::modern {

AutoTotem::AutoTotem()
    : Module({"AutoTotem", "INVENTORY", "HIGH",
              "Puts a totem in your off hand as soon as the last one pops.", 0}) {
    add_number("Delay", "Milliseconds between swaps.", 80, 0, 500, 10, "ms");
}

void AutoTotem::tick(ModuleContext& context) {
    if (!elapsed(context.now_ms, last_swap_, static_cast<std::uint64_t>(std::lround(number("Delay"))))) return;
    if (context.game.count("minecraft:totem_of_undying") == 0) return;
    last_swap_ = context.now_ms;
    context.game.swap_offhand("minecraft:totem_of_undying");
}

}
