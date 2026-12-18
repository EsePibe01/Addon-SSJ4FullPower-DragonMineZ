package com.esepibe.dmzssj4fullpower.mixin;

import com.dragonminez.client.render.layer.DMZCustomArmorLayer;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.esepibe.dmzssj4fullpower.config.FullPowerClientConfig;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

@Mixin(value = DMZCustomArmorLayer.class, remap = false)
public abstract class DMZCustomArmorLayerMixin {

    @Unique
    private static Method dmzSsj4Fp$boneGetName;

    @Unique
    private static String dmzSsj4Fp$getBoneName(Object bone) {
        if (bone == null) return "";
        try {
            if (dmzSsj4Fp$boneGetName == null) {
                dmzSsj4Fp$boneGetName = bone.getClass().getMethod("getName");
            }
            Object name = dmzSsj4Fp$boneGetName.invoke(bone);
            return name instanceof String s ? s : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    @Inject(method = "renderForBone", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzSsj4Fp$hideCustomChestArmorInSsj4(PoseStack poseStack, AbstractClientPlayer animatable, @Coerce Object playerBone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay, CallbackInfo ci) {
        if (animatable == null || playerBone == null || !"body".equals(dmzSsj4Fp$getBoneName(playerBone))) return;
        if (!FullPowerClientConfig.HIDE_CHESTPLATE_IN_SSJ4.get()) return;

        StatsData stats = StatsProvider.get(StatsCapability.INSTANCE, animatable).orElse(null);
        if (stats != null && FullPowerTracker.isSsj4Active(stats)) {
            ci.cancel();
        }
    }
}
