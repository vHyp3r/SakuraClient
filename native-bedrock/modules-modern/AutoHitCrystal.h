#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class AutoHitCrystal final : public Module {
public:
    AutoHitCrystal();
    void tick(ModuleContext& context) override;
private:
    std::uint64_t last_hit_{};
};
}
