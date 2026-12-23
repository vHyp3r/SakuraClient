#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class AutoTotem final : public Module {
public:
    AutoTotem();
    void tick(ModuleContext& context) override;
private:
    std::uint64_t last_swap_{};
};
}
