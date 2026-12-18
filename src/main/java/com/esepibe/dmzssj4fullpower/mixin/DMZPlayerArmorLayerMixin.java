package com.esepibe.dmzssj4fullpower.mixin;

import com.dragonminez.client.render.layer.DMZPlayerArmorLayer;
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

@Mixin(value = DMZPlayerArmorLayer.class, remap = false)
public abstract class DMZPlayerArmorLayerMixin {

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

    @Unique
    private static boolean dmzSsj4Fp$isChestBone(String boneName) {
        return switch (boneName) {
            case "armorBody", "armor_body",
                 "armorRightArm", "armor_right_arm",
                 "armorLeftArm", "armor_left_arm" -> true;
            default -> false;
        };
    }

    @Inject(method = "getArmorItemForBone", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzSsj4Fp$hideChestArmorInSsj4(@Coerce Object bone, AbstractClientPlayer animatable, CallbackInfoReturnable<ItemStack> cir) {
        if (bone == null || animatable == null) return;
        if (!dmzSsj4Fp$isChestBone(dmzSsj4Fp$getBoneName(bone))) return;
        if (!FullPowerClientConfig.HIDE_CHESTPLATE_IN_SSJ4.get()) return;

        StatsData stats = StatsProvider.get(StatsCapability.INSTANCE, animatable).orElse(null);
        if (stats != null && FullPowerTracker.isSsj4Active(stats)) {
            cir.setReturnValue(null);
        }
    }
}
