#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::anarchy {
class Phase final : public Module {
public:
    Phase();
    void tick(ModuleContext& context) override;
};
}
