package com.esepibe.dmzssj4fullpower.client;

import com.esepibe.dmzssj4fullpower.DmzSsj4FullPowerMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DmzSsj4FullPowerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class LimitBreakerClientHook {
    private LimitBreakerClientHook() {}

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        // Rendering hook is handled safely via RenderPlayerEvent.Post without compile-time GeckoLib jar dependency
    }
}
