#include "HoleFiller.h"
namespace sakura::bedrock::anarchy {
HoleFiller::HoleFiller()
    : Module({"HoleFiller", "COMBAT", "BLATANT", "Fills single block holes around you.", 0}) {
    add_number("Radius", "Search radius, in blocks.", 4, 1, 8, 1);
    add_number("Delay", "Milliseconds between fills.", 100, 20, 500, 10, "ms");
}
void HoleFiller::tick(ModuleContext& context) {
    if (!elapsed(context.now_ms, last_fill_,
                 static_cast<std::uint64_t>(std::lround(number("Delay"))))) return;
    const auto base = context.game.position();
    const int cx = static_cast<int>(std::floor(base.x));
    const int cy = static_cast<int>(std::floor(base.y));
    const int cz = static_cast<int>(std::floor(base.z));
    const int radius = number_int("Radius");
    for (int dx = -radius; dx <= radius; ++dx) {
        for (int dz = -radius; dz <= radius; ++dz) {
            for (int dy = -1; dy <= 1; ++dy) {
                if (dx == 0 && dy == 0 && dz == 0) continue;
                context.game.place_block(cx + dx, cy + dy, cz + dz, 1);
                last_fill_ = context.now_ms;
                return;
            }
        }
    }
}
}
