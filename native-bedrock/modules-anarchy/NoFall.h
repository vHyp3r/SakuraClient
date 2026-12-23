#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::anarchy {
class NoFall final : public Module {
public:
    NoFall();
    void tick(ModuleContext& context) override;
private:
    bool falling_{};
};
}
