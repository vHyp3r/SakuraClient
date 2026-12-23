#include "Reach.h"

namespace sakura::bedrock::modern {

Reach::Reach() : Module({"Reach", "COMBAT", "HIGH", "Extends how far you can hit from.", 0}) {
    add_number("Blocks", "Attack reach in blocks.", 4.5, 3.0, 8.0, 0.1);
}

void Reach::tick(ModuleContext& context) { context.game.set_reach(number("Blocks")); }

std::string Reach::status() const { return number_text("Blocks") + " blocks"; }

void Reach::on_disable(ClientBridge* bridge) {
    if (bridge != nullptr) bridge->set_reach(3.0);
}

}
