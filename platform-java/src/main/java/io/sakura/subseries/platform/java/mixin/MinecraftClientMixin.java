package io.sakura.subseries.platform.java.mixin;

import io.sakura.subseries.platform.java.JavaBridge;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    // The SakuraClient is created in the initializer and stored on the bridge.
    // We keep a weak reference to it so the mixin can forward ticks.
    private static volatile JavaBridge bridge;

    public static void setBridge(JavaBridge b) {
        bridge = b;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (client.player instanceof ClientPlayerEntity player) {
            if (bridge != null) {
                bridge.tick(player, player.getWorld());
            }
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void onRender(CallbackInfo ci) {
        if (bridge != null) {
            bridge.frame();
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void onKey(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cri) {
        if (bridge != null) {
            boolean handled = bridge.key(keyCode);
            if (handled) {
                cri.setReturnValue(true);
            }
        }
    }

    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    private void onChat(String message, CallbackInfoReturnable<Boolean> cri) {
        if (bridge != null) {
            boolean handled = bridge.chat(message);
            if (handled) {
                cri.setReturnValue(true);
            }
        }
    }

    // Expose the bridge to the initializer's thread.
    public static JavaBridge getBridge() {
        return bridge;
    }
}
