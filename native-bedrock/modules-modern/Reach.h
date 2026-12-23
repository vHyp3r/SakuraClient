#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class Reach final : public Module {
public:
    Reach();
    void tick(ModuleContext& context) override;
    std::string status() const override;
protected:
    void on_disable(ClientBridge* bridge) override;
};
}
