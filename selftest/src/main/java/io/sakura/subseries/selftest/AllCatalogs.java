package io.sakura.subseries.selftest;

import io.sakura.subseries.core.SakuraClient;
import io.sakura.subseries.core.module.Module;

import java.util.ArrayList;
import java.util.List;

/** Loads all six build lines into one client. The self test and the dev console both use it. */
public final class AllCatalogs {
    private AllCatalogs() {
    }

    public static List<Module> modules() {
        List<Module> all = new ArrayList<>();
        all.addAll(io.sakura.subseries.legit.Catalogs.all());
        all.addAll(io.sakura.subseries.ghost.Catalogs.all());
        all.addAll(io.sakura.subseries.anarchy.bedrock.Catalogs.all());
        all.addAll(io.sakura.subseries.anarchy.java.Catalogs.all());
        all.addAll(io.sakura.subseries.modern.bedrock.Catalogs.all());
        all.addAll(io.sakura.subseries.modern.java.Catalogs.all());
        return all;
    }

    public static SakuraClient client(io.sakura.subseries.core.platform.ClientBridge bridge) {
        SakuraClient client = new SakuraClient(bridge);
        modules().forEach(client::install);
        return client;
    }
}
