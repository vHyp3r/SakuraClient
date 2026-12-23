#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::anarchy {
class Surround final : public Module {
public:
    Surround();
    void tick(ModuleContext& context) override;
private:
    std::uint64_t last_place_{};
};
}
