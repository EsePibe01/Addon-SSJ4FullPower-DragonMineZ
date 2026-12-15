package com.esepibe.dmzssj4fullpower.network;

import com.esepibe.dmzssj4fullpower.client.ClientFullPowerState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public final class FullPowerSyncS2C {
    private final UUID playerId;
    private final int remainingTicks;
    private final int maxDurationTicks;
    private final int cooldownTicks;
    private final int maxCooldownTicks;
    private final float channelProgress;
    private final int activeDonors;
    private final int requiredDonors;
    private final double mastery;
    private final double masteryGt;
    private final double masteryDaima;
    private final String variant;
    private final boolean limitBreakerActive;
    private final boolean suppressed;
    private final String furHex;
    private final String hairHex;

    public FullPowerSyncS2C(UUID playerId, int remainingTicks, int maxDurationTicks,
                            int cooldownTicks, int maxCooldownTicks, float channelProgress,
                            int activeDonors, int requiredDonors,
                            double mastery, double masteryGt, double masteryDaima,
                            String variant, boolean limitBreakerActive,
                            boolean suppressed, String furHex, String hairHex) {
        this.playerId = playerId;
        this.remainingTicks = Math.max(0, remainingTicks);
        this.maxDurationTicks = Math.max(20, maxDurationTicks);
        this.cooldownTicks = Math.max(0, cooldownTicks);
        this.maxCooldownTicks = Math.max(20, maxCooldownTicks);
        this.channelProgress = Math.max(0.0f, Math.min(1.0f, channelProgress));
        this.activeDonors = Math.max(0, activeDonors);
        this.requiredDonors = Math.max(1, requiredDonors);
        this.mastery = Math.max(0.0, Math.min(100.0, mastery));
        this.masteryGt = Math.max(0.0, Math.min(100.0, masteryGt));
        this.masteryDaima = Math.max(0.0, Math.min(100.0, masteryDaima));
        this.variant = variant == null ? "NONE" : variant;
        this.limitBreakerActive = limitBreakerActive;
        this.suppressed = suppressed;
        this.furHex = furHex == null ? "#C9184A" : furHex;
        this.hairHex = hairHex == null ? "#FF2A6D" : hairHex;
    }

    public static void encode(FullPowerSyncS2C msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.playerId);
        buf.writeVarInt(msg.remainingTicks);
        buf.writeVarInt(msg.maxDurationTicks);
        buf.writeVarInt(msg.cooldownTicks);
        buf.writeVarInt(msg.maxCooldownTicks);
        buf.writeFloat(msg.channelProgress);
        buf.writeVarInt(msg.activeDonors);
        buf.writeVarInt(msg.requiredDonors);
        buf.writeDouble(msg.mastery);
        buf.writeDouble(msg.masteryGt);
        buf.writeDouble(msg.masteryDaima);
        buf.writeUtf(msg.variant, 16);
        buf.writeBoolean(msg.limitBreakerActive);
        buf.writeBoolean(msg.suppressed);
        buf.writeUtf(msg.furHex, 16);
        buf.writeUtf(msg.hairHex, 16);
    }

    public static FullPowerSyncS2C decode(FriendlyByteBuf buf) {
        return new FullPowerSyncS2C(
                buf.readUUID(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readFloat(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readUtf(16),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readUtf(16),
                buf.readUtf(16)
        );
    }

    public static void handle(FullPowerSyncS2C msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientFullPowerState.update(
                        msg.playerId,
                        msg.remainingTicks,
                        msg.maxDurationTicks,
                        msg.cooldownTicks,
                        msg.maxCooldownTicks,
                        msg.channelProgress,
                        msg.activeDonors,
                        msg.requiredDonors,
                        msg.mastery,
                        msg.masteryGt,
                        msg.masteryDaima,
                        msg.variant,
                        msg.limitBreakerActive,
                        msg.suppressed,
                        msg.furHex,
                        msg.hairHex
                )
        ));
        ctx.setPacketHandled(true);
    }
}
