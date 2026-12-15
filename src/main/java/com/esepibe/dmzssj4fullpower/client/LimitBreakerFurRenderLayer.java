package com.esepibe.dmzssj4fullpower.client;

import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Method;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = com.esepibe.dmzssj4fullpower.DmzSsj4FullPowerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class LimitBreakerFurRenderLayer {

    private LimitBreakerFurRenderLayer() {}

    @SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer player)) return;
        if (player.isInvisible()) return;

        try {
            if (!FullPowerTracker.isLimitBreakerFurStyleEnabled()) return;
            StatsData data = StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
            if (data == null || !FullPowerTracker.isSaiyan(data)) return;
            if (!FullPowerTracker.isSsj4Gt(data) || !FullPowerTracker.isFullPowerEffective(data)) return;

            Object renderer = event.getRenderer();
            if (renderer == null) return;

            int argb = parseHexArgb(FullPowerTracker.getLimitBreakerFurHex(), 0x55C9184A);
            float alpha = ((argb >>> 24) & 0xFF) / 255.0f;
            float red = ((argb >>> 16) & 0xFF) / 255.0f;
            float green = ((argb >>> 8) & 0xFF) / 255.0f;
            float blue = (argb & 0xFF) / 255.0f;

            PoseStack poseStack = event.getPoseStack();
            MultiBufferSource bufferSource = event.getMultiBufferSource();
            float partialTick = event.getPartialTick();
            int packedLight = event.getPackedLight();

            // Invoke reRender / getBakedModel via reflection so we never fail if GeckoLib isn't on compile classpath
            Object geoModel = invokeNoArg(renderer, "getGeoModel");
            if (geoModel == null) return;

            Object bakedModel = invokeOneArg(geoModel, "getBakedModel", ResourceLocation.class,
                    invokeOneArg(geoModel, "getModelResource", Object.class, player));
            if (bakedModel == null) {
                bakedModel = invokeNoArg(renderer, "getBakedModel");
            }
            if (bakedModel == null) return;

            ResourceLocation tex = (ResourceLocation) invokeOneArg(renderer, "getTextureLocation", Object.class, player);
            if (tex == null) return;

            RenderType tintType = RenderType.entityTranslucent(tex);
            VertexConsumer tintBuffer = bufferSource.getBuffer(tintType);

            for (Method m : renderer.getClass().getMethods()) {
                if ("reRender".equals(m.getName()) && m.getParameterCount() >= 13) {
                    try {
                        Object[] args = new Object[m.getParameterCount()];
                        // Common 14-arg signature: (bakedModel, poseStack, bufferSource, animatable, renderType, buffer, partialTick, packedLight, packedOverlay, red, green, blue, alpha)
                        args[0] = bakedModel;
                        args[1] = poseStack;
                        args[2] = bufferSource;
                        args[3] = player;
                        args[4] = tintType;
                        args[5] = tintBuffer;
                        args[6] = partialTick;
                        args[7] = packedLight;
                        args[8] = OverlayTexture.NO_OVERLAY;
                        args[9] = red;
                        args[10] = green;
                        args[11] = blue;
                        args[12] = alpha;
                        if (args.length > 13) {
                            args[13] = false;
                        }
                        m.invoke(renderer, args);
                        return;
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static Object invokeNoArg(Object target, String name) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(name);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object invokeOneArg(Object target, String name, Class<?> paramType, Object arg) {
        if (target == null || arg == null) return null;
        try {
            Method m = target.getClass().getMethod(name, paramType);
            return m.invoke(target, arg);
        } catch (Throwable ignored) {
            for (Method m : target.getClass().getMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == 1) {
                    try {
                        return m.invoke(target, arg);
                    } catch (Throwable ignored2) {
                    }
                }
            }
            return null;
        }
    }

    private static int parseHexArgb(String hex, int fallback) {
        try {
            if (hex == null) return fallback;
            String clean = hex.trim();
            if (clean.startsWith("#")) clean = clean.substring(1);
            if (clean.length() == 6) {
                int rgb = Integer.parseInt(clean, 16);
                return (0x55 << 24) | rgb;
            }
            if (clean.length() == 8) {
                return (int) Long.parseLong(clean, 16);
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }
}
