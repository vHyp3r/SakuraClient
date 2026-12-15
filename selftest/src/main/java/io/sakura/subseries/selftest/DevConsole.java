package io.sakura.subseries.selftest;

import io.sakura.subseries.core.SakuraClient;
import io.sakura.subseries.core.Target;
import io.sakura.subseries.core.platform.HeadlessBridge;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * Runs the client with no game attached, so you can try modules and commands from a terminal.
 *
 * <pre>
 *   ./build.sh console JAVA
 *   ./build.sh console BEDROCK
 * </pre>
 */
public final class DevConsole {
    private DevConsole() {
    }

    public static void main(String[] args) throws Exception {
        Target target = args.length > 0 && args[0].equalsIgnoreCase("BEDROCK") ? Target.BEDROCK : Target.JAVA;
        HeadlessBridge bridge = new HeadlessBridge(target).moving(true);
        SakuraClient client = AllCatalogs.client(bridge);
        client.start();
        bridge.messages.forEach(m -> System.out.println("[Sakura] " + m));
        client.commands().setOutput(System.out::println);

        System.out.println("Sakura SubSeries console (" + target.display() + ")");
        System.out.println("Type .help for commands. Type .modules for the module list. Type quit to stop.");

        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = in.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.equalsIgnoreCase("quit") || trimmed.equalsIgnoreCase("exit")) {
                break;
            }
            if (trimmed.startsWith(".")) {
                client.chat(trimmed);
            } else {
                System.out.println(".help, .subseries, .modules, .toggle <module>, .set <module> <setting> <value>");
            }
        }
        client.stop();
        System.out.println("Stopped. Config: " + client.config().path().toAbsolutePath());
    }
}
