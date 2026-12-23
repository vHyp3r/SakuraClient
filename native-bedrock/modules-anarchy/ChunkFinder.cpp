#include "ChunkFinder.h"
namespace sakura::bedrock::anarchy {
ChunkFinder::ChunkFinder()
    : Module({"ChunkFinder", "WORLD", "BLATANT",
              "Records every chunk you load and lists the ones near you.", 0}) {
    add_number("X", "HUD X position.", 4, 0, 1900, 1);
    add_number("Y", "HUD Y position.", 120, 0, 1000, 1);
    add_boolean("Hud", "Show the counter on screen.", true);
}
void ChunkFinder::tick(ModuleContext& context) {
    const auto pos = context.game.position();
    const auto chunk_x = static_cast<std::int64_t>(std::floor(pos.x)) >> 4;
    const auto chunk_z = static_cast<std::int64_t>(std::floor(pos.z)) >> 4;
    const auto packed = (static_cast<std::uint64_t>(chunk_x) << 32) ^
                        (static_cast<std::uint64_t>(chunk_z) & 0xFFFFFFFFULL);
    seen_.insert(static_cast<std::int64_t>(packed));
}
void ChunkFinder::render(ModuleContext& context) {
    if (!boolean("Hud")) return;
    context.game.hud().text("Chunks seen: " + std::to_string(seen_.size()),
                            static_cast<float>(number("X")), static_cast<float>(number("Y")),
                            1.0F, 0xFFFFC857);
}
std::vector<std::int64_t> ChunkFinder::chunks() const {
    return std::vector<std::int64_t>(seen_.begin(), seen_.end());
}
std::string ChunkFinder::status() const { return std::to_string(seen_.size()) + " chunks"; }
}
