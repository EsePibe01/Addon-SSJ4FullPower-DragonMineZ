package com.esepibe.dmzssj4fullpower.network;

import com.esepibe.dmzssj4fullpower.client.ClientAwakenFx;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public final class FullPowerAwakenFxS2C {
    private final boolean isGt;
    private final float intensity;
    private final boolean masteryBanner;
    private final boolean playRitualMusic;
    private final UUID sourcePlayerId;

    public FullPowerAwakenFxS2C(boolean isGt, float intensity) {
        this(isGt, intensity, false, false, null);
    }

    public FullPowerAwakenFxS2C(boolean isGt, float intensity, boolean masteryBanner) {
        this(isGt, intensity, masteryBanner, false, null);
    }

    public FullPowerAwakenFxS2C(boolean isGt, float intensity, boolean masteryBanner, boolean playRitualMusic) {
        this(isGt, intensity, masteryBanner, playRitualMusic, null);
    }

    public FullPowerAwakenFxS2C(boolean isGt, float intensity, boolean masteryBanner, boolean playRitualMusic, UUID sourcePlayerId) {
        this.isGt = isGt;
        this.intensity = Math.max(0.0f, Math.min(1.0f, intensity));
        this.masteryBanner = masteryBanner;
        this.playRitualMusic = playRitualMusic;
        this.sourcePlayerId = sourcePlayerId;
    }

    public static void encode(FullPowerAwakenFxS2C msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.isGt);
        buf.writeFloat(msg.intensity);
        buf.writeBoolean(msg.masteryBanner);
        buf.writeBoolean(msg.playRitualMusic);
        buf.writeBoolean(msg.sourcePlayerId != null);
        if (msg.sourcePlayerId != null) {
            buf.writeUUID(msg.sourcePlayerId);
        }
    }

    public static FullPowerAwakenFxS2C decode(FriendlyByteBuf buf) {
        boolean isGt = buf.readBoolean();
        float intensity = buf.readFloat();
        boolean masteryBanner = buf.readBoolean();
        boolean playRitualMusic = buf.readBoolean();
        UUID src = buf.readBoolean() ? buf.readUUID() : null;
        return new FullPowerAwakenFxS2C(isGt, intensity, masteryBanner, playRitualMusic, src);
    }

    public static void handle(FullPowerAwakenFxS2C msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientAwakenFx.trigger(msg.isGt, msg.intensity, msg.masteryBanner, msg.playRitualMusic, msg.sourcePlayerId)
        ));
        ctx.setPacketHandled(true);
    }
}
