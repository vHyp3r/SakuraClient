#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::anarchy {
class AntiVoid final : public Module {
public:
    AntiVoid();
    void tick(ModuleContext& context) override;
};
}
