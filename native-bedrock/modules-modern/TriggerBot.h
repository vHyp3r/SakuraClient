#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class TriggerBot final : public Module {
public:
    TriggerBot();
    void tick(ModuleContext& context) override;
private:
    std::uint64_t last_hit_{};
};
}
