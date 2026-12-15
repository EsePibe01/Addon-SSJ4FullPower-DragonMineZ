package com.esepibe.dmzssj4fullpower.client;

import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.esepibe.dmzssj4fullpower.DmzSsj4FullPowerMod;
import com.esepibe.dmzssj4fullpower.config.FullPowerClientConfig;
import com.esepibe.dmzssj4fullpower.config.FullPowerConfig;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod.EventBusSubscriber(modid = DmzSsj4FullPowerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DbzFullPowerHud {
    static final int BOX_W = 180;
    static final int FP_H = 38;
    static final int CH_H = 28;
    static final int CD_H = 24;
    static final int GAP = 6;

    static final int V_BOX_W = 58;
    static final int V_FP_H = 124;
    static final int V_CD_H = 82;

    private static volatile int runtimeCustomX = Integer.MIN_VALUE;
    private static volatile int runtimeCustomY = Integer.MIN_VALUE;
    private static volatile Boolean runtimeVertical = null;
    private static volatile Double runtimeScale = null;
    private static volatile String runtimeStyle = null;

    public static final KeyMapping OPEN_HUD_EDITOR_KEY = new KeyMapping(
            "key.dmz_ssj4fullpower.hud_editor",
            InputConstants.Type.KEYSYM,
            InputConstants.UNKNOWN.getValue(),
            "key.categories.dmz_ssj4fullpower"
    );

    private DbzFullPowerHud() {}

    static boolean isVertical() {
        return runtimeVertical != null ? runtimeVertical : FullPowerClientConfig.DBZ_HUD_VERTICAL.get();
    }

    static float getScale() {
        double raw = runtimeScale != null ? runtimeScale : FullPowerClientConfig.DBZ_HUD_SCALE.get();
        return (float) Mth.clamp(raw, 0.6, 1.8);
    }

    static String getStyle() {
        String raw = runtimeStyle != null ? runtimeStyle : FullPowerClientConfig.DBZ_HUD_STYLE.get();
        if (raw == null) return "DBZ_CLASSIC";
        String up = raw.trim().toUpperCase(Locale.ROOT);
        return switch (up) {
            case "DB_SUPER", "DB_GT", "SCOUTER", "DBZ_CLASSIC" -> up;
            default -> "DBZ_CLASSIC";
        };
    }

    static void setCustomPosition(int x, int y) {
        runtimeCustomX = x;
        runtimeCustomY = y;
    }

    static void setLayoutOptions(boolean vertical, double scale, String style) {
        runtimeVertical = vertical;
        runtimeScale = Mth.clamp(scale, 0.6, 1.8);
        runtimeStyle = style;
    }

    static void resetCustomPosition() {
        runtimeCustomX = -1;
        runtimeCustomY = -1;
        runtimeVertical = false;
        runtimeScale = 1.0;
        runtimeStyle = "DBZ_CLASSIC";
        try {
            FullPowerClientConfig.DBZ_HUD_CUSTOM_X.set(-1);
            FullPowerClientConfig.DBZ_HUD_CUSTOM_Y.set(-1);
            FullPowerClientConfig.DBZ_HUD_VERTICAL.set(false);
            FullPowerClientConfig.DBZ_HUD_SCALE.set(1.0);
            FullPowerClientConfig.DBZ_HUD_STYLE.set("DBZ_CLASSIC");
            FullPowerClientConfig.SPEC.save();
        } catch (Throwable ignored) {
        }
    }

    static int[] resolvePosition(int screenWidth, int screenHeight, int scaledW, int scaledH) {
        int cx = runtimeCustomX != Integer.MIN_VALUE ? runtimeCustomX : FullPowerClientConfig.DBZ_HUD_CUSTOM_X.get();
        int cy = runtimeCustomY != Integer.MIN_VALUE ? runtimeCustomY : FullPowerClientConfig.DBZ_HUD_CUSTOM_Y.get();

        if (cx >= 0 && cy >= 0) {
            return new int[]{
                    Mth.clamp(cx, 2, Math.max(2, screenWidth - scaledW - 2)),
                    Mth.clamp(cy, 2, Math.max(2, screenHeight - scaledH - 2))
            };
        }

        int marginX = FullPowerClientConfig.DBZ_HUD_OFFSET_X.get();
        int marginY = FullPowerClientConfig.DBZ_HUD_OFFSET_Y.get();
        String raw = FullPowerClientConfig.DBZ_HUD_ANCHOR.get();
        String anchor = raw == null ? "BOTTOM_LEFT" : raw.trim().toUpperCase(Locale.ROOT);

        int startX = anchor.endsWith("RIGHT") ? (screenWidth - scaledW - marginX) : marginX;
        int startY = anchor.startsWith("BOTTOM") ? (screenHeight - scaledH - marginY) : marginY;
        return new int[]{
                Mth.clamp(startX, 2, Math.max(2, screenWidth - scaledW - 2)),
                Mth.clamp(startY, 2, Math.max(2, screenHeight - scaledH - 2))
        };
    }

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "dbz_ssj4_fullpower_hud", DbzFullPowerHud::renderHud);
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_HUD_EDITOR_KEY);
    }

    private static void renderHud(net.minecraftforge.client.gui.overlay.ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.options.hideGui) return;
            ClientAwakenFx.renderEdgeFlash(graphics, screenWidth, screenHeight);
            if (!FullPowerClientConfig.ENABLE_DBZ_HUD.get() || mc.screen instanceof DbzHudEditorScreen) return;
            Player player = mc.player;
            if (player == null || !player.isAlive() || player.level() == null) return;

            StatsData data = StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
            if (data == null || !FullPowerTracker.isSaiyan(data)) return;

            String localVariant = FullPowerTracker.detectSsj4Variant(data);
            boolean inSsj4 = "GT".equals(localVariant) || "DAIMA".equals(localVariant);
            if (!inSsj4) return;

            ClientFullPowerState.Entry state = ClientFullPowerState.get(player.getUUID());
            if (state == null) return;

            if (FullPowerConfig.ENABLE_PERMANENT_MASTERY.get() && state.mastery() >= 100.0) return;

            long gameTime = player.level().getGameTime();
            float animTime = (gameTime + partialTick) * 0.14f;
            float smoothFpTicks = state.smoothRemainingTicks(gameTime, partialTick);
            float smoothCdTicks = state.smoothCooldownTicks(gameTime, partialTick);
            float channelProg = state.channelProgress();

            boolean showFp = smoothFpTicks > 0.5f;
            boolean showChannel = !showFp && channelProg > 0.005f;
            boolean showCd = !showFp && smoothCdTicks > 0.5f;

            if (!showFp && !showChannel && !showCd) return;

            boolean vertical = isVertical();
            float scale = getScale();
            String style = getStyle();

            int baseW = vertical ? V_BOX_W : BOX_W;
            int baseH = 0;
            if (vertical) {
                if (showFp) baseH += V_FP_H;
                if (showChannel) baseH += (baseH > 0 ? GAP : 0) + V_CD_H;
                if (showCd) baseH += (baseH > 0 ? GAP : 0) + V_CD_H;
            } else {
                if (showFp) baseH += FP_H;
                if (showChannel) baseH += (baseH > 0 ? GAP : 0) + CH_H;
                if (showCd) baseH += (baseH > 0 ? GAP : 0) + CD_H;
            }

            int scaledW = Math.round(baseW * scale);
            int scaledH = Math.round(baseH * scale);
            int[] pos = resolvePosition(screenWidth, screenHeight, scaledW, scaledH);
            Font font = mc.font;

            graphics.pose().pushPose();
            graphics.pose().translate(pos[0], pos[1], 0.0f);
            graphics.pose().scale(scale, scale, 1.0f);

            int cursorY = 0;
            if (showFp) {
                boolean isGt = "GT".equals(localVariant);
                if (vertical) {
                    renderVerticalFullPowerCard(graphics, font, 0, cursorY, V_BOX_W, V_FP_H, isGt,
                            state.limitBreakerActive(), smoothFpTicks, state.maxDurationTicks(), state.mastery(), animTime, style);
                    cursorY += V_FP_H + GAP;
                } else {
                    renderFullPowerCard(graphics, font, 0, cursorY, BOX_W, FP_H, isGt,
                            state.limitBreakerActive(), smoothFpTicks, state.maxDurationTicks(), state.mastery(), animTime, style);
                    cursorY += FP_H + GAP;
                }
            }

            if (showChannel) {
                if (vertical) {
                    renderVerticalChannelCard(graphics, font, 0, cursorY, V_BOX_W, V_CD_H, channelProg, state.activeDonors(), state.requiredDonors(), animTime, style);
                    cursorY += V_CD_H + GAP;
                } else {
                    renderChannelCard(graphics, font, 0, cursorY, BOX_W, CH_H, channelProg, state.activeDonors(), state.requiredDonors(), animTime, style);
                    cursorY += CH_H + GAP;
                }
            }

            if (showCd) {
                if (vertical) {
                    renderVerticalCooldownCard(graphics, font, 0, cursorY, V_BOX_W, V_CD_H, smoothCdTicks, state.maxCooldownTicks(), animTime, style);
                } else {
                    renderCooldownCard(graphics, font, 0, cursorY, BOX_W, CD_H, smoothCdTicks, state.maxCooldownTicks(), animTime, style);
                }
            }

            graphics.pose().popPose();
        } catch (Throwable ignored) {
        }
    }

    private static void drawCardBackdrop(GuiGraphics g, int x, int y, int w, int h, boolean isGt, int accentMain, int accentEdge, float pulse, String style) {
        if ("SCOUTER".equals(style)) {
            int scouterBg = isGt ? 0xC41A0412 : 0xC4061C12;
            int scouterGrid = isGt ? 0x22FF4081 : 0x2269F0AE;
            int scouterLine = isGt ? 0xEEFF2A6D : 0xEE69F0AE;
            g.fill(x, y, x + w, y + h, scouterBg);
            // Subtle horizontal scanlines
            for (int sy = y + 3; sy < y + h - 2; sy += 4) {
                g.fill(x + 2, sy, x + w - 2, sy + 1, scouterGrid);
            }
            // Tactical corner brackets
            int c = 7;
            g.fill(x, y, x + c, y + 1, scouterLine);
            g.fill(x, y, x + 1, y + c, scouterLine);
            g.fill(x + w - c, y, x + w, y + 1, scouterLine);
            g.fill(x + w - 1, y, x + w, y + c, scouterLine);
            g.fill(x, y + h - 1, x + c, y + h, scouterLine);
            g.fill(x, y + h - c, x + 1, y + h, scouterLine);
            g.fill(x + w - c, y + h - 1, x + w, y + h, scouterLine);
            g.fill(x + w - 1, y + h - c, x + w, y + h, scouterLine);
            return;
        }

        if ("DB_SUPER".equals(style)) {
            // Sleek Tournament of Power / Divine dark glass + neon trim
            int glowA = (int) (34 + pulse * 42);
            int neon = isGt ? 0xFFFF2A6D : 0xFF40C4FF;
            g.fill(x - 1, y - 1, x + w + 1, y + h + 1, (glowA << 24) | (neon & 0x00FFFFFF));
            g.fillGradient(x, y, x + w, y + h, 0xE60B0D18, 0xF005060C);
            // Top & bottom thin neon rails
            g.fill(x + 2, y, x + w - 2, y + 1, neon);
            g.fill(x + 2, y + h - 1, x + w - 2, y + h, accentEdge);
            // Inner subtle sheen at top
            g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x22FFFFFF);
            // Left power accent pip
            g.fill(x, y + 3, x + 2, y + h - 3, neon);
            return;
        }

        if ("DB_GT".equals(style)) {
            // Primal GT obsidian-crimson metallic frame with molten gold corners
            int glowA = (int) (42 + pulse * 52);
            g.fill(x - 2, y - 2, x + w + 2, y + h + 2, (glowA << 24) | (accentMain & 0x00FFFFFF));
            g.fillGradient(x, y, x + w, y + h, 0xEB220610, 0xF20D0206);
            // Double metallic border
            g.fill(x, y, x + w, y + 1, 0xFFFFC82C);
            g.fill(x, y + h - 1, x + w, y + h, 0xFFB71C1C);
            g.fill(x, y, x + 1, y + h, 0xFFE53935);
            g.fill(x + w - 1, y, x + w, y + h, 0xFFE53935);
            // Gold corner rivets
            g.fill(x, y, x + 4, y + 2, 0xFFFFD54F);
            g.fill(x + w - 4, y, x + w, y + 2, 0xFFFFD54F);
            g.fill(x, y + h - 2, x + 4, y + h, 0xFFFFD54F);
            g.fill(x + w - 4, y + h - 2, x + w, y + h, 0xFFFFD54F);
            return;
        }

        // DBZ_CLASSIC (Budokai / Tenkaichi refined style)
        int bgTop = isGt ? 0xE21A0714 : 0xE2160A14;
        int bgBot = isGt ? 0xEE0A0208 : 0xEE09040C;
        int glowAlpha = (int) (36 + pulse * 44);
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, (glowAlpha << 24) | (accentMain & 0x00FFFFFF));
        g.fillGradient(x, y, x + w, y + h, bgTop, bgBot);
        g.fill(x, y, x + 3, y + h, accentMain);
        g.fill(x, y, x + w, y + 1, accentEdge);
        g.fill(x, y + h - 1, x + w, y + h, accentMain);
        g.fill(x + w - 1, y, x + w, y + h, accentEdge);
        g.fill(x + 3, y + 1, x + w - 1, y + 2, 0x1EFFFFFF);
    }

    static void renderFullPowerCard(GuiGraphics g, Font font, int x, int y, int w, int h,
                                    boolean isGt, boolean limitBreaker,
                                    float smoothTicks, int maxTicks, double mastery, float animTime, String style) {
        float ratio = Mth.clamp(smoothTicks / Math.max(20.0f, (float) maxTicks), 0.0f, 1.0f);
        int totalSec = Math.max(0, Mth.ceil(smoothTicks / 20.0f));
        String timerText = (totalSec / 60) + ":" + String.format(Locale.ROOT, "%02d", totalSec % 60);
        float pulse = 0.5f + 0.5f * Mth.sin(animTime * 1.4f);

        int accentMain = isGt ? (limitBreaker ? 0xFFFF2A6D : 0xFFE53935) : 0xFFFFD633;
        int accentEdge = isGt ? 0xFFFFC82C : 0xFF82C9FF;
        int barStart = isGt ? 0xFFB00E3F : 0xFF9E0B4B;
        int barEnd = isGt ? 0xFFFF4D8D : 0xFFFFD633;
        if ("DB_SUPER".equals(style)) {
            barStart = isGt ? 0xFF8E0E4F : 0xFF0277BD;
            barEnd = isGt ? 0xFFFF4081 : 0xFF40C4FF;
        } else if ("SCOUTER".equals(style)) {
            barStart = isGt ? 0xFF880E4F : 0xFF1B5E20;
            barEnd = isGt ? 0xFFFF4081 : 0xFF69F0AE;
        }
        int badgeBg = isGt ? 0xAA5A0824 : 0xAA3A0A22;

        drawCardBackdrop(g, x, y, w, h, isGt, accentMain, accentEdge, pulse, style);

        String title = isGt ? (limitBreaker ? "SSJ4 Limit Breaker" : "SSJ4 Full Power") : "SSJ4 Daima Full Power";
        int titleColor = "SCOUTER".equals(style) ? (isGt ? 0xFFFF80AB : 0xFF69F0AE)
                : ("DB_SUPER".equals(style) ? (isGt ? 0xFFFF80AB : 0xFF80D8FF) : (isGt ? 0xFFFFD54F : 0xFFFFE57F));
        g.drawString(font, title, x + 7, y + 4, titleColor, true);

        int timerColor = totalSec <= 15 && ((int) (animTime * 2) % 2 == 0) ? 0xFFFFFFFF : 0xFFFF6E6E;
        int timerW = font.width(timerText);
        g.fill(x + w - timerW - 10, y + 3, x + w - 4, y + 13, badgeBg);
        g.drawString(font, timerText, x + w - timerW - 7, y + 4, timerColor, true);

        int barX = x + 7;
        int barY = y + 16;
        int barW = w - 14;
        int barH = 6;

        // Recessed bar track
        g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF07030A);
        g.fill(barX, barY, barX + barW, barY + barH, 0xFF1D0E1B);

        int fillW = Math.round(barW * ratio);
        if (fillW > 0) {
            g.fillGradient(barX, barY, barX + fillW, barY + barH, barEnd, barStart);
            // Specular highlight along top edge
            g.fill(barX, barY, barX + fillW, barY + 1, 0xBBFFFFFF);
            g.fill(barX, barY + 1, barX + fillW, barY + 2, 0x33FFFFFF);

            // Animated Ki surge wave
            int waveW = 22;
            int travel = barW + waveW;
            int wavePos = (int) ((animTime * 24.0f) % travel) - waveW;
            int sx1 = Math.max(barX, barX + wavePos);
            int sx2 = Math.min(barX + fillW, barX + wavePos + waveW);
            if (sx2 > sx1) {
                g.fill(sx1, barY, sx2, barY + barH, isGt ? 0x66FFD54F : 0x7782C9FF);
            }
            // Bright leading tip
            g.fill(Math.max(barX, barX + fillW - 2), barY, barX + fillW, barY + barH, 0xCCFFFFFF);
        }

        // Precision segments
        int segs = "DB_SUPER".equals(style) ? 10 : 5;
        for (int i = 1; i < segs; i++) {
            int nx = barX + (barW * i) / segs;
            g.fill(nx, barY, nx + 1, barY + barH, 0x44000000);
        }

        // Active form status + Mastery row
        double clampedMastery = Math.max(0.0, Math.min(100.0, mastery));
        String activeFormTitle = isGt
                ? (limitBreaker ? "SSJ 4 Limit Breaker" : "SSJ 4")
                : "SSJ 4 (D) Full Power";
        String masteryLabel = activeFormTitle + " · "
                + Component.translatable("hud.dmz_ssj4fullpower.mastery").getString()
                + " " + String.format(Locale.ROOT, "%.1f%%", clampedMastery);
        int mBarY = y + 27;
        int mBarH = 4;
        int labelW = font.width(masteryLabel);
        int mBarW = Math.max(24, barW - labelW - 6);
        int mBarX = barX + labelW + 6;

        g.drawString(font, masteryLabel, barX, y + 26, 0xFFD0D0D0, false);
        g.fill(mBarX - 1, mBarY, mBarX + mBarW + 1, mBarY + mBarH + 1, 0xFF0A0510);
        g.fill(mBarX, mBarY + 1, mBarX + mBarW, mBarY + mBarH, 0xFF1E1324);
        int mFillW = Math.round(mBarW * (float) (clampedMastery / 100.0));
        if (mFillW > 0) {
            int mCol = clampedMastery >= 100.0 ? 0xFF69F0AE : (isGt ? 0xFFFF80AB : 0xFF82C9FF);
            g.fill(mBarX, mBarY + 1, mBarX + mFillW, mBarY + mBarH, mCol);
        }
    }

    static void renderVerticalFullPowerCard(GuiGraphics g, Font font, int x, int y, int w, int h,
                                            boolean isGt, boolean limitBreaker,
                                            float smoothTicks, int maxTicks, double mastery, float animTime, String style) {
        float ratio = Mth.clamp(smoothTicks / Math.max(20.0f, (float) maxTicks), 0.0f, 1.0f);
        int totalSec = Math.max(0, Mth.ceil(smoothTicks / 20.0f));
        String timerText = (totalSec / 60) + ":" + String.format(Locale.ROOT, "%02d", totalSec % 60);
        float pulse = 0.5f + 0.5f * Mth.sin(animTime * 1.4f);

        int accentMain = isGt ? (limitBreaker ? 0xFFFF2A6D : 0xFFE53935) : 0xFFFFD633;
        int accentEdge = isGt ? 0xFFFFC82C : 0xFF82C9FF;
        int barStart = isGt ? 0xFFB00E3F : 0xFF9E0B4B;
        int barEnd = isGt ? 0xFFFF4D8D : 0xFFFFD633;
        if ("DB_SUPER".equals(style)) {
            barStart = isGt ? 0xFF8E0E4F : 0xFF0277BD;
            barEnd = isGt ? 0xFFFF4081 : 0xFF40C4FF;
        } else if ("SCOUTER".equals(style)) {
            barStart = isGt ? 0xFF880E4F : 0xFF1B5E20;
            barEnd = isGt ? 0xFFFF4081 : 0xFF69F0AE;
        }

        drawCardBackdrop(g, x, y, w, h, isGt, accentMain, accentEdge, pulse, style);

        // Compact header badge
        String badge = isGt ? "SSJ4 LB" : "SSJ4 D";
        int titleColor = "SCOUTER".equals(style) ? (isGt ? 0xFFFF80AB : 0xFF69F0AE)
                : ("DB_SUPER".equals(style) ? (isGt ? 0xFFFF80AB : 0xFF80D8FF) : (isGt ? 0xFFFFD54F : 0xFFFFE57F));
        g.drawCenteredString(font, badge, x + w / 2, y + 5, titleColor);
        g.fill(x + 6, y + 15, x + w - 6, y + 16, (0x88 << 24) | (accentEdge & 0x00FFFFFF));

        // Dual vertical pillar layout: Main Ki Gauge (left-center) + Slim Mastery Gauge (right)
        int barY = y + 20;
        int barH = 72;
        int mainBarW = 16;
        int mainBarX = x + 13;
        int mastBarW = 6;
        int mastBarX = mainBarX + mainBarW + 7;

        // Main Ki track
        g.fill(mainBarX - 1, barY - 1, mainBarX + mainBarW + 1, barY + barH + 1, 0xFF07030A);
        g.fill(mainBarX, barY, mainBarX + mainBarW, barY + barH, 0xFF1D0E1B);

        int fillH = Math.round(barH * ratio);
        if (fillH > 0) {
            int topY = barY + (barH - fillH);
            g.fillGradient(mainBarX, topY, mainBarX + mainBarW, barY + barH, barEnd, barStart);
            // Left vertical specular shine
            g.fill(mainBarX + 1, topY, mainBarX + 3, barY + barH, 0x55FFFFFF);
            // Animated rising Ki surge
            int waveH = 14;
            int travel = barH + waveH;
            int waveOffset = (int) ((animTime * 18.0f) % travel);
            int wy2 = barY + barH - waveOffset;
            int wy1 = wy2 - waveH;
            int cy1 = Math.max(topY, wy1);
            int cy2 = Math.min(barY + barH, wy2);
            if (cy2 > cy1) {
                g.fill(mainBarX, cy1, mainBarX + mainBarW, cy2, isGt ? 0x55FFD54F : 0x6682C9FF);
            }
            // Bright top cap
            g.fill(mainBarX, topY, mainBarX + mainBarW, Math.min(barY + barH, topY + 2), 0xDDFFFFFF);
        }

        // Horizontal graduation ticks on main pillar
        int segs = "DB_SUPER".equals(style) ? 8 : 5;
        for (int i = 1; i < segs; i++) {
            int ny = barY + (barH * i) / segs;
            g.fill(mainBarX, ny, mainBarX + mainBarW, ny + 1, 0x44000000);
        }

        // Slim vertical Mastery pillar beside it
        double clampedMastery = Math.max(0.0, Math.min(100.0, mastery));
        g.fill(mastBarX - 1, barY - 1, mastBarX + mastBarW + 1, barY + barH + 1, 0xFF07030A);
        g.fill(mastBarX, barY, mastBarX + mastBarW, barY + barH, 0xFF181020);
        int mFillH = Math.round(barH * (float) (clampedMastery / 100.0));
        if (mFillH > 0) {
            int mTop = barY + (barH - mFillH);
            int mCol = clampedMastery >= 100.0 ? 0xFF69F0AE : (isGt ? 0xFFFF80AB : 0xFF82C9FF);
            g.fill(mastBarX, mTop, mastBarX + mastBarW, barY + barH, mCol);
            g.fill(mastBarX, mTop, mastBarX + 1, barY + barH, 0x55FFFFFF);
        }

        // Timer & Mastery % footer
        int timerColor = totalSec <= 15 && ((int) (animTime * 2) % 2 == 0) ? 0xFFFFFFFF : 0xFFFF6E6E;
        g.drawCenteredString(font, timerText, x + w / 2, y + 96, timerColor);

        String mStr = "M:" + String.format(Locale.ROOT, "%.0f%%", clampedMastery);
        g.drawCenteredString(font, mStr, x + w / 2, y + 109, clampedMastery >= 100.0 ? 0xFF69F0AE : 0xFFCFCFCF);
    }

    static void renderChannelCard(GuiGraphics g, Font font, int x, int y, int w, int h, float progress, int activeDonors, int requiredDonors, float animTime, String style) {
        int pct = Math.min(100, Math.round(progress * 100.0f));
        float pulse = 0.5f + 0.5f * Mth.sin(animTime * 2.2f);
        drawCardBackdrop(g, x, y, w, h, false, 0xFFFFC82C, 0xFFFFE082, pulse, style);

        String chTitle = Component.translatable("hud.dmz_ssj4fullpower.channeling").getString() + " (" + activeDonors + "/" + requiredDonors + ")";
        g.drawString(font, chTitle, x + 7, y + 4, 0xFFFFD54F, true);
        String pctStr = pct + "%";
        g.drawString(font, pctStr, x + w - font.width(pctStr) - 7, y + 4, 0xFFFFFFFF, true);

        int barX = x + 7;
        int barY = y + 16;
        int barW = w - 14;
        int barH = 6;
        g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF0A0602);
        g.fill(barX, barY, barX + barW, barY + barH, 0xFF2B1C08);
        int fillW = Math.round(barW * Mth.clamp(progress, 0.0f, 1.0f));
        if (fillW > 0) {
            g.fillGradient(barX, barY, barX + fillW, barY + barH, 0xFFFFF176, 0xFFFF6F00);
            g.fill(barX, barY, barX + fillW, barY + 1, 0xAAFFFFFF);
        }
    }

    static void renderVerticalChannelCard(GuiGraphics g, Font font, int x, int y, int w, int h, float progress, int activeDonors, int requiredDonors, float animTime, String style) {
        int pct = Math.min(100, Math.round(progress * 100.0f));
        float pulse = 0.5f + 0.5f * Mth.sin(animTime * 2.2f);
        drawCardBackdrop(g, x, y, w, h, false, 0xFFFFC82C, 0xFFFFE082, pulse, style);

        g.drawCenteredString(font, activeDonors + "/" + requiredDonors + " KI", x + w / 2, y + 5, 0xFFFFD54F);
        int barW = 14;
        int barX = x + (w - barW) / 2;
        int barY = y + 18;
        int barH = 44;
        g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF0A0602);
        g.fill(barX, barY, barX + barW, barY + barH, 0xFF2B1C08);
        int fillH = Math.round(barH * Mth.clamp(progress, 0.0f, 1.0f));
        if (fillH > 0) {
            int topY = barY + (barH - fillH);
            g.fillGradient(barX, topY, barX + barW, barY + barH, 0xFFFFF176, 0xFFFF6F00);
            g.fill(barX + 1, topY, barX + 3, barY + barH, 0x55FFFFFF);
        }
        g.drawCenteredString(font, pct + "%", x + w / 2, y + 67, 0xFFFFFFFF);
    }

    static void renderCooldownCard(GuiGraphics g, Font font, int x, int y, int w, int h,
                                   float smoothCdTicks, int maxCdTicks, float animTime, String style) {
        float ratio = Mth.clamp(smoothCdTicks / Math.max(20.0f, (float) maxCdTicks), 0.0f, 1.0f);
        int cdSec = Math.max(0, Mth.ceil(smoothCdTicks / 20.0f));
        String cdTimer = (cdSec / 60) + ":" + String.format(Locale.ROOT, "%02d", cdSec % 60);

        drawCardBackdrop(g, x, y, w, h, true, 0xFFFF7043, 0xAA8E24AA, 0.3f, style);

        String cdTitle = Component.translatable("hud.dmz_ssj4fullpower.cooldown").getString();
        g.drawString(font, cdTitle, x + 7, y + 4, 0xFFFFAB91, true);
        g.drawString(font, cdTimer, x + w - font.width(cdTimer) - 7, y + 4, 0xFFFF8A65, true);

        int barX = x + 7;
        int barY = y + 15;
        int barW = w - 14;
        int barH = 5;
        g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF0A050D);
        g.fill(barX, barY, barX + barW, barY + barH, 0xFF28162E);
        int fillW = Math.round(barW * ratio);
        if (fillW > 0) {
            g.fillGradient(barX, barY, barX + fillW, barY + barH, 0xFFFF8A65, 0xFFBF360C);
            g.fill(barX, barY, barX + fillW, barY + 1, 0x66FFFFFF);
        }
    }

    static void renderVerticalCooldownCard(GuiGraphics g, Font font, int x, int y, int w, int h,
                                           float smoothCdTicks, int maxCdTicks, float animTime, String style) {
        float ratio = Mth.clamp(smoothCdTicks / Math.max(20.0f, (float) maxCdTicks), 0.0f, 1.0f);
        int cdSec = Math.max(0, Mth.ceil(smoothCdTicks / 20.0f));
        String cdTimer = (cdSec / 60) + ":" + String.format(Locale.ROOT, "%02d", cdSec % 60);

        drawCardBackdrop(g, x, y, w, h, true, 0xFFFF7043, 0xAA8E24AA, 0.3f, style);

        g.drawCenteredString(font, "CD", x + w / 2, y + 5, 0xFFFFAB91);
        int barW = 14;
        int barX = x + (w - barW) / 2;
        int barY = y + 18;
        int barH = 44;
        g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF0A050D);
        g.fill(barX, barY, barX + barW, barY + barH, 0xFF28162E);
        int fillH = Math.round(barH * ratio);
        if (fillH > 0) {
            int topY = barY + (barH - fillH);
            g.fillGradient(barX, topY, barX + barW, barY + barH, 0xFFFF8A65, 0xFFBF360C);
            g.fill(barX + 1, topY, barX + 3, barY + barH, 0x44FFFFFF);
        }
        g.drawCenteredString(font, cdTimer, x + w / 2, y + 67, 0xFFFF8A65);
    }

    @Mod.EventBusSubscriber(modid = DmzSsj4FullPowerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ClientHooks {
        @SubscribeEvent
        public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            ClientFullPowerState.clear();
            ClientAwakenFx.clear();
        }

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.player == null) return;
            while (OPEN_HUD_EDITOR_KEY.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new DbzHudEditorScreen());
                }
            }
        }
    }
}
