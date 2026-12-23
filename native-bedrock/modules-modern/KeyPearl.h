#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class KeyPearl final : public Module {
public:
    KeyPearl();
    void tick(ModuleContext& context) override;
protected:
    void on_enable() override;
    void on_disable() override;
private:
    int previous_slot_{-1};
    std::optional<std::uint64_t> throw_at_;
};
}
