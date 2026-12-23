#include "AutoCombo.h"

namespace sakura::bedrock::modern {

AutoCombo::AutoCombo()
    : Module({"AutoCombo", "COMBAT", "HIGH",
              "Jumps on a rhythm so each hit lands as a critical.", 0}) {
    add_number("Delay", "Milliseconds after the hit before jumping.", 80, 0, 400, 10, "ms");
    add_boolean("ResetSprint", "Drop sprint for the jump.", true);
}

void AutoCombo::on_attack(ModuleContext& context) {
    jump_at_ = context.now_ms + static_cast<std::uint64_t>(std::lround(number("Delay")));
}

void AutoCombo::tick(ModuleContext& context) {
    if (!jump_at_ || context.now_ms < *jump_at_) return;
    if (!context.game.on_ground()) return;
    if (boolean("ResetSprint")) context.game.set_sprinting(false);
    context.game.jump();
    jump_at_.reset();
}

void AutoCombo::on_disable() { jump_at_.reset(); }

}
