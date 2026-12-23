#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::anarchy {
class AutoTrap final : public Module {
public:
    AutoTrap();
    void tick(ModuleContext& context) override;
private:
    std::uint64_t last_place_{};
};
}
