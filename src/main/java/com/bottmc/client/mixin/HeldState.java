package com.bottmc.client.mixin;
import com.bottmc.client.*;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.item.ItemStackRenderState;
@Mixin(ItemStackRenderState.class)
public class HeldState implements Scaled {
    @Unique private float bott$s = 1;
    public void bott$set(float s) { bott$s = s; }
    public float bott$get() { return bott$s; }
    @Inject(method = "submit", at = @At("HEAD"))
    private void bott$push(CallbackInfo ci, @Local(argsOnly = true) PoseStack p) { p.pushPose(); p.scale(bott$s, bott$s, bott$s); }
    @Inject(method = "submit", at = @At("RETURN"))
    private void bott$pop(CallbackInfo ci, @Local(argsOnly = true) PoseStack p) { p.popPose(); }
}
