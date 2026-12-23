#pragma once
#include "sakura/bedrock/Runtime.h"
namespace sakura::bedrock::modern {
class Hitboxes final : public Module {
public:
    Hitboxes();
    void render(ModuleContext& context) override;
};
}
