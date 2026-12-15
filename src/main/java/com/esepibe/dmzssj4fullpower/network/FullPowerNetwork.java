package com.esepibe.dmzssj4fullpower.network;

import com.esepibe.dmzssj4fullpower.DmzSsj4FullPowerMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class FullPowerNetwork {
    private static final String PROTOCOL_VERSION = "9";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DmzSsj4FullPowerMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static boolean registered = false;

    private FullPowerNetwork() {}

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.registerMessage(
                0,
                FullPowerSyncS2C.class,
                FullPowerSyncS2C::encode,
                FullPowerSyncS2C::decode,
                FullPowerSyncS2C::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
        CHANNEL.registerMessage(
                1,
                FullPowerAwakenFxS2C.class,
                FullPowerAwakenFxS2C::encode,
                FullPowerAwakenFxS2C::decode,
                FullPowerAwakenFxS2C::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
        CHANNEL.registerMessage(
                2,
                FullPowerRemoveS2C.class,
                FullPowerRemoveS2C::encode,
                FullPowerRemoveS2C::decode,
                FullPowerRemoveS2C::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }

    public static void sendToServer(Object packet) {
        if (packet == null) return;
        try {
            CHANNEL.sendToServer(packet);
        } catch (Throwable ignored) {
        }
    }

    public static void sendToTrackingAndSelf(ServerPlayer player, Object packet) {
        if (player == null || packet == null || player.connection == null || player.isRemoved()) return;
        try {
            CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), packet);
        } catch (Throwable ignored) {
        }
    }

    public static void sendToPlayer(ServerPlayer target, Object packet) {
        if (target == null || packet == null || target.connection == null || target.isRemoved()) return;
        try {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> target), packet);
        } catch (Throwable ignored) {
        }
    }
}
