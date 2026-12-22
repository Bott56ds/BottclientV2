package com.bottmc.client.mixin;
import com.bottmc.client.*;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
@Mixin(ThrownItemRenderer.class)
public class Thrown {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/ThrownItemRenderState;F)V", at = @At("TAIL"))
    private void bott$mark(Entity e, ThrownItemRenderState state, float t, CallbackInfo ci) {
        ((Scaled) state).bott$set(e instanceof ThrownEnderpearl ? Math.max(Bott.size[2], 0.001f) : 1);
    }
    @Inject(method = "submit", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER))
    private void bott$scale(CallbackInfo ci, @Local(argsOnly = true) ThrownItemRenderState state, @Local(argsOnly = true) PoseStack p) {
        float s = ((Scaled) state).bott$get();
        p.scale(s, s, s);
    }
}
