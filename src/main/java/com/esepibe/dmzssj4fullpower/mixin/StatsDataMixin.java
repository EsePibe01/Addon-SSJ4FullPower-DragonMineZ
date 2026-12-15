package com.esepibe.dmzssj4fullpower.mixin;

import com.dragonminez.common.stats.StatsData;
import com.esepibe.dmzssj4fullpower.config.FullPowerConfig;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = StatsData.class, remap = false)
public abstract class StatsDataMixin {

    @Unique
    private static boolean dmzSsj4Fp$isExcludedStat(String statName) {
        if (statName == null) return true;
        String u = statName.trim().toUpperCase();
        return "VIT".equals(u) || "ENE".equals(u) || "VITALITY".equals(u) || "ENERGY".equals(u)
                || "STM".equals(u) || "STAMINA".equals(u)
                || "MAX_HEALTH".equals(u) || "MAX_ENERGY".equals(u) || "MAX_STAMINA".equals(u);
    }

    @Unique
    private static double dmzSsj4Fp$resolveSharedMultiplier(String statName) {
        if (dmzSsj4Fp$isExcludedStat(statName)) return 1.0;
        double extraBonus = Math.max(0.0, FullPowerConfig.EXTRA_MULTIPLIER_BONUS.get());
        if (extraBonus <= 0.0) return 1.0;
        String u = statName.trim().toUpperCase();
        boolean boosted = switch (u) {
            case "STR", "SKP", "PWR", "RES", "DEF", "RESISTANCE", "DEFENSE", "SPEED" -> true;
            default -> false;
        };
        return boosted ? (1.0 + extraBonus) : 1.0;
    }

    @Unique
    private static double dmzSsj4Fp$resolveSharedDrainFactor() {
        double reduction = Math.max(0.0, Math.min(0.90, FullPowerConfig.KI_DRAIN_REDUCTION.get()));
        return 1.0 - reduction;
    }

    @Inject(method = "getTotalMultiplier", at = @At("RETURN"), cancellable = true, remap = false)
    private void dmzSsj4Fp$onGetTotalMultiplier(String statName, CallbackInfoReturnable<Double> cir) {
        if (dmzSsj4Fp$isExcludedStat(statName) || cir.getReturnValue() == null) return;
        try {
            StatsData self = (StatsData) (Object) this;
            if (!FullPowerTracker.isFullPowerEffective(self)) return;
            String variant = FullPowerTracker.detectSsj4Variant(self);
            if ("NONE".equals(variant)) return;
            double mult = dmzSsj4Fp$resolveSharedMultiplier(statName);
            if (mult > 1.0) {
                cir.setReturnValue(cir.getReturnValue() * mult);
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "getEffectiveEnergyDrain", at = @At("RETURN"), cancellable = true, remap = false)
    private void dmzSsj4Fp$onGetEffectiveEnergyDrain(CallbackInfoReturnable<Double> cir) {
        Double cur = cir.getReturnValue();
        if (cur == null || cur <= 0.0) return;
        try {
            StatsData self = (StatsData) (Object) this;
            if (!FullPowerTracker.isFullPowerEffective(self)) return;
            String variant = FullPowerTracker.detectSsj4Variant(self);
            if ("NONE".equals(variant)) return;
            double factor = dmzSsj4Fp$resolveSharedDrainFactor();
            cir.setReturnValue(cur * factor);
        } catch (Throwable ignored) {
        }
    }
}
