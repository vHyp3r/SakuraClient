package io.sakura.subseries.platform.java;

import io.sakura.subseries.core.SakuraClient;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.platform.java.mixin.MinecraftClientMixin;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.world.World;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SakuraModInitializer implements ClientModInitializer {

    private static final Logger LOG = LoggerFactory.getLogger("SakuraSubSeries");

    @Override
    public void onInitializeClient() {
        MinecraftClient.getInstance().execute(() -> {
            MinecraftClient client = MinecraftClient.getInstance();
            ClientPlayerEntity player = client.player;
            World world = player != null ? player.getWorld() : null;
            if (world == null) {
                LOG.info("[Sakura] waiting for world...");
                return;
            }
            // Defer initialization until the player exists so the bridge has a world.
            client.execute(() -> {
                if (client.player == null) return;
                var bridge = new JavaBridge(client.player, client.player.getWorld());
                SakuraClient sakura = new SakuraClient(bridge);
                sakura.installAll(io.sakura.subseries.legit.Catalogs.all());
                sakura.installAll(io.sakura.subseries.ghost.Catalogs.all());
                sakura.installAll(io.sakura.subseries.modern.java.Catalogs.all());
                bridge.setSakura(sakura);
                MinecraftClientMixin.setBridge(bridge);
                sakura.start();
                LOG.info("[Sakura] Sakura SubSeries ready: {} modules for {}", sakura.modules().loaded().size(), bridge.target().display());
            });
        });
        LOG.info("[Sakura] Sakura SubSeries client initializing on Java 1.21.4");
    }
}
