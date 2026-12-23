#include "Catalogs.h"
#include "AntiVoid.h"
#include "AutoLog.h"
#include "AutoTrap.h"
#include "ChunkFinder.h"
#include "HoleFiller.h"
#include "KillAura.h"
#include "NoFall.h"
#include "Phase.h"
#include "Scaffold.h"
#include "Speed.h"
#include "Surround.h"
#include "Timer.h"
namespace sakura::bedrock::anarchy {
std::vector<std::unique_ptr<Module>> all() {
    std::vector<std::unique_ptr<Module>> modules;
    modules.emplace_back(std::make_unique<KillAura>());
    modules.emplace_back(std::make_unique<Surround>());
    modules.emplace_back(std::make_unique<AutoTrap>());
    modules.emplace_back(std::make_unique<HoleFiller>());
    modules.emplace_back(std::make_unique<Scaffold>());
    modules.emplace_back(std::make_unique<NoFall>());
    modules.emplace_back(std::make_unique<AntiVoid>());
    modules.emplace_back(std::make_unique<AutoLog>());
    modules.emplace_back(std::make_unique<ChunkFinder>());
    modules.emplace_back(std::make_unique<Speed>());
    modules.emplace_back(std::make_unique<Timer>());
    modules.emplace_back(std::make_unique<Phase>());
    return modules;
}
}
