package io.sakura.subseries.selftest;

import io.sakura.subseries.core.SakuraClient;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.Target;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.platform.EntityRef;
import io.sakura.subseries.core.platform.HeadlessBridge;
import io.sakura.subseries.core.platform.Vec3;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Runs the client against a fake game and checks the parts that are easy to break: module
 * registration, risk limits, tick and render, keybinds, config round trip and chat commands.
 *
 * <p>Run it with {@code ./gradlew :selftest:run} or {@code ./build.sh}.</p>
 */
public final class SelfTest {
    private static int failures;

    public static void main(String[] args) throws Exception {
        Path config = Files.createTempDirectory("sakura-test").resolve("subseries.json");

        test("catalogs load", () -> {
            List<Module> all = AllCatalogs.modules();
            check(all.size() == 65, "expected 65 modules, got " + all.size());
            for (SubSeries sub : SubSeries.values()) {
                long count = all.stream().filter(m -> m.subseries() == sub).count();
                check(count > 0, sub + " has no modules");
            }
        });

        test("risk ceiling holds", () -> {
            List<Module> all = AllCatalogs.modules();
            for (Module module : all) {
                check(module.subseries().allows(module.risk()),
                        module + " breaks the risk ceiling with " + module.risk());
            }
            check(all.stream().filter(m -> m.subseries() == SubSeries.LEGIT).allMatch(m -> m.risk() == io.sakura.subseries.core.module.Risk.NONE),
                    "a Legit module has a risk above NONE");
        });

        test("targets split the build lines", () -> {
            List<Module> all = AllCatalogs.modules();
            check(SubSeries.LEGIT.supports(Target.JAVA) && SubSeries.LEGIT.supports(Target.BEDROCK),
                    "Legit must run on both editions");
            check(!SubSeries.MODERN_BEDROCK.supports(Target.JAVA), "BedrockModern must not load on Java");
            check(!SubSeries.ANARCHY_JAVA.supports(Target.BEDROCK), "Anarchy Java must not load on Bedrock");
        });

        test("tick, render and config round trip", () -> {
            HeadlessBridge bridge = new HeadlessBridge(Target.JAVA)
                    .moving(true)
                    .looking(0, 0)
                    .item(0, "minecraft:totem_of_undying")
                    .item(1, "minecraft:ender_pearl")
                    .entity(new EntityRef(1, "Target", new Vec3(2, 64, 0), Vec3.ZERO, 20, true, true));
            SakuraClient client = AllCatalogs.client(bridge);
            client.start();
            for (Module module : client.modules().all()) {
                module.setEnabled(true);
            }
            for (int i = 0; i < 20; i++) {
                client.tick();
                client.frame();
            }
            client.modules().postAttack(client.context());
            check(!bridge.actions.isEmpty(), "no module touched the fake game");

            client.config().save();
            check(Files.isRegularFile(client.config().path()), "config file was not written");

            HeadlessBridge second = new HeadlessBridge(Target.JAVA);
            SakuraClient reloaded = AllCatalogs.client(second);
            reloaded.config().load();
            long on = reloaded.modules().all().stream().filter(Module::enabled).count();
            check(on == client.modules().all().stream().filter(Module::enabled).count(),
                    "enabled state did not survive the config");
            reloaded.config().save();
            Files.deleteIfExists(reloaded.config().path());
            Files.deleteIfExists(client.config().path());
        });

        test("commands and keybinds", () -> {
            HeadlessBridge bridge = new HeadlessBridge(Target.BEDROCK)
                    .item(0, "minecraft:ender_pearl")
                    .item(1, "minecraft:mace");
            SakuraClient client = AllCatalogs.client(bridge);
            client.start();
            check(client.chat(".off KeyPearl"), "command was not handled");
            check(client.chat(".on KEYPEARL"), "commands must ignore case");
            boolean found = client.modules().find("MODERN_BEDROCK/KeyPearl").map(Module::enabled).orElse(false);
            check(found, "KeyPearl did not turn on by name");
            check(client.chat(".set KeyPearl Delay 0"), "setting command failed");
            check(client.chat(".off KeyPearl"), "KeyPearl did not turn off");
            client.keys().bind(client.modules().find("MODERN_BEDROCK/KeyPearl").orElseThrow(), 70);
            check(client.key(70), "keybind did not toggle the module");
            check(client.modules().find("MODERN_BEDROCK/KeyPearl").orElseThrow().enabled(),
                    "keybind left the module off");
            for (int i = 0; i < 3; i++) {
                client.tick();
            }
            check(bridge.actions.stream().anyMatch(a -> a.contains("use")),
                    "KeyPearl did not throw the pearl: " + bridge.actions);
        });

        test("bedrock modules stay off a java client", () -> {
            HeadlessBridge bridge = new HeadlessBridge(Target.JAVA);
            SakuraClient client = AllCatalogs.client(bridge);
            long loadedBedrock = client.modules().loaded().stream()
                    .filter(m -> m.subseries() == SubSeries.MODERN_BEDROCK).count();
            check(loadedBedrock == 0, "Bedrock modules loaded on a Java client");
            check(client.modules().loaded().size() < client.modules().all().size(),
                    "target filter did not remove anything");
        });

        System.out.println(failures == 0 ? "ALL CHECKS PASSED" : failures + " CHECK(S) FAILED");
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static void test(String name, ThrowingRunnable body) {
        try {
            body.run();
            System.out.println("ok   " + name);
        } catch (Throwable e) {
            failures++;
            System.out.println("FAIL " + name + ": " + e.getMessage());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }

    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}
