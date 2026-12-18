package com.esepibe.dmzssj4fullpower.event;

import com.dragonminez.common.init.MainSounds;
import com.dragonminez.common.network.NetworkHandler;
import com.dragonminez.common.network.S2C.StatsSyncS2C;
import com.dragonminez.common.quest.PartyManager;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.server.world.worldboss.WorldBossContribution;
import com.dragonminez.server.world.worldboss.WorldBossManager;
import com.dragonminez.server.world.worldboss.WorldBossSession;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.dragonminez.server.events.players.KiShareService;
import com.esepibe.dmzssj4fullpower.DmzSsj4FullPowerMod;
import com.esepibe.dmzssj4fullpower.command.FullPowerCommands;
import com.esepibe.dmzssj4fullpower.config.FullPowerConfig;
import com.esepibe.dmzssj4fullpower.data.FullPowerTracker;
import com.esepibe.dmzssj4fullpower.network.FullPowerAwakenFxS2C;
import com.esepibe.dmzssj4fullpower.network.FullPowerNetwork;
import com.esepibe.dmzssj4fullpower.network.FullPowerRemoveS2C;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = DmzSsj4FullPowerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FullPowerEvents {
    private static final DustParticleOptions CRIMSON_SPARK =
            new DustParticleOptions(new Vector3f(0.95f, 0.14f, 0.24f), 1.15f);
    private static final DustParticleOptions GOLD_SPARK =
            new DustParticleOptions(new Vector3f(1.0f, 0.85f, 0.18f), 1.05f);
    private static final DustParticleOptions WHITE_CORE =
            new DustParticleOptions(new Vector3f(1.0f, 0.96f, 0.90f), 0.90f);
    private static final DustParticleOptions LIMIT_BREAKER_MAGENTA =
            new DustParticleOptions(new Vector3f(0.98f, 0.16f, 0.43f), 1.25f);
    private static final DustParticleOptions LIMIT_BREAKER_CRIMSON =
            new DustParticleOptions(new Vector3f(0.79f, 0.09f, 0.29f), 1.15f);

    private static final Map<UUID, String> LAST_SYNC_VARIANT = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_MASTERY_HIT_TICK = new ConcurrentHashMap<>();
    private static final long MASTERY_HIT_COOLDOWN_TICKS = 15L;

    private FullPowerEvents() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        FullPowerCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FullPowerTracker.loadFromNbt(player);
            StatsData data = StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
            FullPowerTracker.syncToClients(player, data);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer subject && event.getEntity() instanceof ServerPlayer viewer) {
            StatsData data = StatsProvider.get(StatsCapability.INSTANCE, subject).orElse(null);
            FullPowerTracker.syncToViewer(subject, data, viewer);
        }
    }

    @SubscribeEvent
    public static void onStopTracking(PlayerEvent.StopTracking event) {
        if (event.getTarget() instanceof ServerPlayer subject && event.getEntity() instanceof ServerPlayer viewer) {
            FullPowerNetwork.sendToPlayer(viewer, new FullPowerRemoveS2C(subject.getUUID()));
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            UUID id = player.getUUID();
            if (FullPowerTracker.getChannelTicks(id) > 0) {
                FullPowerTracker.setChannelTicks(id, 0);
                        FullPowerTracker.setActiveDonorCount(id, 0);
                if (player.getServer() != null) {
                    KiShareService.releaseForRitual(player.getServer(), id);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FullPowerTracker.saveToNbt(player);
            FullPowerTracker.clearSession(player.getUUID());
            LAST_SYNC_VARIANT.remove(player.getUUID());
            LAST_MASTERY_HIT_TICK.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer oldP && event.getEntity() instanceof ServerPlayer newP) {
            FullPowerTracker.copyPersistence(oldP, newP, event.isWasDeath());
            StatsData data = StatsProvider.get(StatsCapability.INSTANCE, newP).orElse(null);
            FullPowerTracker.syncToClients(newP, data);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FullPowerTracker.setChannelTicks(player.getUUID(), 0);
            FullPowerTracker.setActiveDonorCount(player.getUUID(), 0);
            LAST_SYNC_VARIANT.remove(player.getUUID());
            FullPowerTracker.setChannelTicks(player.getUUID(), 0);
            LAST_SYNC_VARIANT.remove(player.getUUID());
            LAST_MASTERY_HIT_TICK.remove(player.getUUID());
            StatsData data = StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
            FullPowerTracker.syncToClients(player, data);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        FullPowerTracker.clearAll();
        LAST_SYNC_VARIANT.clear();
        LAST_MASTERY_HIT_TICK.clear();
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (!player.isAlive() || player.isSpectator() || player.level() == null) return;

        UUID id = player.getUUID();
        boolean needsSync = false;



        String lockedActiveVar = FullPowerTracker.getActiveVariant(id);
        boolean activeRunning = FullPowerTracker.getRemainingTicks(id) > 0;

        int cdGt = FullPowerTracker.getCooldownTicks(id, "GT");
        if (cdGt > 0 && !(activeRunning && "GT".equals(lockedActiveVar))) {
            int next = Math.max(0, cdGt - 1);
            if (next % 100 == 0 || next == 0) {
                FullPowerTracker.setCooldownTicks(player, "GT", next);
                needsSync = true;
            } else {
                FullPowerTracker.setCooldownTicksMemoryOnly(id, "GT", next);
            }
        }

        int cdDaima = FullPowerTracker.getCooldownTicks(id, "DAIMA");
        if (cdDaima > 0 && !(activeRunning && "DAIMA".equals(lockedActiveVar))) {
            int next = Math.max(0, cdDaima - 1);
            if (next % 100 == 0 || next == 0) {
                FullPowerTracker.setCooldownTicks(player, "DAIMA", next);
                needsSync = true;
            } else {
                FullPowerTracker.setCooldownTicksMemoryOnly(id, "DAIMA", next);
            }
        }

        int cdDonor = FullPowerTracker.getDonorCooldownTicks(id);
        if (cdDonor > 0) {
            int next = Math.max(0, cdDonor - 1);
            if (next % 100 == 0 || next == 0) {
                FullPowerTracker.setDonorCooldownTicks(player, next);
            } else {
                FullPowerTracker.setDonorCooldownTicksMemoryOnly(id, next);
            }
        }

        StatsData data = StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
        if (data == null) return;

        boolean isSaiyan = FullPowerTracker.isSaiyan(data);
        String activeVariant = isSaiyan ? FullPowerTracker.detectSsj4Variant(data) : "NONE";
        boolean inSsj4 = !"NONE".equals(activeVariant);

        if (inSsj4) {
            grantAdvancementSafe(player, "root");
            // Cancel temporary Full Power immediately if player switched between SSJ4 GT and SSJ4 Daima
            if (FullPowerTracker.getRemainingTicks(id) > 0) {
                String lockedVar = FullPowerTracker.getActiveVariant(id);
                if (!"NONE".equals(lockedVar) && !lockedVar.equals(activeVariant)) {
                    FullPowerTracker.setRemainingTicks(player, 0);
                    syncStatsSafe(player);
                    needsSync = true;
                }
            }
            if (FullPowerTracker.isPermanentMastered(id, activeVariant)) {
                if (FullPowerTracker.getCooldownTicks(id, activeVariant) > 0) {
                    FullPowerTracker.setCooldownTicks(player, activeVariant, 0);
                    needsSync = true;
                }
                if (FullPowerTracker.getRemainingTicks(id) > 0) {
                    FullPowerTracker.setRemainingTicks(player, 0);
                    needsSync = true;
                }
            }
        } else {
            if (!FullPowerTracker.isPermanentSuppressed(id)) {
                FullPowerTracker.setPermanentSuppressed(id, true);
                needsSync = true;
            }
            if (FullPowerTracker.getRemainingTicks(id) > 0) {
                FullPowerTracker.setRemainingTicks(player, 0);
                syncStatsSafe(player);
                needsSync = true;
            }
        }

        boolean blockedByStatus = data.getStatus() != null && (data.getStatus().isKnockedDown()
                || data.getStatus().isMatchFrozen() || data.getStatus().isInGodRitual());
        if (inSsj4 && !blockedByStatus && FullPowerTracker.getRemainingTicks(id) <= 0 && !FullPowerTracker.isPermanentMastered(id, activeVariant)) {
            int currentCd = FullPowerTracker.getCooldownTicks(id, activeVariant);
            if (currentCd > 0) {
                if (FullPowerTracker.getChannelTicks(id) > 0) {
                    FullPowerTracker.setChannelTicks(id, 0);
                        FullPowerTracker.setActiveDonorCount(id, 0);
                }
            } else {
                List<ServerPlayer> validDonors = findValidDonors(player.getServer(), player, id);
                int required = FullPowerTracker.getRequiredDonors();
                FullPowerTracker.setActiveDonorCount(id, validDonors.size());

                if (validDonors.size() >= required) {
                    int channelTarget = Math.max(10, (int) Math.round(FullPowerTracker.getChannelSeconds() * 20.0));
                    int current = FullPowerTracker.getChannelTicks(id) + 1;
                    FullPowerTracker.setChannelTicks(id, current);

                    double progress = Math.min(1.0, (double) current / (double) channelTarget);
                    playChannelAnimation(player, validDonors, current, progress);

                    // Supportive Ki regeneration while allies donate Ki during the ritual
                    if (current % 10 == 0 && data.getResources() != null) {
                        float maxE = data.getMaxEnergy();
                        float curE = data.getResources().getCurrentEnergy();
                        if (maxE > 0.0f && curE < maxE) {
                            float regen = Math.max(1.0f, maxE * 0.035f);
                            data.getResources().setCurrentEnergy(Math.min(maxE, curE + regen));
                            syncStatsSafe(player);
                        }
                    }

                    if (current % 5 == 0) {
                        needsSync = true;
                    }
                    if (current % 20 == 0 && FullPowerConfig.SEND_MESSAGES.get()) {
                        int pct = Math.min(100, (int) Math.round(progress * 100.0));
                        player.displayClientMessage(Component.translatable("message.dmz_ssj4fullpower.channeling", pct), true);
                    }
                    if (current >= channelTarget) {
                        FullPowerTracker.setChannelTicks(id, 0);
                        FullPowerTracker.setActiveDonorCount(id, 0);
                        activateFullPower(player, data, validDonors, false);
                        needsSync = true;
                    }
                } else if (FullPowerTracker.getChannelTicks(id) > 0) {
                    FullPowerTracker.setChannelTicks(id, 0);
                    FullPowerTracker.setActiveDonorCount(id, 0);
                    needsSync = true;
                }
            }
        } else if (FullPowerTracker.getChannelTicks(id) > 0) {
            FullPowerTracker.setChannelTicks(id, 0);
            FullPowerTracker.setActiveDonorCount(id, 0);
            needsSync = true;
        }

        int remaining = FullPowerTracker.getRemainingTicks(id);
        if (remaining > 0) {
            int next = remaining - 1;
            if (next <= 0) {
                String completedVar = FullPowerTracker.getActiveVariant(id);
                if ("NONE".equals(completedVar)) completedVar = activeVariant;
                FullPowerTracker.setRemainingTicks(player, 0);
                if (!"NONE".equals(completedVar)) {
                    FullPowerTracker.addMastery(player, completedVar, FullPowerConfig.MASTERY_BONUS_ON_COMPLETION.get());
                    if (FullPowerTracker.getMastery(id, completedVar) >= 100.0) {
                        grantAdvancementSafe(player, "mastery_100");
                        checkBothMasteryAdvancement(player);
                    }
                    if (FullPowerConfig.SEND_MESSAGES.get()) {
                        String mText = String.format(Locale.ROOT, "%.1f", FullPowerTracker.getMastery(id, completedVar));
                        player.displayClientMessage(Component.translatable("message.dmz_ssj4fullpower.expired", mText), true);
                    }
                }
                syncStatsSafe(player);
                needsSync = true;
            } else {
                if (next % 100 == 0) {
                    FullPowerTracker.setRemainingTicks(player, next);
                    needsSync = true;
                } else {
                    FullPowerTracker.setRemainingTicksMemoryOnly(id, next);
                }
                if (inSsj4 && next % 100 == 0) {
                    FullPowerTracker.addMastery(player, activeVariant, FullPowerConfig.MASTERY_PASSIVE_PER_5S.get());
                    if (FullPowerTracker.getMastery(id, activeVariant) >= 100.0) {
                        grantAdvancementSafe(player, "mastery_100");
                    checkBothMasteryAdvancement(player);
                    }
                }
            }
        }

        String currentVariant = FullPowerTracker.detectSsj4Variant(data);
        String prevVariant = LAST_SYNC_VARIANT.put(id, currentVariant);
        if (!currentVariant.equals(prevVariant)) {
            needsSync = true;
        }
        boolean hasActiveTimer = FullPowerTracker.getRemainingTicks(id) > 0 || FullPowerTracker.getCooldownTicks(id, currentVariant) > 0;
        if (needsSync || (hasActiveTimer && player.tickCount % 100 == 0)) {
            FullPowerTracker.syncToClients(player, data);
        }

        // Continuous dust particles removed; native DMZ aura, outline & lighting shaders handle active visuals cleanly.
    }

    private static void spawnActiveAura(ServerLevel sl, ServerPlayer player, StatsData data) {
        sl.sendParticles(CRIMSON_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 1, 0.32, 0.42, 0.32, 0.01);
        sl.sendParticles(GOLD_SPARK, player.getX(), player.getY() + 1.05, player.getZ(), 1, 0.32, 0.42, 0.32, 0.01);

        if (FullPowerTracker.isLimitBreakerFurStyleEnabled() && FullPowerTracker.isSsj4Gt(data)) {
            sl.sendParticles(LIMIT_BREAKER_MAGENTA, player.getX(), player.getY() + 1.65, player.getZ(), 2, 0.24, 0.16, 0.24, 0.012);
            sl.sendParticles(LIMIT_BREAKER_CRIMSON, player.getX(), player.getY() + 1.05, player.getZ(), 2, 0.34, 0.38, 0.34, 0.012);
        }
    }

    private static List<ServerPlayer> findValidDonors(MinecraftServer server, ServerPlayer recipient, UUID recipientId) {
        List<ServerPlayer> valid = new ArrayList<>();
        int simCount = FullPowerTracker.getSimulatedDonors(recipientId);
        for (int i = 0; i < simCount; i++) {
            valid.add(recipient);
        }
        if (server == null) return valid;
        if (KiShareService.chargingGenki(recipient) != null) return valid;

        boolean requireSaiyan = FullPowerConfig.REQUIRE_SAIYAN_RACE_FOR_DONORS.get();
        List<KiShareService.SettledDonor> settled = KiShareService.settledDonors(server, recipientId, recipient.level().getGameTime());
        for (KiShareService.SettledDonor d : settled) {
            ServerPlayer candidate = d.player();
            if (candidate == null || candidate == recipient || !candidate.isAlive() || candidate.isSpectator()) continue;
            if (candidate.level() != recipient.level()) continue;
            if (candidate.distanceToSqr(recipient) > 256.0) continue;
            if (PartyManager.isInParty(recipient)
                    && !PartyManager.areInSameParty(recipient, candidate)
                    && !WorldBossManager.areTruceAllies(recipientId, candidate.getUUID(), recipient.level().getGameTime())) {
                continue;
            }

            if (requireSaiyan && !FullPowerTracker.isSaiyan(d.data())) {
                continue;
            }
            int donorCd = FullPowerTracker.getDonorCooldownTicks(candidate.getUUID());
            if (donorCd > 0) {
                if (candidate.tickCount % 40 == 0) {
                    String cdFormatted = FullPowerTracker.formatTimeShort(donorCd);
                    candidate.displayClientMessage(
                            Component.translatable("message.dmz_ssj4fullpower.donor_self_cooldown", cdFormatted),
                            true
                    );
                    if (candidate.tickCount % 80 == 0 && candidate.level() != null) {
                        candidate.level().playSound(null, candidate.getX(), candidate.getY(), candidate.getZ(),
                                SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.35f, 1.0f);
                    }
                }
                if (recipient.tickCount % 60 == 0 && FullPowerConfig.SEND_MESSAGES.get()) {
                    recipient.displayClientMessage(
                            Component.translatable("message.dmz_ssj4fullpower.donor_cooldown",
                                    candidate.getDisplayName(), FullPowerTracker.formatTimeShort(donorCd)),
                            true
                    );
                }
                continue;
            }
            if (!candidate.isCreative() && d.data() != null && d.data().getResources() != null
                    && d.data().getMaxEnergy() > 0 && d.data().getResources().getCurrentEnergy() <= 0) {
                continue;
            }
            valid.add(candidate);
        }
        return valid;
    }

    private static void syncStatsSafe(ServerPlayer player) {
        if (player == null) return;
        try {
            NetworkHandler.sendToTrackingEntityAndSelf(new StatsSyncS2C(player), player);
        } catch (Throwable ignored) {
        }
    }

    public static void checkBothMasteryAdvancement(ServerPlayer player) {
        if (player == null) return;
        UUID id = player.getUUID();
        if (FullPowerTracker.getMastery(id, "GT") >= 100.0 && FullPowerTracker.getMastery(id, "DAIMA") >= 100.0) {
            grantAdvancementSafe(player, "both_mastery_100");
        }
    }

    public static void grantAdvancementSafe(ServerPlayer player, String advName) {
        if (player == null || player.getServer() == null) return;
        try {
            if (!FullPowerConfig.ENABLE_ADVANCEMENTS.get()) return;
            ResourceLocation id = new ResourceLocation(DmzSsj4FullPowerMod.MOD_ID, advName);
            Advancement adv = player.getServer().getAdvancements().getAdvancement(id);
            if (adv == null) return;
            AdvancementProgress progress = player.getAdvancements().getOrStartProgress(adv);
            if (!progress.isDone()) {
                for (String remaining : progress.getRemainingCriteria()) {
                    player.getAdvancements().award(adv, remaining);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void playChannelAnimation(ServerPlayer recipient, List<ServerPlayer> donors, int tick, double progress) {
        if (!(recipient.level() instanceof ServerLevel sl)) return;

        // Recipient stays grounded in the center during Ki transfer.

        if (FullPowerConfig.ENABLE_CHANNEL_ANIMATION.get()) {
            Vec3 center = recipient.position().add(0.0, 1.1, 0.0);

            if (tick % 2 == 0) {
                for (ServerPlayer donor : donors) {
                    if (donor == null || donor == recipient || donor.level() != recipient.level()) continue;
                    Vec3 from = donor.position().add(0.0, 1.15, 0.0);
                    Vec3 diff = center.subtract(from);
                    int steps = 6;
                    double phase = ((tick * 0.15) % 1.0);
                    for (int s = 0; s < steps; s++) {
                        double t = ((s / (double) steps) + phase) % 1.0;
                        Vec3 p = from.add(diff.scale(t));
                        double arc = Math.sin(t * Math.PI) * 0.45;
                        sl.sendParticles(s % 2 == 0 ? GOLD_SPARK : CRIMSON_SPARK, p.x, p.y + arc, p.z, 1, 0.04, 0.04, 0.04, 0.0);
                    }
                    sl.sendParticles(GOLD_SPARK, from.x, from.y, from.z, 2, 0.25, 0.25, 0.25, 0.01);
                }
            }

            double spinSpeed = 0.25 + (progress * 0.55);
            double angle = tick * spinSpeed;
            double radius = Math.max(0.55, 1.55 - (progress * 0.85));
            double height = (tick % 24) / 24.0 * 2.2;
            for (int arm = 0; arm < 2; arm++) {
                double a = angle + (arm * Math.PI);
                double px = recipient.getX() + Math.cos(a) * radius;
                double pz = recipient.getZ() + Math.sin(a) * radius;
                sl.sendParticles(arm == 0 ? CRIMSON_SPARK : GOLD_SPARK, px, recipient.getY() + 0.15 + height, pz, 1, 0.04, 0.04, 0.04, 0.01);
            }

            if (progress > 0.65 && tick % 4 == 0) {
                sl.sendParticles(WHITE_CORE, center.x, center.y, center.z, 2, 0.30, 0.40, 0.30, 0.02);
                sl.sendParticles(ParticleTypes.END_ROD, center.x, center.y, center.z, 1, 0.25, 0.35, 0.25, 0.03);
            }
        }

        if (FullPowerConfig.ENABLE_CHANNEL_SOUNDS.get()) {
            int soundInterval = progress > 0.7 ? 10 : 20;
            if (tick % soundInterval == 0) {
                float pitch = (float) (0.75 + (progress * 0.95));
                sl.playSound(null, recipient.getX(), recipient.getY(), recipient.getZ(),
                        MainSounds.AURA_START.get(), SoundSource.PLAYERS, 0.55f, pitch);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        if (event.isCanceled() || event.getAmount() <= 0.0f) return;

        LivingEntity target = event.getEntity();

        // Tactical interruption: taking damage from an attacker (mob/player) while receiving Ki interrupts channeling
        boolean hasAttacker = event.getSource() != null && event.getSource().getEntity() != null && event.getSource().getEntity() != target;
        if (hasAttacker && target instanceof ServerPlayer channelingVictim) {
            UUID vId = channelingVictim.getUUID();
            if (FullPowerTracker.getChannelTicks(vId) > 0) {
                FullPowerTracker.setChannelTicks(vId, 0);
                FullPowerTracker.setActiveDonorCount(vId, 0);
                if (channelingVictim.getServer() != null) {
                    KiShareService.releaseForRitual(channelingVictim.getServer(), vId);
                }
                if (channelingVictim.level() != null && FullPowerConfig.ENABLE_CHANNEL_SOUNDS.get()) {
                    channelingVictim.level().playSound(null, channelingVictim.getX(), channelingVictim.getY(), channelingVictim.getZ(),
                            SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 0.75f, 0.9f);
                }
                if (FullPowerConfig.SEND_MESSAGES.get()) {
                    channelingVictim.displayClientMessage(Component.translatable("message.dmz_ssj4fullpower.channel_interrupted"), true);
                }
                StatsData vData = StatsProvider.get(StatsCapability.INSTANCE, channelingVictim).orElse(null);
                FullPowerTracker.syncToClients(channelingVictim, vData);
            }
        }

        if (event.getAmount() < FullPowerConfig.MIN_DAMAGE_FOR_MASTERY.get()) return;
        LivingEntity rawSrc = event.getSource() != null && event.getSource().getEntity() instanceof LivingEntity le ? le : null;
        if (rawSrc == null || rawSrc == target) return;

        if (rawSrc instanceof ServerPlayer attacker && isValidCombatTarget(target)) {
            if (FullPowerTracker.getRemainingTicks(attacker.getUUID()) > 0 && canGainHitMastery(attacker)) {
                StatsData data = StatsProvider.get(StatsCapability.INSTANCE, attacker).orElse(null);
                String v = FullPowerTracker.isSaiyan(data) ? FullPowerTracker.detectSsj4Variant(data) : "NONE";
                if (!"NONE".equals(v)) {
                    FullPowerTracker.addMastery(attacker, v, FullPowerConfig.MASTERY_PER_HIT_DEALT.get());
                    if (FullPowerTracker.getMastery(attacker.getUUID(), v) >= 100.0) {
                        grantAdvancementSafe(attacker, "mastery_100");
                        checkBothMasteryAdvancement(attacker);
                    }
                    FullPowerTracker.syncToClients(attacker, data);
                }
            }
        }

        if (target instanceof ServerPlayer victim && isValidCombatTarget(rawSrc)) {
            if (FullPowerTracker.getRemainingTicks(victim.getUUID()) > 0 && canGainHitMastery(victim)) {
                StatsData data = StatsProvider.get(StatsCapability.INSTANCE, victim).orElse(null);
                String v = FullPowerTracker.isSaiyan(data) ? FullPowerTracker.detectSsj4Variant(data) : "NONE";
                if (!"NONE".equals(v)) {
                    FullPowerTracker.addMastery(victim, v, FullPowerConfig.MASTERY_PER_HIT_RECEIVED.get());
                    if (FullPowerTracker.getMastery(victim.getUUID(), v) >= 100.0) {
                        grantAdvancementSafe(victim, "mastery_100");
                        checkBothMasteryAdvancement(victim);
                    }
                    FullPowerTracker.syncToClients(victim, data);
                }
            }
        }
    }

    private static boolean canGainHitMastery(ServerPlayer player) {
        if (player == null || player.level() == null) return false;
        long now = player.level().getGameTime();
        Long last = LAST_MASTERY_HIT_TICK.get(player.getUUID());
        if (last != null && (now - last) < MASTERY_HIT_COOLDOWN_TICKS) return false;
        LAST_MASTERY_HIT_TICK.put(player.getUUID(), now);
        return true;
    }

    private static boolean isValidCombatTarget(LivingEntity entity) {
        if (entity == null || !entity.isAlive()) return false;
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (key != null && key.toString().toLowerCase(Locale.ROOT).contains("dummy")) return false;
        if (entity instanceof Player) return FullPowerConfig.ALLOW_PVP_MASTERY.get();
        if (entity instanceof AbstractVillager || entity instanceof TamableAnimal || entity instanceof AbstractHorse) return false;
        if (entity instanceof Monster || entity instanceof Enemy) return true;
        if (entity instanceof Mob mob) {
            var atk = mob.getAttribute(Attributes.ATTACK_DAMAGE);
            return atk != null && atk.getValue() > 0.0;
        }
        return false;
    }

    public static void activateFullPower(ServerPlayer recipient, StatsData data, List<ServerPlayer> donors, boolean forceBypassSsj4Check) {
        if (recipient == null) return;
        String actVariant = FullPowerTracker.detectSsj4Variant(data);
        if (FullPowerTracker.isPermanentMastered(recipient.getUUID(), actVariant)) {
            if (recipient.getServer() != null) {
                KiShareService.releaseForRitual(recipient.getServer(), recipient.getUUID());
            }
            if (FullPowerTracker.isPermanentSuppressed(recipient.getUUID())) {
                FullPowerTracker.setPermanentSuppressed(recipient.getUUID(), false);
                syncStatsSafe(recipient);
                FullPowerTracker.syncToClients(recipient, data);
                FullPowerNetwork.sendToPlayer(recipient, new FullPowerAwakenFxS2C("GT".equals(actVariant), 1.0f));
                return;
            }
            if (FullPowerConfig.SEND_MESSAGES.get()) {
                recipient.displayClientMessage(Component.translatable("message.dmz_ssj4fullpower.permanent_active"), true);
            }
            return;
        }
        if (!forceBypassSsj4Check) {
            if (!FullPowerTracker.isSaiyan(data)) {
                if (FullPowerConfig.SEND_MESSAGES.get()) {
                    recipient.sendSystemMessage(Component.translatable("message.dmz_ssj4fullpower.requires_saiyan"), false);
                }
                return;
            }
            if (!FullPowerTracker.isSsj4Active(data)) {
                if (FullPowerConfig.SEND_MESSAGES.get()) {
                    recipient.sendSystemMessage(Component.translatable("message.dmz_ssj4fullpower.requires_ssj4"), false);
                }
                return;
            }
        }

        MinecraftServer server = recipient.getServer();
        if (server != null) {
            KiShareService.releaseForRitual(server, recipient.getUUID());
        }

        int durationTicks = Math.max(20, (int) Math.round(FullPowerConfig.DURATION_MINUTES.get() * 1200.0));
        FullPowerTracker.setActiveVariant(recipient.getUUID(), actVariant);
        FullPowerTracker.setRemainingTicks(recipient, durationTicks);
        FullPowerTracker.setPermanentSuppressed(recipient.getUUID(), false);
        FullPowerTracker.applyRecipientCooldown(recipient, actVariant);

        String donorCdStr = FullPowerTracker.formatTimeShort((int) Math.round(FullPowerTracker.getDonorCooldownMinutes() * 1200.0));
        if (donors != null) {
            int requiredCount = FullPowerTracker.getRequiredDonors();
            int appliedDonors = 0;
            for (ServerPlayer d : donors) {
                if (appliedDonors >= requiredCount) break;
                if (d != null && d != recipient && d.isAlive()) {
                    appliedDonors++;
                    FullPowerTracker.applyDonorCooldown(d);
                    WorldBossSession wbSession = WorldBossManager.activeFor(recipient);
                    if (wbSession != null) {
                        WorldBossContribution.touch(wbSession.bossKey(), d);
                    }
                    StatsData dData = StatsProvider.get(StatsCapability.INSTANCE, d).orElse(null);
                    FullPowerTracker.syncToClients(d, dData);
                    if (FullPowerConfig.ENABLE_CHANNEL_SOUNDS.get() && d.level() != null) {
                        d.level().playSound(null, d.getX(), d.getY(), d.getZ(),
                                MainSounds.AURA_START.get(), SoundSource.PLAYERS, 0.65f, 1.35f);
                    }
                    if (FullPowerConfig.SEND_MESSAGES.get()) {
                        d.displayClientMessage(
                                Component.translatable("message.dmz_ssj4fullpower.donor_helped", recipient.getDisplayName(), donorCdStr),
                                true
                        );
                    }
                }
            }
        }

        grantAdvancementSafe(recipient, "root");
        grantAdvancementSafe(recipient, "full_power");
        if (FullPowerTracker.isSsj4Gt(data)) {
            grantAdvancementSafe(recipient, "limit_breaker");
        } else if (FullPowerTracker.isSsj4Daima(data)) {
            grantAdvancementSafe(recipient, "daima_max");
        }

        if (FullPowerConfig.RESTORE_KI_ON_ACTIVATE.get() && data != null && data.getResources() != null) {
            data.getResources().setCurrentEnergy(data.getMaxEnergy());
        }

        if (FullPowerConfig.ENABLE_PARTICLES.get() && recipient.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.END_ROD, recipient.getX(), recipient.getY() + 1.1, recipient.getZ(), 10, 0.35, 0.55, 0.35, 0.08);
            sl.sendParticles(ParticleTypes.FLAME, recipient.getX(), recipient.getY() + 1.0, recipient.getZ(), 6, 0.30, 0.45, 0.30, 0.05);
        }

        boolean isGt = FullPowerTracker.isSsj4Gt(data);
        if (FullPowerConfig.ENABLE_CHANNEL_SOUNDS.get() && recipient.level() != null) {
            float auraPitch = isGt ? 0.78f : 1.12f;
            recipient.level().playSound(null, recipient.getX(), recipient.getY(), recipient.getZ(),
                    MainSounds.AURA_START.get(), SoundSource.PLAYERS, 1.0f, auraPitch);
            recipient.level().playSound(null, recipient.getX(), recipient.getY(), recipient.getZ(),
                    SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.65f, isGt ? 0.90f : 1.25f);
        }

        boolean isRitualActivation = donors != null && !donors.isEmpty();
        UUID recipientUuid = recipient.getUUID();
        // Send brief DBZ anime camera shake, edge flash & ritual OST (only on Ki Share ritual!)
        FullPowerNetwork.sendToPlayer(recipient, new FullPowerAwakenFxS2C(isGt, 1.0f, false, isRitualActivation, recipientUuid));
        if (server != null) {
            for (ServerPlayer nearby : server.getPlayerList().getPlayers()) {
                if (nearby == null || nearby == recipient || nearby.level() != recipient.level()) continue;
                double distSqr = nearby.distanceToSqr(recipient);
                if (distSqr <= 256.0) {
                    float factor = (float) Math.max(0.25, 1.0 - (Math.sqrt(distSqr) / 16.0));
                    FullPowerNetwork.sendToPlayer(nearby, new FullPowerAwakenFxS2C(isGt, factor * 0.75f, false, isRitualActivation, recipientUuid));
                } else if (isRitualActivation && distSqr <= 2304.0) {
                    // Within 48 blocks: hear the ritual music without camera shake
                    FullPowerNetwork.sendToPlayer(nearby, new FullPowerAwakenFxS2C(isGt, 0.0f, false, true, recipientUuid));
                }
            }
        }

        // Awakening announcement is now displayed as a dynamic on-screen DBZ banner via FullPowerAwakenFxS2C.

        syncStatsSafe(recipient);
        if (FullPowerConfig.SEND_MESSAGES.get() && PartyManager.isInParty(recipient)) {
            String key = "DAIMA".equals(actVariant)
                    ? "message.dmz_ssj4fullpower.party_awakened_daima"
                    : "message.dmz_ssj4fullpower.party_awakened_gt";
            for (ServerPlayer ally : PartyManager.getAllPartyMembers(recipient)) {
                if (ally == recipient || ally.isSpectator()) continue;
                ally.displayClientMessage(Component.translatable(key, recipient.getDisplayName()), true);
            }
        }
        FullPowerTracker.syncToClients(recipient, data);
    }
}
