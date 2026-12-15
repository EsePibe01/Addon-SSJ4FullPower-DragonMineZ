package com.esepibe.dmzssj4fullpower.client;

import com.esepibe.dmzssj4fullpower.config.FullPowerClientConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class DbzHudEditorScreen extends Screen {
    private static final String[] STYLES = {"DBZ_CLASSIC", "DB_SUPER", "DB_GT", "SCOUTER"};

    private int hudX;
    private int hudY;
    private boolean vertical;
    private double scale;
    private int styleIdx;
    private boolean dragging = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;
    private boolean previewGt = true;

    private Button orientBtn;
    private Button styleBtn;
    private Button scaleLabelBtn;

    public DbzHudEditorScreen() {
        super(Component.literal("SSJ4 Full Power HUD Editor"));
    }

    private int baseW() {
        return vertical ? DbzFullPowerHud.V_BOX_W : DbzFullPowerHud.BOX_W;
    }

    private int baseH() {
        return vertical
                ? (DbzFullPowerHud.V_FP_H + DbzFullPowerHud.GAP + DbzFullPowerHud.V_CD_H)
                : (DbzFullPowerHud.FP_H + DbzFullPowerHud.GAP + DbzFullPowerHud.CD_H);
    }

    private int scaledW() {
        return Math.round((float) (baseW() * scale));
    }

    private int scaledH() {
        return Math.round((float) (baseH() * scale));
    }

    private String currentStyle() {
        return STYLES[styleIdx % STYLES.length];
    }

    @Override
    protected void init() {
        super.init();
        this.vertical = DbzFullPowerHud.isVertical();
        this.scale = DbzFullPowerHud.getScale();
        String st = DbzFullPowerHud.getStyle();
        this.styleIdx = 0;
        for (int i = 0; i < STYLES.length; i++) {
            if (STYLES[i].equals(st)) this.styleIdx = i;
        }

        int[] pos = DbzFullPowerHud.resolvePosition(this.width, this.height, scaledW(), scaledH());
        this.hudX = pos[0];
        this.hudY = pos[1];

        int row1Y = this.height - 52;
        int row2Y = this.height - 28;
        int center = this.width / 2;

        this.orientBtn = this.addRenderableWidget(Button.builder(Component.literal(orientText()), btn -> {
            this.vertical = !this.vertical;
            btn.setMessage(Component.literal(orientText()));
            clampPos();
            applyLive();
        }).bounds(center - 165, row1Y, 108, 20).build());

        this.styleBtn = this.addRenderableWidget(Button.builder(Component.literal(styleText()), btn -> {
            this.styleIdx = (this.styleIdx + 1) % STYLES.length;
            btn.setMessage(Component.literal(styleText()));
            applyLive();
        }).bounds(center - 52, row1Y, 108, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("-"), btn -> {
            this.scale = Math.max(0.6, Math.round((this.scale - 0.1) * 10.0) / 10.0);
            updateScaleLabel();
            clampPos();
            applyLive();
        }).bounds(center + 61, row1Y, 22, 20).build());

        this.scaleLabelBtn = this.addRenderableWidget(Button.builder(Component.literal(scaleText()), btn -> {
            this.scale = 1.0;
            updateScaleLabel();
            clampPos();
            applyLive();
        }).bounds(center + 85, row1Y, 54, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("+"), btn -> {
            this.scale = Math.min(1.8, Math.round((this.scale + 0.1) * 10.0) / 10.0);
            updateScaleLabel();
            clampPos();
            applyLive();
        }).bounds(center + 141, row1Y, 22, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Vista: GT / Daima"), btn -> {
            this.previewGt = !this.previewGt;
        }).bounds(center - 155, row2Y, 100, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Restablecer"), btn -> {
            DbzFullPowerHud.resetCustomPosition();
            this.vertical = false;
            this.scale = 1.0;
            this.styleIdx = 0;
            this.orientBtn.setMessage(Component.literal(orientText()));
            this.styleBtn.setMessage(Component.literal(styleText()));
            updateScaleLabel();
            int[] def = DbzFullPowerHud.resolvePosition(this.width, this.height, scaledW(), scaledH());
            this.hudX = def[0];
            this.hudY = def[1];
        }).bounds(center - 50, row2Y, 95, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Guardar"), btn -> {
            saveAll();
            this.onClose();
        }).bounds(center + 50, row2Y, 95, 20).build());
    }

    private String orientText() {
        return vertical ? "Modo: Vertical" : "Modo: Horizontal";
    }

    private String styleText() {
        return switch (currentStyle()) {
            case "DB_SUPER" -> "Estilo: DB Super";
            case "DB_GT" -> "Estilo: DB GT";
            case "SCOUTER" -> "Estilo: Scouter";
            default -> "Estilo: DBZ Clásico";
        };
    }

    private String scaleText() {
        return Math.round(scale * 100.0) + "%";
    }

    private void updateScaleLabel() {
        if (this.scaleLabelBtn != null) {
            this.scaleLabelBtn.setMessage(Component.literal(scaleText()));
        }
    }

    private void clampPos() {
        this.hudX = Mth.clamp(this.hudX, 2, Math.max(2, this.width - scaledW() - 2));
        this.hudY = Mth.clamp(this.hudY, 2, Math.max(2, this.height - scaledH() - 2));
    }

    private void applyLive() {
        DbzFullPowerHud.setCustomPosition(this.hudX, this.hudY);
        DbzFullPowerHud.setLayoutOptions(this.vertical, this.scale, currentStyle());
    }

    private void saveAll() {
        clampPos();
        applyLive();
        try {
            FullPowerClientConfig.DBZ_HUD_CUSTOM_X.set(this.hudX);
            FullPowerClientConfig.DBZ_HUD_CUSTOM_Y.set(this.hudY);
            FullPowerClientConfig.DBZ_HUD_VERTICAL.set(this.vertical);
            FullPowerClientConfig.DBZ_HUD_SCALE.set(this.scale);
            FullPowerClientConfig.DBZ_HUD_STYLE.set(currentStyle());
            FullPowerClientConfig.SPEC.save();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x44000000);

        String help = "Arrastra el HUD con el mouse · Ajusta orientación, estilo y tamaño (ESC para guardar)";
        graphics.drawCenteredString(this.font, help, this.width / 2, 10, 0xFFFFD54F);

        String coords = "X: " + hudX + "  |  Y: " + hudY + "  |  Escala: " + scaleText();
        graphics.drawCenteredString(this.font, coords, this.width / 2, 22, 0xFFE0E0E0);

        int sw = scaledW();
        int sh = scaledH();

        if (dragging) {
            int centerX = this.width / 2;
            int centerY = this.height / 2;
            if (Math.abs((hudX + sw / 2) - centerX) <= 4) {
                graphics.fill(centerX, 0, centerX + 1, this.height, 0x66FFD54F);
            }
            if (Math.abs((hudY + sh / 2) - centerY) <= 4) {
                graphics.fill(0, centerY, this.width, centerY + 1, 0x66FFD54F);
            }
        }

        float animTime = (System.currentTimeMillis() % 100000L) * 0.004f;
        graphics.pose().pushPose();
        graphics.pose().translate(hudX, hudY, 0.0f);
        graphics.pose().scale((float) scale, (float) scale, 1.0f);

        if (vertical) {
            DbzFullPowerHud.renderVerticalFullPowerCard(
                    graphics, this.font, 0, 0, DbzFullPowerHud.V_BOX_W, DbzFullPowerHud.V_FP_H,
                    previewGt, previewGt, 4200.0f, 6000, 34.5, animTime, currentStyle()
            );
            DbzFullPowerHud.renderVerticalCooldownCard(
                    graphics, this.font, 0, DbzFullPowerHud.V_FP_H + DbzFullPowerHud.GAP,
                    DbzFullPowerHud.V_BOX_W, DbzFullPowerHud.V_CD_H, 12000.0f, 18000, animTime, currentStyle()
            );
        } else {
            DbzFullPowerHud.renderFullPowerCard(
                    graphics, this.font, 0, 0, DbzFullPowerHud.BOX_W, DbzFullPowerHud.FP_H,
                    previewGt, previewGt, 4200.0f, 6000, 34.5, animTime, currentStyle()
            );
            DbzFullPowerHud.renderCooldownCard(
                    graphics, this.font, 0, DbzFullPowerHud.FP_H + DbzFullPowerHud.GAP,
                    DbzFullPowerHud.BOX_W, DbzFullPowerHud.CD_H, 12000.0f, 18000, animTime, currentStyle()
            );
        }

        graphics.pose().popPose();

        boolean hovered = isOverHud(mouseX, mouseY);
        if (hovered || dragging) {
            int borderCol = dragging ? 0xFFFFFFFF : 0xAAFFD54F;
            graphics.fill(hudX - 3, hudY - 3, hudX + sw + 3, hudY - 2, borderCol);
            graphics.fill(hudX - 3, hudY + sh + 2, hudX + sw + 3, hudY + sh + 3, borderCol);
            graphics.fill(hudX - 3, hudY - 3, hudX - 2, hudY + sh + 3, borderCol);
            graphics.fill(hudX + sw + 2, hudY - 3, hudX + sw + 3, hudY + sh + 3, borderCol);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private boolean isOverHud(double mouseX, double mouseY) {
        return mouseX >= hudX - 3 && mouseX <= hudX + scaledW() + 3
                && mouseY >= hudY - 3 && mouseY <= hudY + scaledH() + 3;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isOverHud(mouseX, mouseY)) {
            this.dragging = true;
            this.dragOffsetX = (int) mouseX - this.hudX;
            this.dragOffsetY = (int) mouseY - this.hudY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.dragging && button == 0) {
            this.hudX = (int) mouseX - this.dragOffsetX;
            this.hudY = (int) mouseY - this.dragOffsetY;
            clampPos();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && this.dragging) {
            this.dragging = false;
            saveAll();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        saveAll();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
