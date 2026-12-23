#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::anarchy {
class KillAura final : public Module {
public:
    KillAura();
    void tick(ModuleContext& context) override;
private:
    std::uint64_t last_attack_{};
};
}
