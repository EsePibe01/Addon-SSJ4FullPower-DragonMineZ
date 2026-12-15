package com.esepibe.dmzssj4fullpower.client;

import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.esepibe.dmzssj4fullpower.DmzSsj4FullPowerMod;
import com.esepibe.dmzssj4fullpower.config.FullPowerClientConfig;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import com.esepibe.dmzssj4fullpower.init.FullPowerSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = DmzSsj4FullPowerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientAwakenFx {
    private static final long SHAKE_DURATION_MS = 520L;
    private static final long VIGNETTE_DURATION_MS = 780L;
    private static final long BANNER_DURATION_MS = 3200L;

    private static volatile long startTimeMs = 0L;
    private static volatile boolean gtTheme = true;
    private static volatile float power = 0.0f;
    private static volatile boolean showBanner = false;
    private static volatile boolean isMasteryBanner = false;
    private static RitualOstSoundInstance activeRitualOst = null;

    private ClientAwakenFx() {}

    public static void trigger(boolean isGt, float intensity, boolean masteryBanner, boolean playRitualMusic, UUID sourcePlayerId) {
        gtTheme = isGt;
        if (intensity > 0.01f || masteryBanner) {
            power = Mth.clamp(intensity, 0.0f, 1.0f);
            startTimeMs = System.currentTimeMillis();
            showBanner = intensity >= 0.9f || masteryBanner;
            isMasteryBanner = masteryBanner;
        }
        if (playRitualMusic) {
            playRitualOst(isGt, sourcePlayerId);
        }
    }

    private static void playRitualOst(boolean isGt, UUID sourcePlayerId) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.getSoundManager() == null) return;
            stopRitualOstImmediate();
            SoundEvent evt = isGt ? FullPowerSounds.OST_SSJ4.get() : FullPowerSounds.OST_DAIMA_SSJ4.get();
            if (evt == null) return;
            UUID ownerId = sourcePlayerId;
            if (ownerId == null && mc.player != null) {
                ownerId = mc.player.getUUID();
            }
            RitualOstSoundInstance ost = new RitualOstSoundInstance(evt, ownerId);
            activeRitualOst = ost;
            mc.getSoundManager().play(ost);
        } catch (Throwable ignored) {
        }
    }

    public static void beginFadeOutRitualOst() {
        if (activeRitualOst != null) {
            activeRitualOst.beginFadeOut();
        }
    }

    public static void stopRitualOstImmediate() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getSoundManager() != null && activeRitualOst != null) {
                mc.getSoundManager().stop(activeRitualOst);
            }
        } catch (Throwable ignored) {
        }
        activeRitualOst = null;
    }

    public static void clear() {
        startTimeMs = 0L;
        power = 0.0f;
        showBanner = false;
        isMasteryBanner = false;
        stopRitualOstImmediate();
    }

    private static final class RitualOstSoundInstance extends AbstractTickableSoundInstance {
        private static final float FADE_STEP_PER_TICK = 0.02f; // ~2.5s smooth fade-out (50 ticks)
        private final UUID sourcePlayerId;
        private boolean fadingOut = false;
        private int ageTicks = 0;

        RitualOstSoundInstance(SoundEvent event, UUID sourcePlayerId) {
            super(event, SoundSource.MUSIC, RandomSource.create());
            this.sourcePlayerId = sourcePlayerId;
            this.looping = false;
            this.delay = 0;
            this.volume = 1.0f;
            this.pitch = 1.0f;
            this.attenuation = SoundInstance.Attenuation.NONE;
            this.relative = true;
        }

        void beginFadeOut() {
            this.fadingOut = true;
        }

        @Override
        public void tick() {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.player == null || mc.level == null) {
                this.stop();
                return;
            }

            ageTicks++;

            if (!fadingOut && sourcePlayerId != null) {
                boolean isSelf = sourcePlayerId.equals(mc.player.getUUID());
                if (isSelf) {
                    if (!mc.player.isAlive()) {
                        fadingOut = true;
                    } else if (ageTicks > 10 && ageTicks % 5 == 0) {
                        StatsData st = StatsProvider.get(StatsCapability.INSTANCE, mc.player).orElse(null);
                        String v = st != null ? FullPowerTracker.detectSsj4Variant(st) : "NONE";
                        ClientFullPowerState.Entry entry = ClientFullPowerState.get(sourcePlayerId);
                        if ("NONE".equals(v) || entry == null || !entry.isEffectiveInSsj4()) {
                            fadingOut = true;
                        }
                    }
                } else {
                    // Nearby listener: track source player's state and distance
                    Player sourcePlayer = mc.level.getPlayerByUUID(sourcePlayerId);
                    if (ageTicks > 15 && ageTicks % 5 == 0) {
                        ClientFullPowerState.Entry entry = ClientFullPowerState.get(sourcePlayerId);
                        if (sourcePlayer == null || !sourcePlayer.isAlive() || entry == null || !entry.isEffectiveInSsj4()) {
                            fadingOut = true;
                        }
                    }
                    if (!fadingOut && sourcePlayer != null) {
                        double dist = Math.sqrt(mc.player.distanceToSqr(sourcePlayer));
                        float targetVol;
                        if (dist <= 24.0) {
                            targetVol = 1.0f;
                        } else if (dist >= 56.0) {
                            targetVol = 0.05f;
                        } else {
                            float t = (float) ((dist - 24.0) / 32.0);
                            targetVol = Mth.lerp(t, 1.0f, 0.05f);
                        }
                        // Smoothly interpolate volume so moving closer/further has no abrupt jumps
                        this.volume = Mth.lerp(0.15f, this.volume, targetVol);
                    }
                }
            }

            if (fadingOut) {
                this.volume = Math.max(0.0f, this.volume - FADE_STEP_PER_TICK);
                if (this.volume <= 0.005f) {
                    this.stop();
                    if (activeRitualOst == this) {
                        activeRitualOst = null;
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (!FullPowerClientConfig.ENABLE_AWAKEN_FX.get() || startTimeMs <= 0L || power <= 0.0f) return;
        long elapsed = System.currentTimeMillis() - startTimeMs;
        if (elapsed < 0L || elapsed >= SHAKE_DURATION_MS) return;

        // Smooth exponential decay for a natural anime shockwave jolt
        float progress = elapsed / (float) SHAKE_DURATION_MS;
        float envelope = (float) Math.exp(-progress * 4.8) * (1.0f - progress) * power;
        float t = elapsed * 0.055f;

        // Subtle, crisp micro-tremor (no nauseating tilt)
        float pitchJolt = (Mth.sin(t * 2.3f) * 0.65f + Mth.cos(t * 4.1f) * 0.35f) * 1.15f * envelope;
        float yawJolt = (Mth.cos(t * 2.7f) * 0.65f + Mth.sin(t * 3.9f) * 0.35f) * 0.85f * envelope;
        float rollJolt = Mth.sin(t * 1.9f) * 0.65f * envelope;

        event.setPitch(event.getPitch() + pitchJolt);
        event.setYaw(event.getYaw() + yawJolt);
        event.setRoll(event.getRoll() + rollJolt);
    }

    public static void renderEdgeFlash(GuiGraphics g, int w, int h) {
        if (startTimeMs <= 0L) return;
        long elapsed = System.currentTimeMillis() - startTimeMs;
        if (elapsed < 0L || elapsed >= BANNER_DURATION_MS) {
            startTimeMs = 0L;
            showBanner = false;
            return;
        }

        if (FullPowerClientConfig.ENABLE_AWAKEN_FX.get() && power > 0.01f && elapsed < VIGNETTE_DURATION_MS) {
            renderSoftVignetteAndFlash(g, w, h, elapsed);
        }

        if (showBanner) {
            renderAwakenBanner(g, w, h, elapsed);
        }
    }

    private static void renderSoftVignetteAndFlash(GuiGraphics g, int w, int h, long elapsed) {
        float p = elapsed / (float) VIGNETTE_DURATION_MS;
        float fadeIn = Math.min(1.0f, elapsed / 80.0f);
        float fadeOut = (1.0f - p) * (1.0f - p);
        float strength = fadeIn * fadeOut * power;
        if (strength <= 0.005f) return;

        if (elapsed < 150L) {
            float flashP = 1.0f - (elapsed / 150.0f);
            int flashAlpha = Math.round(flashP * flashP * 42.0f * power);
            int flashRgb = gtTheme ? 0x00FF5C8D : 0x00FFE57F;
            if (flashAlpha > 1) {
                g.fill(0, 0, w, h, (flashAlpha << 24) | flashRgb);
            }
        }

        int edgeRgb = gtTheme ? 0x00C9184A : 0x00FFB300;
        int maxAlpha = Math.round(strength * (gtTheme ? 82.0f : 74.0f));
        if (maxAlpha <= 1) return;

        int edgeCol = (maxAlpha << 24) | edgeRgb;
        int clearCol = edgeRgb;

        int bandV = Math.max(24, Math.round(h * 0.16f * (0.65f + 0.35f * strength)));
        g.fillGradient(0, 0, w, bandV, edgeCol, clearCol);
        g.fillGradient(0, h - bandV, w, h, clearCol, edgeCol);

        int steps = 6;
        int bandH = Math.max(20, Math.round(w * 0.08f * (0.65f + 0.35f * strength)));
        int stepW = Math.max(2, bandH / steps);
        for (int i = 0; i < steps; i++) {
            float ratio = 1.0f - (i / (float) steps);
            int a = Math.round(maxAlpha * 0.7f * ratio * ratio);
            if (a <= 1) continue;
            int c = (a << 24) | edgeRgb;
            int lx = i * stepW;
            int rx = w - (i + 1) * stepW;
            g.fill(lx, 0, lx + stepW, h, c);
            g.fill(rx, 0, rx + stepW, h, c);
        }
    }

    private static void renderAwakenBanner(GuiGraphics g, int w, int h, long elapsed) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.font == null) return;
        Font font = mc.font;

        float alpha;
        float slideY;
        if (elapsed < 380L) {
            float p = elapsed / 380.0f;
            float ease = 1.0f - (1.0f - p) * (1.0f - p);
            alpha = ease;
            slideY = (1.0f - ease) * 10.0f;
        } else if (elapsed > 2400L) {
            float p = (elapsed - 2400L) / 800.0f;
            alpha = Mth.clamp(1.0f - p, 0.0f, 1.0f);
            slideY = -p * 6.0f;
        } else {
            alpha = 1.0f;
            slideY = 0.0f;
        }

        int aInt = Math.round(alpha * 255.0f);
        if (aInt <= 8) return;

        String titleKey;
        String subKey;
        if (isMasteryBanner) {
            titleKey = gtTheme ? "banner.dmz_ssj4fullpower.gt.title" : "banner.dmz_ssj4fullpower.daima.title";
            subKey = "banner.dmz_ssj4fullpower.mastery_complete";
        } else {
            titleKey = gtTheme ? "banner.dmz_ssj4fullpower.gt.title" : "banner.dmz_ssj4fullpower.daima.title";
            subKey = gtTheme ? "banner.dmz_ssj4fullpower.gt.subtitle" : "banner.dmz_ssj4fullpower.daima.subtitle";
        }
        String title = Component.translatable(titleKey).getString();
        String sub = Component.translatable(subKey).getString();

        int centerX = w / 2;
        int baseY = Math.round((h * 0.22f) + slideY);

        int accentRgb = gtTheme ? 0x00FF2A6D : 0x00FFD633;
        int titleRgb = gtTheme ? 0x00FFD54F : 0x00FFF176;
        int subRgb = gtTheme ? 0x00FFB3C6 : 0x00B3E5FC;

        int lineHalfW = Math.max(font.width(title), font.width(sub)) / 2 + 18;
        int lineAlpha = Math.round(alpha * 190.0f);
        int bgAlpha = Math.round(alpha * 95.0f);

        g.fill(centerX - lineHalfW - 8, baseY - 5, centerX + lineHalfW + 8, baseY + 25, (bgAlpha << 24) | 0x000A040C);
        g.fill(centerX - lineHalfW, baseY + 11, centerX + lineHalfW, baseY + 12, (lineAlpha << 24) | accentRgb);
        g.drawCenteredString(font, title, centerX, baseY, (aInt << 24) | titleRgb);
        g.drawCenteredString(font, sub, centerX, baseY + 14, (aInt << 24) | subRgb);
    }
}
