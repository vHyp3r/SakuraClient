#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::anarchy {
class Speed final : public Module {
public:
    Speed();
    void tick(ModuleContext& context) override;
protected:
    void on_disable(ClientBridge* bridge) override;
};
}
