package com.esepibe.dmzssj4fullpower.mixin;

import com.dragonminez.client.render.effects.AuraBorderRenderer;
import com.dragonminez.common.stats.StatsData;
import com.esepibe.dmzssj4fullpower.client.ClientFullPowerState;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AuraBorderRenderer.class, remap = false)
public abstract class AuraBorderRendererMixin {
    @Unique
    private static final float[] DMZ_FP_GT_BORDER = new float[]{1.0f, 0.165f, 0.427f};    // #FF2A6D Limit Breaker
    @Unique
    private static final float[] DMZ_FP_DAIMA_BORDER = new float[]{1.0f, 0.839f, 0.20f};  // #FFD633 Primal Gold

    @Inject(method = "playerColor", at = @At("RETURN"), cancellable = true, remap = false)
    private static void dmzSsj4Fp$onPlayerColor(Player player, StatsData stats, CallbackInfoReturnable<float[]> cir) {
        if (player == null || stats == null || player.isSpectator() || player.isInvisible()) return;
        try {
            if (!FullPowerTracker.isSsj4Active(stats)) return;
            ClientFullPowerState.Entry state = ClientFullPowerState.get(player.getUUID());
            if (state == null || !state.isEffectiveInSsj4()) return;

            if (state.limitBreakerActive() && FullPowerTracker.isSsj4Gt(stats)) {
                cir.setReturnValue(new float[]{DMZ_FP_GT_BORDER[0], DMZ_FP_GT_BORDER[1], DMZ_FP_GT_BORDER[2]});
            } else if ("DAIMA".equals(state.variant()) && FullPowerTracker.isSsj4Daima(stats)) {
                cir.setReturnValue(new float[]{DMZ_FP_DAIMA_BORDER[0], DMZ_FP_DAIMA_BORDER[1], DMZ_FP_DAIMA_BORDER[2]});
            }
        } catch (Throwable ignored) {
        }
    }
}
