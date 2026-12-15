package com.esepibe.dmzssj4fullpower.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@OnlyIn(Dist.CLIENT)
public final class ClientFullPowerState {
    public record Entry(
            int remainingTicks,
            int maxDurationTicks,
            int cooldownTicks,
            int maxCooldownTicks,
            float channelProgress,
            int activeDonors,
            int requiredDonors,
            double mastery,
            double masteryGt,
            double masteryDaima,
            String variant,
            boolean limitBreakerActive,
            boolean suppressed,
            float[] furRgb,
            float[] hairRgb,
            long syncedAtTick
    ) {
        public float smoothRemainingTicks(long currentTick, float partialTick) {
            if (remainingTicks <= 0) return 0.0f;
            float elapsed = Math.max(0.0f, (currentTick - syncedAtTick) + partialTick);
            return Math.max(0.0f, remainingTicks - elapsed);
        }

        public float smoothCooldownTicks(long currentTick, float partialTick) {
            if (cooldownTicks <= 0) return 0.0f;
            float elapsed = Math.max(0.0f, (currentTick - syncedAtTick) + partialTick);
            return Math.max(0.0f, cooldownTicks - elapsed);
        }

        public boolean isEffectiveInSsj4() {
            if (suppressed) return false;
            boolean inSsj4 = "GT".equals(variant) || "DAIMA".equals(variant);
            if (!inSsj4) return false;
            return remainingTicks > 0 || mastery >= 100.0;
        }
    }

    private static final Map<UUID, Entry> STATES = new ConcurrentHashMap<>();

    private ClientFullPowerState() {}

    public static void update(UUID id, int remainingTicks, int maxDurationTicks,
                              int cooldownTicks, int maxCooldownTicks, float channelProgress,
                              int activeDonors, int requiredDonors,
                              double mastery, double masteryGt, double masteryDaima,
                              String variant, boolean limitBreakerActive,
                              boolean suppressed, String furHex, String hairHex) {
        if (id == null) return;
        long now = 0L;
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.level != null) {
            now = mc.level.getGameTime();
        }
        STATES.put(id, new Entry(
                Math.max(0, remainingTicks),
                Math.max(20, maxDurationTicks),
                Math.max(0, cooldownTicks),
                Math.max(20, maxCooldownTicks),
                Math.max(0.0f, Math.min(1.0f, channelProgress)),
                Math.max(0, activeDonors),
                Math.max(1, requiredDonors),
                mastery,
                masteryGt,
                masteryDaima,
                variant == null ? "NONE" : variant,
                limitBreakerActive,
                suppressed,
                hexToRgb(furHex, new float[]{0.788f, 0.094f, 0.290f}),
                hexToRgb(hairHex, new float[]{1.0f, 0.165f, 0.427f}),
                now
        ));
    }

    public static Entry get(UUID id) {
        return id == null ? null : STATES.get(id);
    }

    public static void remove(UUID id) {
        if (id != null) STATES.remove(id);
    }

    public static void clear() {
        STATES.clear();
    }

    private static float[] hexToRgb(String hex, float[] fallback) {
        try {
            if (hex == null) return fallback;
            String clean = hex.trim();
            if (clean.startsWith("#")) clean = clean.substring(1);
            if (clean.length() != 6) return fallback;
            int rgb = Integer.parseInt(clean, 16);
            return new float[]{
                    ((rgb >> 16) & 0xFF) / 255.0f,
                    ((rgb >> 8) & 0xFF) / 255.0f,
                    (rgb & 0xFF) / 255.0f
            };
        } catch (Throwable ignored) {
            return fallback;
        }
    }
}
