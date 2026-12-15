package com.esepibe.dmzssj4fullpower.network;

import com.dragonminez.common.init.MainSounds;
import com.dragonminez.common.network.NetworkHandler;
import com.dragonminez.common.network.S2C.StatsSyncS2C;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.esepibe.dmzssj4fullpower.config.FullPowerConfig;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class FullPowerSelectFormC2S {
    private final String variant;
    private final boolean instant;

    public FullPowerSelectFormC2S(String variant, boolean instant) {
        this.variant = "DAIMA".equalsIgnoreCase(variant) ? "DAIMA" : "GT";
        this.instant = instant;
    }

    public static void encode(FullPowerSelectFormC2S msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.variant, 16);
        buf.writeBoolean(msg.instant);
    }

    public static FullPowerSelectFormC2S decode(FriendlyByteBuf buf) {
        return new FullPowerSelectFormC2S(buf.readUtf(16), buf.readBoolean());
    }

    public static void handle(FullPowerSelectFormC2S msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null || !player.isAlive() || player.isSpectator()) return;
            if (!FullPowerConfig.ENABLE_PERMANENT_MASTERY.get()) return;

            StatsData data = StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
            if (data == null || data.getStatus() == null || data.getCharacter() == null) return;
            if (data.getStatus().isKnockedDown() || data.getStatus().isMatchFrozen() || data.getStatus().isInGodRitual()) return;
            if (!FullPowerTracker.isSaiyan(data)) return;
            if (!FullPowerTracker.isPermanentMastered(player.getUUID(), msg.variant)) return;

            // Clear suppression and bind activeVariant so only this variant is marked/activated
            if (!msg.instant) {
                FullPowerTracker.setPermanentSuppressed(player.getUUID(), false);
                if (FullPowerTracker.getRemainingTicks(player.getUUID()) <= 0) {
                    FullPowerTracker.setActiveVariant(player.getUUID(), msg.variant);
                }
                FullPowerTracker.syncToClients(player, data);
                return;
            }

            // Double-click instant transform: require minimal Ki (5%) unless in Creative mode
            if (!player.isCreative() && data.getResources() != null) {
                float maxE = data.getMaxEnergy();
                if (maxE > 0.0f && data.getResources().getCurrentEnergy() < Math.max(1.0f, maxE * 0.05f)) {
                    return;
                }
            }

            // Prevent sound/banner spam if already in this exact mastered form
            String currentVariant = FullPowerTracker.detectSsj4Variant(data);
            if (msg.variant.equals(currentVariant) && !FullPowerTracker.isPermanentSuppressed(player.getUUID())) {
                return;
            }

            String group = "DAIMA".equals(msg.variant) ? "supersaiyan" : "oozaru";
            String form = "supersaiyan4";
            try {
                data.getCharacter().setActiveForm(group, form);
            } catch (Throwable ignored) {
                return;
            }

            FullPowerTracker.setPermanentSuppressed(player.getUUID(), false);
            FullPowerTracker.setRemainingTicks(player, 0);
            FullPowerTracker.setActiveVariant(player.getUUID(), msg.variant);

            boolean isGt = "GT".equals(msg.variant);
            if (player.level() != null) {
                try {
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            MainSounds.AURA_START.get(), SoundSource.PLAYERS, 0.9f, isGt ? 0.78f : 1.12f);
                } catch (Throwable ignored) {
                }
            }

            try {
                NetworkHandler.sendToTrackingEntityAndSelf(new StatsSyncS2C(player), player);
            } catch (Throwable ignored) {
            }
            FullPowerTracker.syncToClients(player, data);
            FullPowerNetwork.sendToPlayer(player, new FullPowerAwakenFxS2C(isGt, 1.0f, false, false));
        });
        ctx.setPacketHandled(true);
    }
}
