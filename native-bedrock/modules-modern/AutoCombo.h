#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class AutoCombo final : public Module {
public:
    AutoCombo();
    void on_attack(ModuleContext& context) override;
    void tick(ModuleContext& context) override;
protected:
    void on_disable() override;
private:
    std::optional<std::uint64_t> jump_at_;
};
}
