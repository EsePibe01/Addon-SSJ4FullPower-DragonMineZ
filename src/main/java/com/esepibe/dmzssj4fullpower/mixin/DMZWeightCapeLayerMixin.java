package com.esepibe.dmzssj4fullpower.mixin;

import com.dragonminez.client.render.layer.DMZWeightCapeLayer;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.esepibe.dmzssj4fullpower.config.FullPowerClientConfig;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Method;

@Mixin(value = DMZWeightCapeLayer.class, remap = false)
public abstract class DMZWeightCapeLayerMixin {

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

    @Inject(method = "getArmorItemForBone", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzSsj4Fp$hideWeightCapeInSsj4(@Coerce Object bone, AbstractClientPlayer animatable, CallbackInfoReturnable<ItemStack> cir) {
        if (bone == null || animatable == null || !"armorBody".equals(dmzSsj4Fp$getBoneName(bone))) return;
        if (!FullPowerClientConfig.HIDE_CHESTPLATE_IN_SSJ4.get()) return;

        StatsData stats = StatsProvider.get(StatsCapability.INSTANCE, animatable).orElse(null);
        if (stats != null && FullPowerTracker.isSsj4Active(stats)) {
            cir.setReturnValue(null);
        }
    }
}
