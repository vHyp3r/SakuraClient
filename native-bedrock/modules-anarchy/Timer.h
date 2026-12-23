#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::anarchy {
class Timer final : public Module {
public:
    Timer();
    void tick(ModuleContext& context) override;
protected:
    void on_disable(ClientBridge* bridge) override;
};
}
