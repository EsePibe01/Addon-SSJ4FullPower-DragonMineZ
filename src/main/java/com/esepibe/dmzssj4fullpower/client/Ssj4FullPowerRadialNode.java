package com.esepibe.dmzssj4fullpower.client;

import com.dragonminez.client.gui.radial.AbstractRadialNode;
import com.dragonminez.client.gui.radial.FormPreview;
import com.dragonminez.common.network.C2S.SelectFormC2S;
import com.dragonminez.common.network.NetworkHandler;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.extras.ActionMode;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import com.esepibe.dmzssj4fullpower.network.FullPowerNetwork;
import com.esepibe.dmzssj4fullpower.network.FullPowerSelectFormC2S;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class Ssj4FullPowerRadialNode extends AbstractRadialNode {
    private static volatile long lastGtPreviewMs = 0L;
    private static volatile long lastSelectClickMs = 0L;
    private static volatile String lastSelectedVariant = "";

    private final String variant; // "GT" or "DAIMA"
    private final String group;
    private final String form = "supersaiyan4";

    public Ssj4FullPowerRadialNode(String variant) {
        this.variant = "DAIMA".equalsIgnoreCase(variant) ? "DAIMA" : "GT";
        this.group = "DAIMA".equals(this.variant) ? "supersaiyan" : "oozaru";
    }

    public static boolean isPreviewingGtLimitBreaker() {
        return (System.currentTimeMillis() - lastGtPreviewMs) < 150L;
    }

    @Override
    public String orderKey() {
        return "dmz_ssj4fp_" + variant.toLowerCase();
    }

    @Override
    public Component label(StatsData stats) {
        if ("GT".equals(variant)) {
            return Component.literal("SSJ4(GT) Limit Breaker");
        }
        return Component.literal("SSJ4(D) Full Power");
    }

    @Override
    public ResourceLocation icon(StatsData stats) {
        return AbstractRadialNode.iconForFormType("super");
    }

    @Override
    public int iconTint(StatsData stats) {
        return "GT".equals(variant) ? 0xFF2A6D : 0xFFD633;
    }

    @Override
    public int labelColor(StatsData stats) {
        if (active(stats)) return GREEN;
        return "GT".equals(variant) ? 0xFFFF80AB : 0xFFFFE57F;
    }

    @Override
    public boolean active(StatsData stats) {
        if (stats == null || stats.getPlayer() == null) return false;
        var character = stats.getCharacter();
        var status = stats.getStatus();
        if (character == null || status == null) return false;

        ClientFullPowerState.Entry entry = ClientFullPowerState.get(stats.getPlayer().getUUID());
        if (entry == null || entry.suppressed()) return false;

        // 1. Transformed in SSJ4: highlight ONLY the active Full Power variant matching the current SSJ4 form
        String currentSsj4 = FullPowerTracker.detectSsj4Variant(stats);
        if ("GT".equals(currentSsj4) || "DAIMA".equals(currentSsj4)) {
            return variant.equals(currentSsj4)
                    && entry.isEffectiveInSsj4()
                    && variant.equals(entry.variant());
        }

        // 2. Not transformed in SSJ4: require ActionMode.FORM + matching group/form + exact variant binding
        if (status.getSelectedAction() != ActionMode.FORM) return false;
        boolean groupMatches = group.equalsIgnoreCase(character.getSelectedFormGroup())
                && form.equalsIgnoreCase(character.getSelectedForm());
        if (!groupMatches) return false;

        double requiredMastery = "GT".equals(variant) ? entry.masteryGt() : entry.masteryDaima();
        if (requiredMastery < 100.0) return false;

        // If the user just clicked this variant locally, honor it immediately while the server sync arrives
        long now = System.currentTimeMillis();
        if ((now - lastSelectClickMs) < 1500L) {
            return variant.equals(lastSelectedVariant);
        }

        return variant.equals(entry.variant());
    }

    @Override
    public FormPreview preview(StatsData stats) {
        if ("GT".equals(variant)) {
            lastGtPreviewMs = System.currentTimeMillis();
        }
        return new FormPreview(group, form, false);
    }

    @Override
    public void onSelect(StatsData stats) {
        lastSelectClickMs = System.currentTimeMillis();
        lastSelectedVariant = variant;
        NetworkHandler.sendToServer(new SelectFormC2S(group, form, false));
        FullPowerNetwork.sendToServer(new FullPowerSelectFormC2S(variant, false));
        playToggle(true);
    }

    @Override
    public void onDoubleSelect(StatsData stats) {
        lastSelectClickMs = System.currentTimeMillis();
        lastSelectedVariant = variant;
        NetworkHandler.sendToServer(new SelectFormC2S(group, form, false));
        FullPowerNetwork.sendToServer(new FullPowerSelectFormC2S(variant, true));
        playToggle(true);
    }
}
