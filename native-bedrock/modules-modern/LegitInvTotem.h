#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class LegitInvTotem final : public Module {
public:
    LegitInvTotem();
    void tick(ModuleContext& context) override;
protected:
    void on_disable() override;
private:
    std::uint64_t last_check_{};
    std::optional<std::uint64_t> swap_at_;
};
}
