package com.esepibe.dmzssj4fullpower.mixin;

import com.dragonminez.common.init.MainEffects;
import com.dragonminez.common.init.MainSounds;
import com.dragonminez.common.network.C2S.ExecuteActionC2S;
import com.dragonminez.common.network.NetworkHandler;
import com.dragonminez.common.network.S2C.StatsSyncS2C;
import com.dragonminez.common.stats.StatsData;
import com.esepibe.dmzssj4fullpower.config.FullPowerConfig;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import com.esepibe.dmzssj4fullpower.network.FullPowerAwakenFxS2C;
import com.esepibe.dmzssj4fullpower.network.FullPowerNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ExecuteActionC2S.class, remap = false)
public abstract class ExecuteActionC2SMixin {

    @Inject(method = "instantTransformForm", at = @At("HEAD"), cancellable = true, remap = false)
    private static void dmzSsj4Fp$onInstantTransformForm(ServerPlayer player, StatsData data, CallbackInfoReturnable<Boolean> cir) {
        if (player == null || data == null || !player.isAlive() || player.isSpectator()) return;
        if (player.hasEffect(MainEffects.STUN.get())) return;
        if (data.getStatus() == null || data.getStatus().isKnockedDown()
                || data.getStatus().isMatchFrozen() || data.getStatus().isInGodRitual()) return;
        if (!FullPowerConfig.ENABLE_PERMANENT_MASTERY.get()) return;
        if (!FullPowerTracker.isSaiyan(data) || !FullPowerTracker.isSsj4Active(data)) return;

        String variant = FullPowerTracker.detectSsj4Variant(data);
        if ("NONE".equals(variant)) return;
        if (!FullPowerTracker.isPermanentMastered(player.getUUID(), variant)) return;
        if (FullPowerTracker.isFullPowerEffective(data)) return;

        if (!player.isCreative() && data.getResources() != null) {
            int minKi = Math.max(1, (int) Math.round(data.getMaxEnergy() * 0.05));
            if (data.getResources().getCurrentEnergy() < minKi) {
                player.displayClientMessage(Component.translatable("message.dragonminez.form.no_ki_instant", minKi), true);
                cir.setReturnValue(false);
                return;
            }
        }

        // Instant ascend (double-tap G / instant transform while in SSJ4 GT or SSJ4 Daima with 100% mastery)
        FullPowerTracker.setPermanentSuppressed(player.getUUID(), false);
        FullPowerTracker.setActiveVariant(player.getUUID(), variant);

        boolean isGt = "GT".equals(variant);
        if (player.level() != null) {
            try {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        MainSounds.AURA_START.get(), SoundSource.PLAYERS, 0.9f, isGt ? 0.78f : 1.12f);
            } catch (Throwable ignored) {
            }
        }

        try {
            NetworkHandler.sendToTrackingEntityAndSelf(new StatsSyncS2C(player), player);
        } catch (Throwable ignored) {
        }
        player.displayClientMessage(
                Component.translatable(isGt ? "status.dmz_ssj4fullpower.form_lb" : "status.dmz_ssj4fullpower.form_daima_fp"),
                true
        );
        FullPowerTracker.syncToClients(player, data);
        FullPowerNetwork.sendToPlayer(player, new FullPowerAwakenFxS2C(isGt, 1.0f, false, false, player.getUUID()));
        cir.setReturnValue(true);
    }

    @Inject(method = "descendForm", at = @At("HEAD"), cancellable = true, remap = false)
    private static void dmzSsj4Fp$onDescendForm(ServerPlayer player, StatsData data, boolean force, CallbackInfo ci) {
        if (player == null || data == null) return;
        if (!FullPowerTracker.isSaiyan(data) || !FullPowerTracker.isSsj4Active(data)) return;
        if (!FullPowerTracker.isFullPowerEffective(data)) return;

        // Descend 1 step: from SSJ4 GT Limit Breaker -> SSJ4 GT, or SSJ4 Daima Full Power -> SSJ4 Daima
        if (FullPowerTracker.getRemainingTicks(player.getUUID()) > 0) {
            FullPowerTracker.setRemainingTicks(player, 0);
        } else {
            FullPowerTracker.setPermanentSuppressed(player.getUUID(), true);
        }

        if (player.level() != null) {
            try {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        MainSounds.AURA_START.get(), SoundSource.PLAYERS, 0.55f, 0.65f);
            } catch (Throwable ignored) {
            }
        }

        try {
            NetworkHandler.sendToTrackingEntityAndSelf(new StatsSyncS2C(player), player);
        } catch (Throwable ignored) {
        }
        FullPowerTracker.syncToClients(player, data);
        ci.cancel();
    }
}
