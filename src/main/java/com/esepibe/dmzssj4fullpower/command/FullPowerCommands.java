package com.esepibe.dmzssj4fullpower.command;

import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import com.esepibe.dmzssj4fullpower.event.FullPowerEvents;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Locale;

public final class FullPowerCommands {
    private FullPowerCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ssj4fp")
                .then(Commands.literal("status")
                        .executes(ctx -> showStatus(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> showStatus(ctx.getSource(), EntityArgument.getPlayer(ctx, "target")))))
                .then(Commands.literal("activate")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> activate(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> activate(ctx.getSource(), EntityArgument.getPlayer(ctx, "target")))))
                .then(Commands.literal("clear")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> clear(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> clear(ctx.getSource(), EntityArgument.getPlayer(ctx, "target")))))
                .then(Commands.literal("cooldown")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("config")
                                .then(Commands.argument("recipientMinutes", DoubleArgumentType.doubleArg(0.0, 240.0))
                                        .then(Commands.argument("donorMinutes", DoubleArgumentType.doubleArg(0.0, 240.0))
                                                .executes(ctx -> setCdConfig(ctx.getSource(),
                                                        DoubleArgumentType.getDouble(ctx, "recipientMinutes"),
                                                        DoubleArgumentType.getDouble(ctx, "donorMinutes"))))))
                        .then(Commands.literal("set")
                                .then(Commands.argument("seconds", IntegerArgumentType.integer(0, 14400))
                                        .executes(ctx -> setPlayerCd(ctx.getSource(), ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "seconds")))
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .executes(ctx -> setPlayerCd(ctx.getSource(), EntityArgument.getPlayer(ctx, "target"), IntegerArgumentType.getInteger(ctx, "seconds")))))))
                .then(Commands.literal("mastery")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.0, 100.0))
                                .executes(ctx -> setMastery(ctx.getSource(), ctx.getSource().getPlayerOrException(), DoubleArgumentType.getDouble(ctx, "value"), null))
                                .then(Commands.literal("gt")
                                        .executes(ctx -> setMastery(ctx.getSource(), ctx.getSource().getPlayerOrException(), DoubleArgumentType.getDouble(ctx, "value"), "GT"))
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .executes(ctx -> setMastery(ctx.getSource(), EntityArgument.getPlayer(ctx, "target"), DoubleArgumentType.getDouble(ctx, "value"), "GT"))))
                                .then(Commands.literal("daima")
                                        .executes(ctx -> setMastery(ctx.getSource(), ctx.getSource().getPlayerOrException(), DoubleArgumentType.getDouble(ctx, "value"), "DAIMA"))
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .executes(ctx -> setMastery(ctx.getSource(), EntityArgument.getPlayer(ctx, "target"), DoubleArgumentType.getDouble(ctx, "value"), "DAIMA"))))
                                .then(Commands.argument("target", EntityArgument.player())
                                        .executes(ctx -> setMastery(ctx.getSource(), EntityArgument.getPlayer(ctx, "target"), DoubleArgumentType.getDouble(ctx, "value"), null)))))
                .then(Commands.literal("donors")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 10))
                                .executes(ctx -> setDonors(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "count")))))
                .then(Commands.literal("channel")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("seconds", DoubleArgumentType.doubleArg(0.5, 60.0))
                                .executes(ctx -> setChannel(ctx.getSource(), DoubleArgumentType.getDouble(ctx, "seconds")))))
                .then(Commands.literal("simdonors")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("count", IntegerArgumentType.integer(0, 10))
                                .executes(ctx -> setSimDonors(ctx.getSource(), ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "count")))
                                .then(Commands.argument("target", EntityArgument.player())
                                        .executes(ctx -> setSimDonors(ctx.getSource(), EntityArgument.getPlayer(ctx, "target"), IntegerArgumentType.getInteger(ctx, "count"))))))
                .then(Commands.literal("lbstyle")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                .executes(ctx -> setLbStyle(ctx.getSource(), BoolArgumentType.getBool(ctx, "enabled")))))
                .then(Commands.literal("lbcolor")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("furHex", StringArgumentType.word())
                                .then(Commands.argument("hairHex", StringArgumentType.word())
                                        .executes(ctx -> setLbColor(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "furHex"),
                                                StringArgumentType.getString(ctx, "hairHex"))))))
        );
    }

    private static int showStatus(CommandSourceStack source, ServerPlayer target) {
        StatsData data = StatsProvider.get(StatsCapability.INSTANCE, target).orElse(null);
        String variant = FullPowerTracker.detectSsj4Variant(data);
        int ticks = FullPowerTracker.getRemainingTicks(target.getUUID());
        String cdVar = "DAIMA".equals(variant) ? "DAIMA" : "GT";
        int cdTicks = FullPowerTracker.getCooldownTicks(target.getUUID(), cdVar);
        String timeStr = FullPowerTracker.formatTimeShort(ticks);
        String cdStr = cdTicks > 0 ? FullPowerTracker.formatTimeShort(cdTicks) : "0:00";
        double mGt = FullPowerTracker.getMastery(target.getUUID(), "GT");
        double mDaima = FullPowerTracker.getMastery(target.getUUID(), "DAIMA");
        String masteryStr = String.format(Locale.ROOT, "GT %.1f%% | Daima %.1f%%", mGt, mDaima);
        String mVar = "DAIMA".equals(variant) ? "DAIMA" : "GT";
        boolean perm = FullPowerTracker.isPermanentMastered(target.getUUID(), mVar);
        boolean supp = FullPowerTracker.isPermanentSuppressed(target.getUUID());
        String activeLabel = ticks > 0 ? "§aON" : (supp ? "§6SUPPRESSED" : "§cOFF");
        source.sendSuccess(() -> Component.translatable(
                "command.dmz_ssj4fullpower.status",
                activeLabel,
                variant,
                timeStr,
                cdStr,
                masteryStr,
                perm ? "§aYES" : "§cNO"
        ), false);
        return 1;
    }

    private static int activate(CommandSourceStack source, ServerPlayer target) {
        StatsData data = StatsProvider.get(StatsCapability.INSTANCE, target).orElse(null);
        if (!FullPowerTracker.isSaiyan(data)) {
            target.sendSystemMessage(Component.translatable("message.dmz_ssj4fullpower.requires_saiyan"), false);
            return 0;
        }
        if (!FullPowerTracker.isSsj4Active(data)) {
            target.sendSystemMessage(Component.translatable("message.dmz_ssj4fullpower.requires_ssj4"), false);
            return 0;
        }
        FullPowerEvents.activateFullPower(target, data, List.of(), false);
        source.sendSuccess(() -> Component.translatable("command.dmz_ssj4fullpower.activated_cmd", target.getDisplayName()), true);
        return 1;
    }

    private static int clear(CommandSourceStack source, ServerPlayer target) {
        FullPowerTracker.setRemainingTicks(target, 0);
        FullPowerTracker.setChannelTicks(target.getUUID(), 0);
        FullPowerTracker.clearAllCooldowns(target);
        FullPowerTracker.syncToClients(target, StatsProvider.get(StatsCapability.INSTANCE, target).orElse(null));
        source.sendSuccess(() -> Component.translatable("command.dmz_ssj4fullpower.cleared", target.getDisplayName()), true);
        return 1;
    }

    private static int setCdConfig(CommandSourceStack source, double recipientMin, double donorMin) {
        FullPowerTracker.setCooldownMinutesOverride(recipientMin, donorMin);
        String rStr = String.format(Locale.ROOT, "%.1f", recipientMin);
        String dStr = String.format(Locale.ROOT, "%.1f", donorMin);
        source.sendSuccess(() -> Component.translatable("command.dmz_ssj4fullpower.cd_set", rStr, dStr), true);
        return 1;
    }

    private static int setPlayerCd(CommandSourceStack source, ServerPlayer target, int seconds) {
        StatsData cdData = StatsProvider.get(StatsCapability.INSTANCE, target).orElse(null);
        String targetCdVar = "DAIMA".equals(FullPowerTracker.detectSsj4Variant(cdData)) ? "DAIMA" : "GT";
        FullPowerTracker.setCooldownTicks(target, targetCdVar, seconds * 20);
        FullPowerTracker.syncToClients(target, StatsProvider.get(StatsCapability.INSTANCE, target).orElse(null));
        source.sendSuccess(() -> Component.translatable("command.dmz_ssj4fullpower.player_cd_set", target.getDisplayName(), seconds), true);
        return 1;
    }

    private static int setMastery(CommandSourceStack source, ServerPlayer target, double value, String explicitVariant) {
        StatsData data = StatsProvider.get(StatsCapability.INSTANCE, target).orElse(null);
        String targetVariant = explicitVariant != null ? explicitVariant : ("DAIMA".equals(FullPowerTracker.detectSsj4Variant(data)) ? "DAIMA" : "GT");
        FullPowerTracker.setMastery(target, targetVariant, value);
        if (value >= 100.0) {
            FullPowerEvents.grantAdvancementSafe(target, "mastery_100");
            FullPowerEvents.checkBothMasteryAdvancement(target);
        }
        FullPowerTracker.syncToClients(target, data);
        String vStr = String.format(Locale.ROOT, "%.1f (%s)", value, targetVariant);
        source.sendSuccess(() -> Component.translatable("command.dmz_ssj4fullpower.mastery_set", target.getDisplayName(), vStr), true);
        return 1;
    }

    private static int setDonors(CommandSourceStack source, int count) {
        FullPowerTracker.setRequiredDonorsOverride(count);
        syncAllOnline(source);
        source.sendSuccess(() -> Component.translatable("command.dmz_ssj4fullpower.donors_set", count), true);
        return 1;
    }

    private static int setChannel(CommandSourceStack source, double seconds) {
        FullPowerTracker.setChannelSecondsOverride(seconds);
        String sStr = String.format(Locale.ROOT, "%.1f", seconds);
        source.sendSuccess(() -> Component.translatable("command.dmz_ssj4fullpower.channel_set", sStr), true);
        return 1;
    }

    private static int setSimDonors(CommandSourceStack source, ServerPlayer target, int count) {
        FullPowerTracker.setSimulatedDonors(target.getUUID(), count);
        FullPowerTracker.syncToClients(target, StatsProvider.get(StatsCapability.INSTANCE, target).orElse(null));
        source.sendSuccess(() -> Component.translatable("command.dmz_ssj4fullpower.sim_set", target.getDisplayName(), count), true);
        return 1;
    }

    private static int setLbStyle(CommandSourceStack source, boolean enabled) {
        FullPowerTracker.setLimitBreakerFurStyleOverride(enabled);
        syncAllOnline(source);
        source.sendSuccess(() -> Component.translatable("command.dmz_ssj4fullpower.lb_style_set", enabled ? "§aON" : "§cOFF"), true);
        return 1;
    }

    private static int setLbColor(CommandSourceStack source, String furHex, String hairHex) {
        FullPowerTracker.setLimitBreakerColorsOverride(furHex, hairHex);
        syncAllOnline(source);
        source.sendSuccess(() -> Component.translatable("command.dmz_ssj4fullpower.lb_colors_set",
                FullPowerTracker.getLimitBreakerFurHex(),
                FullPowerTracker.getLimitBreakerHairHex()), true);
        return 1;
    }

    private static void syncAllOnline(CommandSourceStack source) {
        if (source == null || source.getServer() == null) return;
        for (ServerPlayer p : source.getServer().getPlayerList().getPlayers()) {
            FullPowerTracker.syncToClients(p, StatsProvider.get(StatsCapability.INSTANCE, p).orElse(null));
        }
    }
}
