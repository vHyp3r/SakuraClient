#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class AutoMace final : public Module {
public:
    AutoMace();
    void tick(ModuleContext& context) override;
private:
    std::uint64_t last_swing_{};
};
}
