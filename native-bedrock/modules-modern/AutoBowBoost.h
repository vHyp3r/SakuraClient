#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class AutoBowBoost final : public Module {
public:
    AutoBowBoost();
    void tick(ModuleContext& context) override;
protected:
    void on_disable() override;
private:
    std::uint64_t charge_at_{};
    std::uint64_t release_at_{};
    std::uint64_t last_boost_{};
};
}
