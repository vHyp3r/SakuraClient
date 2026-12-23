#include "../modules-anarchy/Catalogs.h"
#include "../modules-modern/Catalogs.h"
#include "sakura/bedrock/Runtime.h"

#include <cassert>

namespace modern = sakura::bedrock::modern;
namespace anarchy = sakura::bedrock::anarchy;

int main() {
    const auto modern_modules = modern::all();
    const auto anarchy_modules = anarchy::all();
    assert(modern_modules.size() == 13);
    assert(anarchy_modules.size() == 12);
    for (const auto& module : modern_modules) {
        assert(!module->info().name.empty());
        assert(!module->settings().empty());
    }
    for (const auto& module : anarchy_modules) {
        assert(!module->info().name.empty());
        assert(!module->settings().empty());
    }
    assert(sakura::bedrock::interval_ms(12.0) == 83);
    assert(sakura::bedrock::elapsed(120, 20, 100));
    assert(!sakura::bedrock::elapsed(119, 20, 100));
}
