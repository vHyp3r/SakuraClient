package io.sakura.subseries.platform.java.mixin;

import io.sakura.subseries.platform.java.JavaBridge;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {

    @Inject(method = "interactBlock", at = @At("HEAD"), cancellable = true)
    private void onInteractBlock(HitResult hitResult, net.minecraft.util.Hand hand, float luck, CallbackInfoReturnable<net.minecraft.util.ActionResult> cri) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.player instanceof PlayerEntity player) {
            JavaBridge bridge = MinecraftClientMixin.getBridge();
            if (bridge != null) {
                bridge.postAttack(player, hitResult);
            }
        }
    }

    @Inject(method = "interactItem", at = @At("HEAD"), cancellable = true)
    private void onInteractItem(net.minecraft.util.Hand hand, CallbackInfoReturnable<net.minecraft.util.ActionResult> cri) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.player instanceof PlayerEntity player) {
            JavaBridge bridge = MinecraftClientMixin.getBridge();
            if (bridge != null) {
                bridge.postAttack(player, null);
            }
        }
    }
}
