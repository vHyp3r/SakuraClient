#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::anarchy {
class Scaffold final : public Module {
public:
    Scaffold();
    void tick(ModuleContext& context) override;
private:
    std::uint64_t last_place_{};
};
}
