package com.esepibe.dmzssj4fullpower.mixin;

import com.dragonminez.client.render.hair.HairStyleResolver;
import com.dragonminez.client.render.layer.DMZSkinLayer;
import com.dragonminez.common.stats.StatsData;
import com.esepibe.dmzssj4fullpower.client.ClientFullPowerState;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

@Mixin(value = DMZSkinLayer.class, remap = false)
public abstract class DMZSkinLayerMixin {
    @Shadow(remap = false)
    public static boolean PREVIEW_MODE;

    @Unique
    private static final float[] DMZ_FP_GT_AURA = new float[]{1.0f, 0.165f, 0.427f};      // #FF2A6D Limit Breaker
    @Unique
    private static final float[] DMZ_FP_DAIMA_AURA = new float[]{1.0f, 0.839f, 0.20f};    // #FFD633 Primal Gold

    @Unique
    private static Constructor<?> dmzSsj4Fp$overlayCtor;
    @Unique
    private static Method dmzSsj4Fp$keyMethod;
    @Unique
    private static Method dmzSsj4Fp$targetMethod;
    @Unique
    private static boolean dmzSsj4Fp$reflectionInit = false;

    @Unique
    private static float[] dmzSsj4Fp$copyRgb(float[] src) {
        return new float[]{src[0], src[1], src[2]};
    }

    @Inject(method = "resolveSsj4Overlay", at = @At("RETURN"), cancellable = true, remap = false)
    private static void dmzSsj4Fp$onResolveSsj4Overlay(AbstractClientPlayer player, StatsData stats, CallbackInfoReturnable<Object> cir) {
        Object original = cir.getReturnValue();
        if (original == null || player == null || !FullPowerTracker.isSsj4Gt(stats)) return;

        ClientFullPowerState.Entry state = ClientFullPowerState.get(player.getUUID());
        if (state == null) return;
        if (PREVIEW_MODE || !state.limitBreakerActive()) return;

        try {
            if (!dmzSsj4Fp$reflectionInit) {
                dmzSsj4Fp$reflectionInit = true;
                Class<?> overlayCls = original.getClass();
                dmzSsj4Fp$overlayCtor = overlayCls.getConstructor(String.class, float[].class, float.class);
                dmzSsj4Fp$keyMethod = overlayCls.getMethod("key");
                dmzSsj4Fp$targetMethod = overlayCls.getMethod("target");
            }
            if (dmzSsj4Fp$overlayCtor == null || dmzSsj4Fp$keyMethod == null || dmzSsj4Fp$targetMethod == null) return;

            String key = (String) dmzSsj4Fp$keyMethod.invoke(original);
            if (key == null || !key.contains("ssj4gt")) return;

            float target = (Float) dmzSsj4Fp$targetMethod.invoke(original);
            Object replaced = dmzSsj4Fp$overlayCtor.newInstance(key, dmzSsj4Fp$copyRgb(state.furRgb()), target);
            cir.setReturnValue(replaced);
            if (player.level() != null) {
                HairStyleResolver.publishPreviewColor(player.getId(), player.level().getGameTime(), dmzSsj4Fp$copyRgb(state.hairRgb()));
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "getTopAuraColor", at = @At("RETURN"), cancellable = true, remap = false)
    private void dmzSsj4Fp$onGetTopAuraColor(StatsData stats, CallbackInfoReturnable<float[]> cir) {
        if (stats == null || stats.getPlayer() == null || !FullPowerTracker.isSsj4Active(stats)) return;
        ClientFullPowerState.Entry state = ClientFullPowerState.get(stats.getPlayer().getUUID());
        if (state == null || !state.isEffectiveInSsj4()) return;

        if (state.limitBreakerActive() && FullPowerTracker.isSsj4Gt(stats)) {
            cir.setReturnValue(dmzSsj4Fp$copyRgb(DMZ_FP_GT_AURA));
        } else if ("DAIMA".equals(state.variant()) && FullPowerTracker.isSsj4Daima(stats)) {
            cir.setReturnValue(dmzSsj4Fp$copyRgb(DMZ_FP_DAIMA_AURA));
        }
    }

    @Inject(method = "applyColorTint", at = @At("RETURN"), cancellable = true, remap = false)
    private void dmzSsj4Fp$onApplyColorTint(float[] rgb, StatsData stats, CallbackInfoReturnable<float[]> cir) {
        float[] current = cir.getReturnValue();
        if (current == null || current.length < 3 || stats == null || stats.getPlayer() == null || !FullPowerTracker.isSsj4Active(stats)) return;

        ClientFullPowerState.Entry state = ClientFullPowerState.get(stats.getPlayer().getUUID());
        if (state == null || !state.isEffectiveInSsj4()) return;

        float[] tint;
        float strength;
        if (state.limitBreakerActive() && FullPowerTracker.isSsj4Gt(stats)) {
            tint = DMZ_FP_GT_AURA;
            strength = 0.12f;
        } else if ("DAIMA".equals(state.variant()) && FullPowerTracker.isSsj4Daima(stats)) {
            tint = DMZ_FP_DAIMA_AURA;
            strength = 0.10f;
        } else {
            return;
        }

        float[] out = new float[]{
                Mth.clamp(current[0] * (1.0f - strength) + tint[0] * strength, 0.0f, 1.0f),
                Mth.clamp(current[1] * (1.0f - strength) + tint[1] * strength, 0.0f, 1.0f),
                Mth.clamp(current[2] * (1.0f - strength) + tint[2] * strength, 0.0f, 1.0f)
        };
        cir.setReturnValue(out);
    }
}
