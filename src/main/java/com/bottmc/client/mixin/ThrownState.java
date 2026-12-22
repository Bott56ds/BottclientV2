package com.bottmc.client.mixin;
import com.bottmc.client.*;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
@Mixin(ThrownItemRenderState.class)
public class ThrownState implements Scaled {
    @Unique private float bott$s = 1;
    public void bott$set(float s) { bott$s = s; }
    public float bott$get() { return bott$s; }
}
