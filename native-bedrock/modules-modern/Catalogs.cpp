#include "Catalogs.h"

#include "AnchorMacro.h"
#include "AutoBowBoost.h"
#include "AutoCombo.h"
#include "AutoCrystal.h"
#include "AutoHitCrystal.h"
#include "AutoMace.h"
#include "AutoTotem.h"
#include "Hitboxes.h"
#include "KeyPearl.h"
#include "LegitInvTotem.h"
#include "LungeSwap.h"
#include "Reach.h"
#include "TriggerBot.h"

namespace sakura::bedrock::modern {

std::vector<std::unique_ptr<Module>> all() {
    std::vector<std::unique_ptr<Module>> modules;
    modules.emplace_back(std::make_unique<AutoCrystal>());
    modules.emplace_back(std::make_unique<AutoHitCrystal>());
    modules.emplace_back(std::make_unique<AnchorMacro>());
    modules.emplace_back(std::make_unique<AutoMace>());
    modules.emplace_back(std::make_unique<LungeSwap>());
    modules.emplace_back(std::make_unique<AutoCombo>());
    modules.emplace_back(std::make_unique<TriggerBot>());
    modules.emplace_back(std::make_unique<Reach>());
    modules.emplace_back(std::make_unique<Hitboxes>());
    modules.emplace_back(std::make_unique<AutoTotem>());
    modules.emplace_back(std::make_unique<LegitInvTotem>());
    modules.emplace_back(std::make_unique<KeyPearl>());
    modules.emplace_back(std::make_unique<AutoBowBoost>());
    return modules;
}

}
