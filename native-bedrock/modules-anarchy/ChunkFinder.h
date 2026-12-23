#pragma once
#include "sakura/bedrock/Runtime.h"
#include <unordered_set>
namespace sakura::bedrock::anarchy {
class ChunkFinder final : public Module {
public:
    ChunkFinder();
    void tick(ModuleContext& context) override;
    void render(ModuleContext& context) override;
    std::vector<std::int64_t> chunks() const;
    std::string status() const override;
private:
    std::unordered_set<std::int64_t> seen_;
};
}
