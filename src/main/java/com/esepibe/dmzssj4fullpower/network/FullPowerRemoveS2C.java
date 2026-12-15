package com.esepibe.dmzssj4fullpower.network;

import com.esepibe.dmzssj4fullpower.client.ClientFullPowerState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public final class FullPowerRemoveS2C {
    private final UUID playerId;

    public FullPowerRemoveS2C(UUID playerId) {
        this.playerId = playerId;
    }

    public static void encode(FullPowerRemoveS2C msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.playerId);
    }

    public static FullPowerRemoveS2C decode(FriendlyByteBuf buf) {
        return new FullPowerRemoveS2C(buf.readUUID());
    }

    public static void handle(FullPowerRemoveS2C msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientFullPowerState.remove(msg.playerId)
        ));
        ctx.setPacketHandled(true);
    }
}
