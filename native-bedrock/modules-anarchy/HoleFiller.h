#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::anarchy {
class HoleFiller final : public Module {
public:
    HoleFiller();
    void tick(ModuleContext& context) override;
private:
    std::uint64_t last_fill_{};
};
}
