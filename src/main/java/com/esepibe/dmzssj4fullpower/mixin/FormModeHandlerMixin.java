package com.esepibe.dmzssj4fullpower.mixin;

import com.dragonminez.common.init.MainEffects;
import com.dragonminez.common.init.MainSounds;
import com.dragonminez.common.network.NetworkHandler;
import com.dragonminez.common.network.S2C.StatsSyncS2C;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.util.TransformationsHelper;
import com.dragonminez.server.events.players.actionmode.FormModeHandler;
import com.esepibe.dmzssj4fullpower.config.FullPowerConfig;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import com.esepibe.dmzssj4fullpower.network.FullPowerAwakenFxS2C;
import com.esepibe.dmzssj4fullpower.network.FullPowerNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FormModeHandler.class, remap = false)
public abstract class FormModeHandlerMixin {

    @Unique
    private static boolean dmzSsj4Fp$canAscendByHoldG(ServerPlayer player, StatsData data) {
        if (player == null || data == null || !player.isAlive() || player.isSpectator()) return false;
        if (player.hasEffect(MainEffects.STUN.get())) return false;
        if (data.getStatus() == null || data.getStatus().isKnockedDown()
                || data.getStatus().isMatchFrozen() || data.getStatus().isInGodRitual()) return false;
        if (!FullPowerConfig.ENABLE_PERMANENT_MASTERY.get()) return false;
        if (!FullPowerTracker.isSaiyan(data) || !FullPowerTracker.isSsj4Active(data)) return false;
        String variant = FullPowerTracker.detectSsj4Variant(data);
        if ("NONE".equals(variant)) return false;
        if (!FullPowerTracker.isPermanentMastered(player.getUUID(), variant)) return false;
        return !FullPowerTracker.isFullPowerEffective(data);
    }

    @Inject(method = "canCharge", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzSsj4Fp$onCanCharge(ServerPlayer player, StatsData data, CallbackInfoReturnable<Boolean> cir) {
        try {
            if (dmzSsj4Fp$canAscendByHoldG(player, data)) {
                cir.setReturnValue(true);
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "handleActionCharge", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzSsj4Fp$onHandleActionCharge(ServerPlayer player, StatsData data, CallbackInfoReturnable<Integer> cir) {
        try {
            if (dmzSsj4Fp$canAscendByHoldG(player, data)) {
                cir.setReturnValue(TransformationsHelper.formChargeStep(100));
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "performAction", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzSsj4Fp$onPerformAction(ServerPlayer player, StatsData data, CallbackInfoReturnable<Boolean> cir) {
        try {
            if (!dmzSsj4Fp$canAscendByHoldG(player, data)) return;

            if (!player.isCreative() && data.getResources() != null) {
                int minKi = Math.max(1, (int) Math.round(data.getMaxEnergy() * 0.05));
                if (data.getResources().getCurrentEnergy() < minKi) {
                    player.displayClientMessage(Component.translatable("message.dragonminez.form.no_ki", minKi), true);
                    cir.setReturnValue(false);
                    return;
                }
            }

            String variant = FullPowerTracker.detectSsj4Variant(data);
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
        } catch (Throwable ignored) {
        }
    }
}
