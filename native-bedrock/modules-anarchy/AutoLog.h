#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::anarchy {
class AutoLog final : public Module {
public:
    AutoLog();
    void tick(ModuleContext& context) override;
protected:
    void on_disable() override;
private:
    bool fired_{};
};
}
