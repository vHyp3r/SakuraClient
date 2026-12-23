#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class AutoCrystal final : public Module {
public:
    AutoCrystal();
    void tick(ModuleContext& context) override;
private:
    std::uint64_t last_action_{};
};
}
