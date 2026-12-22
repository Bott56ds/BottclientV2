package com.bottmc.client.mixin;
import com.bottmc.client.*;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
@Mixin(EndCrystalRenderer.class)
public class Crystal {
    @Inject(method = "submit", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER))
    private void bott$scale(CallbackInfo ci, @Local(argsOnly = true) PoseStack p) {
        float s = Math.max(Bott.size[3], 0.001f);
        p.scale(s, s, s);
    }
}
