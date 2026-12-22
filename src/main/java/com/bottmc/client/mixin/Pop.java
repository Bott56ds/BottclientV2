package com.bottmc.client.mixin;
import com.bottmc.client.Bott;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ScreenEffectRenderer.class)
public class Pop {
    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true, require = 0)
    private void bott$off(CallbackInfo ci) { if (Bott.pop == 0) ci.cancel(); }
    @ModifyArg(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"), index = 0, require = 0)
    private float bott$s0(float v) { return v * Bott.pop; }
    @ModifyArg(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"), index = 1, require = 0)
    private float bott$s1(float v) { return v * Bott.pop; }
    @ModifyArg(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"), index = 2, require = 0)
    private float bott$s2(float v) { return v * Bott.pop; }
}
