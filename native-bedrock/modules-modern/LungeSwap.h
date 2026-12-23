#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class LungeSwap final : public Module {
public:
    LungeSwap();
    void on_attack(ModuleContext& context) override;
    void tick(ModuleContext& context) override;
protected:
    void on_disable() override;
private:
    std::optional<std::uint64_t> swap_at_;
    std::optional<std::uint64_t> back_at_;
    int previous_slot_{-1};
};
}
