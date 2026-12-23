#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class AnchorMacro final : public Module {
public:
    AnchorMacro();
    void tick(ModuleContext& context) override;
protected:
    void on_disable() override;
private:
    int step_{};
    std::uint64_t last_step_{};
};
}
