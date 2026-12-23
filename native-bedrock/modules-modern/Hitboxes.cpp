#include "Hitboxes.h"

namespace sakura::bedrock::modern {

Hitboxes::Hitboxes()
    : Module({"Hitboxes", "RENDER", "LOW",
              "Shows entity hitboxes with a colour per kind of entity.", 0}) {
    add_number("Range", "Draw distance.", 24, 4, 64, 1);
    add_number("Expand", "Grow the box, in blocks.", 0.0, 0.0, 0.5, 0.01);
    add_boolean("PlayersOnly", "Skip mobs.", false);
    add_mode("Colour", "Box colour.", "Cyan", {"Cyan", "Red", "White", "Green"});
}

void Hitboxes::render(ModuleContext& context) {
    std::uint32_t color = 0xFF3FD8FF;
    if (mode_is("Colour", "Red")) color = 0xFFFF4444;
    else if (mode_is("Colour", "White")) color = 0xFFFFFFFF;
    else if (mode_is("Colour", "Green")) color = 0xFF44FF66;
    const double grow = number("Expand");
    for (const auto& entity : context.game.entities(number("Range"))) {
        if (boolean("PlayersOnly") && !entity.player) continue;
        context.game.hud().box(entity.position.add(-0.3 - grow, -grow, -0.3 - grow),
                               entity.position.add(0.3 + grow, 1.8 + grow, 0.3 + grow), color);
    }
}

}
