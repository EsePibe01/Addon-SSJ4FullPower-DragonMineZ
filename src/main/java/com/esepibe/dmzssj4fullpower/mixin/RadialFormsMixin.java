package com.esepibe.dmzssj4fullpower.mixin;

import com.dragonminez.client.gui.radial.RadialNode;
import com.dragonminez.common.stats.StatsData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(targets = "com.dragonminez.client.gui.radial.nodes.RadialForms", remap = false)
public abstract class RadialFormsMixin {

    @Inject(method = "superForms", at = @At("RETURN"), remap = false)
    private static void dmzSsj4Fp$onSuperForms(StatsData stats, CallbackInfoReturnable<List<RadialNode>> cir) {
        // Forms are triggered directly via double-tap transform (G) when in SSJ4 GT or SSJ4 Daima with 100% mastery
    }
}
