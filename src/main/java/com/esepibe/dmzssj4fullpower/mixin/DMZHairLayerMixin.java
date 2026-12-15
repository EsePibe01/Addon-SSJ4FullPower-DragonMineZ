package com.esepibe.dmzssj4fullpower.mixin;

import com.dragonminez.client.render.hair.HairStyleResolver;
import com.dragonminez.client.render.layer.DMZHairLayer;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.esepibe.dmzssj4fullpower.client.ClientFullPowerState;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;

@Mixin(value = DMZHairLayer.class, remap = false)
public abstract class DMZHairLayerMixin {
    @Unique
    private static Field dmzSsj4Fp$resolvedField;
    @Unique
    private static Field dmzSsj4Fp$rgbFromField;
    @Unique
    private static Field dmzSsj4Fp$rgbToField;
    @Unique
    private static Field dmzSsj4Fp$forceFromField;
    @Unique
    private static Field dmzSsj4Fp$forceToField;
    @Unique
    private static boolean dmzSsj4Fp$init = false;
    @Unique
    private static Field dmzSsj4Fp$previewModeField;
    @Unique
    private static boolean dmzSsj4Fp$previewFieldChecked = false;

    @Unique
    private static boolean dmzSsj4Fp$isPreviewMode() {
        try {
            if (!dmzSsj4Fp$previewFieldChecked) {
                dmzSsj4Fp$previewFieldChecked = true;
                Class<?> skinCls = Class.forName("com.dragonminez.client.render.layer.DMZSkinLayer");
                dmzSsj4Fp$previewModeField = skinCls.getField("PREVIEW_MODE");
            }
            return dmzSsj4Fp$previewModeField != null && dmzSsj4Fp$previewModeField.getBoolean(null);
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Inject(method = "prepare", at = @At("RETURN"), remap = false)
    private void dmzSsj4Fp$onPrepare(AbstractClientPlayer animatable, CallbackInfoReturnable<Boolean> cir) {
        if (!Boolean.TRUE.equals(cir.getReturnValue()) || animatable == null) return;

        ClientFullPowerState.Entry state = ClientFullPowerState.get(animatable.getUUID());
        if (state == null) return;
        if (dmzSsj4Fp$isPreviewMode() || !state.limitBreakerActive()) return;

        StatsData stats = StatsProvider.get(StatsCapability.INSTANCE, animatable).orElse(null);
        if (!FullPowerTracker.isSsj4Gt(stats)) return;

        try {
            if (!dmzSsj4Fp$init) {
                dmzSsj4Fp$resolvedField = this.getClass().getDeclaredField("resolved");
                dmzSsj4Fp$resolvedField.setAccessible(true);
                Object r = dmzSsj4Fp$resolvedField.get(this);
                if (r != null) {
                    Class<?> rCls = r.getClass();
                    dmzSsj4Fp$rgbFromField = rCls.getField("rgbFrom");
                    dmzSsj4Fp$rgbToField = rCls.getField("rgbTo");
                    dmzSsj4Fp$forceFromField = rCls.getField("forceColorFrom");
                    dmzSsj4Fp$forceToField = rCls.getField("forceColorTo");
                    dmzSsj4Fp$init = true;
                }
            }
            if (dmzSsj4Fp$resolvedField == null || dmzSsj4Fp$rgbFromField == null) return;
            Object resolved = dmzSsj4Fp$resolvedField.get(this);
            if (resolved == null) return;

            float[] hairRgb = state.hairRgb();
            dmzSsj4Fp$rgbFromField.set(resolved, new float[]{hairRgb[0], hairRgb[1], hairRgb[2]});
            dmzSsj4Fp$rgbToField.set(resolved, new float[]{hairRgb[0], hairRgb[1], hairRgb[2]});
            dmzSsj4Fp$forceFromField.setBoolean(resolved, true);
            dmzSsj4Fp$forceToField.setBoolean(resolved, true);
            if (animatable.level() != null) {
                HairStyleResolver.publishPreviewColor(animatable.getId(), animatable.level().getGameTime(), new float[]{hairRgb[0], hairRgb[1], hairRgb[2]});
            }
        } catch (Throwable ignored) {
        }
    }
}
