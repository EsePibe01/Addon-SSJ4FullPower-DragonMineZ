package com.esepibe.dmzssj4fullpower.data;

import com.dragonminez.common.stats.StatsData;
import com.esepibe.dmzssj4fullpower.config.FullPowerConfig;
import com.esepibe.dmzssj4fullpower.network.FullPowerNetwork;
import com.esepibe.dmzssj4fullpower.network.FullPowerSyncS2C;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class FullPowerTracker {
    private static final String NBT_ROOT = "dmz_ssj4fullpower";
    private static final String NBT_REMAINING_TICKS = "remainingTicks";
    private static final String NBT_ACTIVE_VARIANT = "activeVariant";
    private static final String NBT_MASTERY_GT = "masteryGt";
    private static final String NBT_MASTERY_DAIMA = "masteryDaima";
    private static final String NBT_COOLDOWN_GT = "cooldownGt";
    private static final String NBT_COOLDOWN_DAIMA = "cooldownDaima";
    private static final String NBT_COOLDOWN_DONOR = "cooldownDonor";

    private static final Map<UUID, Integer> ACTIVE_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, String> ACTIVE_VARIANT = new ConcurrentHashMap<>();
    private static final Map<UUID, Double> MASTERY_GT_CACHE = new ConcurrentHashMap<>();
    private static final Map<UUID, Double> MASTERY_DAIMA_CACHE = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> COOLDOWN_GT_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> COOLDOWN_DAIMA_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> COOLDOWN_DONOR_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> CHANNEL_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> ACTIVE_DONOR_COUNT = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> SIMULATED_DONORS = new ConcurrentHashMap<>();
    private static final Set<UUID> SUPPRESSED_PERMANENT = ConcurrentHashMap.newKeySet();

    private static volatile int runtimeRequiredDonorsOverride = -1;
    private static volatile double runtimeChannelSecondsOverride = -1.0;
    private static volatile double runtimeRecipientCooldownMinutesOverride = -1.0;
    private static volatile double runtimeDonorCooldownMinutesOverride = -1.0;
    private static volatile Boolean runtimeLimitBreakerStyleOverride = null;
    private static volatile String runtimeFurHexOverride = null;
    private static volatile String runtimeHairHexOverride = null;

    private FullPowerTracker() {}

    public static String detectSsj4Variant(StatsData data) {
        if (data == null || data.getCharacter() == null) return "NONE";
        var character = data.getCharacter();
        if (!character.hasActiveForm()) return "NONE";

        String group = character.getActiveFormGroup();
        String form = character.getActiveForm();
        if (group == null || form == null) return "NONE";

        String g = group.toLowerCase(Locale.ROOT);
        String f = form.toLowerCase(Locale.ROOT);
        if (!f.equals("supersaiyan4") && !f.contains("ssj4")) return "NONE";

        if (g.equals("oozaru")) return "GT";
        if (g.equals("supersaiyan")) return "DAIMA";

        var formData = character.getActiveFormData();
        if (formData != null && formData.hasCustomModel() && formData.getCustomModel() != null) {
            String cm = formData.getCustomModel().toLowerCase(Locale.ROOT);
            if (cm.contains("ssj4d") || cm.contains("daima")) return "DAIMA";
            if (cm.contains("ssj4gt") || cm.contains("gt")) return "GT";
        }
        return "NONE";
    }

    public static boolean isSsj4Active(StatsData data) {
        return !"NONE".equals(detectSsj4Variant(data));
    }

    public static boolean isSsj4Gt(StatsData data) {
        return "GT".equals(detectSsj4Variant(data));
    }

    public static boolean isSsj4Daima(StatsData data) {
        return "DAIMA".equals(detectSsj4Variant(data));
    }

    public static boolean isSaiyan(StatsData data) {
        if (data == null || data.getCharacter() == null) return false;
        String race = data.getCharacter().getRaceName();
        return race != null && race.equalsIgnoreCase("saiyan");
    }

    public static boolean isPermanentSuppressed(UUID id) {
        return id != null && SUPPRESSED_PERMANENT.contains(id);
    }

    public static void setPermanentSuppressed(UUID id, boolean suppressed) {
        if (id == null) return;
        if (suppressed) SUPPRESSED_PERMANENT.add(id);
        else SUPPRESSED_PERMANENT.remove(id);
    }

    public static boolean isFullPowerEffective(StatsData data) {
        if (data == null || !isSaiyan(data)) return false;
        String variant = detectSsj4Variant(data);
        if ("NONE".equals(variant)) return false;
        Player player = data.getPlayer();
        if (player == null) return false;
        UUID id = player.getUUID();
        if (player.level() != null && player.level().isClientSide) {
            return isClientFullPowerEffective(id);
        }
        if (isPermanentSuppressed(id)) return false;
        if (getRemainingTicks(id) > 0) {
            String locked = getActiveVariant(id);
            if ("NONE".equals(locked) || locked.equals(variant)) return true;
        }
        return FullPowerConfig.ENABLE_PERMANENT_MASTERY.get() && getMastery(id, variant) >= 100.0;
    }

    private static boolean isClientFullPowerEffective(UUID id) {
        Boolean res = net.minecraftforge.fml.DistExecutor.unsafeCallWhenOn(
                net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> {
                    var entry = com.esepibe.dmzssj4fullpower.client.ClientFullPowerState.get(id);
                    if (entry == null || entry.suppressed()) return false;
                    if (entry.remainingTicks() > 0) return true;
                    return FullPowerConfig.ENABLE_PERMANENT_MASTERY.get() && entry.mastery() >= 100.0;
                }
        );
        return Boolean.TRUE.equals(res);
    }

    public static boolean isPermanentMastered(UUID id, String variant) {
        if (id == null || variant == null || "NONE".equals(variant)) return false;
        try {
            return FullPowerConfig.ENABLE_PERMANENT_MASTERY.get() && getMastery(id, variant) >= 100.0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static FullPowerSyncS2C buildSyncPacket(UUID id, StatsData data) {
        String variant = detectSsj4Variant(data);
        boolean suppressed = isPermanentSuppressed(id);
        boolean lbActive = "GT".equals(variant) && isLimitBreakerFurStyleEnabled() && isFullPowerEffective(data);
        int maxDur = Math.max(20, (int) Math.round(FullPowerConfig.DURATION_MINUTES.get() * 1200.0));
        int maxCd = Math.max(20, (int) Math.round(getRecipientCooldownMinutes() * 1200.0));
        int chTarget = Math.max(10, (int) Math.round(getChannelSeconds() * 20.0));
        float chProg = Math.min(1.0f, (float) getChannelTicks(id) / (float) chTarget);
        double activeMastery = "DAIMA".equals(variant) ? getMastery(id, "DAIMA") : getMastery(id, "GT");
        return new FullPowerSyncS2C(
                id,
                getRemainingTicks(id),
                maxDur,
                getCooldownTicks(id, variant),
                maxCd,
                chProg,
                getActiveDonorCount(id),
                getRequiredDonors(),
                activeMastery,
                getMastery(id, "GT"),
                getMastery(id, "DAIMA"),
                variant,
                lbActive,
                suppressed,
                getLimitBreakerFurHex(),
                getLimitBreakerHairHex()
        );
    }

    public static void syncToClients(ServerPlayer player, StatsData data) {
        if (player == null) return;
        FullPowerNetwork.sendToTrackingAndSelf(player, buildSyncPacket(player.getUUID(), data));
    }

    public static void syncToViewer(ServerPlayer subject, StatsData data, ServerPlayer viewer) {
        if (subject == null || viewer == null) return;
        FullPowerNetwork.sendToPlayer(viewer, buildSyncPacket(subject.getUUID(), data));
    }

    public static double getRecipientCooldownMinutes() {
        if (runtimeRecipientCooldownMinutesOverride >= 0.0) return runtimeRecipientCooldownMinutesOverride;
        return FullPowerConfig.RECIPIENT_COOLDOWN_MINUTES.get();
    }

    public static double getDonorCooldownMinutes() {
        if (runtimeDonorCooldownMinutesOverride >= 0.0) return runtimeDonorCooldownMinutesOverride;
        return FullPowerConfig.DONOR_COOLDOWN_MINUTES.get();
    }

    public static void setCooldownMinutesOverride(double recipientMinutes, double donorMinutes) {
        runtimeRecipientCooldownMinutesOverride = recipientMinutes < 0.0 ? -1.0 : Math.min(240.0, recipientMinutes);
        runtimeDonorCooldownMinutesOverride = donorMinutes < 0.0 ? -1.0 : Math.min(240.0, donorMinutes);
    }

    private static Map<UUID, Integer> cooldownMapFor(String variant) {
        return "DAIMA".equalsIgnoreCase(variant) ? COOLDOWN_DAIMA_TICKS : COOLDOWN_GT_TICKS;
    }

    public static int getCooldownTicks(UUID id, String variant) {
        if (id == null || variant == null || "NONE".equalsIgnoreCase(variant)) return 0;
        return Math.max(0, cooldownMapFor(variant).getOrDefault(id, 0));
    }

    public static void setCooldownTicksMemoryOnly(UUID id, String variant, int ticks) {
        if (id == null || variant == null || "NONE".equalsIgnoreCase(variant)) return;
        Map<UUID, Integer> map = cooldownMapFor(variant);
        if (ticks > 0) map.put(id, ticks);
        else map.remove(id);
    }

    public static void setCooldownTicks(ServerPlayer player, String variant, int ticks) {
        if (player == null) return;
        setCooldownTicksMemoryOnly(player.getUUID(), variant, Math.max(0, ticks));
        saveToNbt(player);
    }

    public static int getDonorCooldownTicks(UUID id) {
        if (id == null) return 0;
        return Math.max(0, COOLDOWN_DONOR_TICKS.getOrDefault(id, 0));
    }

    public static void setDonorCooldownTicksMemoryOnly(UUID id, int ticks) {
        if (id == null) return;
        if (ticks > 0) COOLDOWN_DONOR_TICKS.put(id, ticks);
        else COOLDOWN_DONOR_TICKS.remove(id);
    }

    public static void setDonorCooldownTicks(ServerPlayer player, int ticks) {
        if (player == null) return;
        setDonorCooldownTicksMemoryOnly(player.getUUID(), Math.max(0, ticks));
        saveToNbt(player);
    }

    public static void clearAllCooldowns(ServerPlayer player) {
        if (player == null) return;
        UUID id = player.getUUID();
        COOLDOWN_GT_TICKS.remove(id);
        COOLDOWN_DAIMA_TICKS.remove(id);
        COOLDOWN_DONOR_TICKS.remove(id);
        saveToNbt(player);
    }

    public static void applyRecipientCooldown(ServerPlayer player, String variant) {
        if (player == null || variant == null || "NONE".equalsIgnoreCase(variant)) return;
        if (isPermanentMastered(player.getUUID(), variant)) {
            setCooldownTicks(player, variant, 0);
            return;
        }
        int ticks = (int) Math.round(getRecipientCooldownMinutes() * 1200.0);
        setCooldownTicks(player, variant, Math.max(getCooldownTicks(player.getUUID(), variant), ticks));
    }

    public static void applyDonorCooldown(ServerPlayer donor) {
        if (donor == null) return;
        int ticks = (int) Math.round(getDonorCooldownMinutes() * 1200.0);
        setDonorCooldownTicks(donor, Math.max(getDonorCooldownTicks(donor.getUUID()), ticks));
    }

    public static String formatTimeShort(int ticks) {
        int sec = Math.max(0, (ticks + 19) / 20);
        return (sec / 60) + ":" + String.format(Locale.ROOT, "%02d", sec % 60);
    }

    public static boolean isLimitBreakerFurStyleEnabled() {
        if (runtimeLimitBreakerStyleOverride != null) return runtimeLimitBreakerStyleOverride;
        return FullPowerConfig.ENABLE_LIMIT_BREAKER_FUR_STYLE.get();
    }

    public static void setLimitBreakerFurStyleOverride(Boolean enabled) {
        runtimeLimitBreakerStyleOverride = enabled;
    }

    public static String getLimitBreakerFurHex() {
        String raw = runtimeFurHexOverride != null ? runtimeFurHexOverride : FullPowerConfig.LIMIT_BREAKER_FUR_HEX.get();
        return sanitizeHex(raw, "#C9184A");
    }

    public static String getLimitBreakerHairHex() {
        String raw = runtimeHairHexOverride != null ? runtimeHairHexOverride : FullPowerConfig.LIMIT_BREAKER_HAIR_HEX.get();
        return sanitizeHex(raw, "#FF2A6D");
    }

    public static void setLimitBreakerColorsOverride(String furHex, String hairHex) {
        runtimeFurHexOverride = sanitizeHex(furHex, "#C9184A");
        runtimeHairHexOverride = sanitizeHex(hairHex, "#FF2A6D");
    }

    private static String sanitizeHex(String raw, String fallback) {
        if (raw == null) return fallback;
        String clean = raw.trim();
        if (!clean.startsWith("#")) clean = "#" + clean;
        return clean.matches("^#[0-9A-Fa-f]{6}$") ? clean.toUpperCase(Locale.ROOT) : fallback;
    }

    public static int getRequiredDonors() {
        if (runtimeRequiredDonorsOverride > 0) return runtimeRequiredDonorsOverride;
        return FullPowerConfig.REQUIRED_SAIYAN_DONORS.get();
    }

    public static void setRequiredDonorsOverride(int count) {
        runtimeRequiredDonorsOverride = count <= 0 ? -1 : Math.max(1, Math.min(10, count));
    }

    public static double getChannelSeconds() {
        if (runtimeChannelSecondsOverride > 0.0) return runtimeChannelSecondsOverride;
        return FullPowerConfig.CHANNEL_SECONDS.get();
    }

    public static void setChannelSecondsOverride(double seconds) {
        runtimeChannelSecondsOverride = seconds <= 0.0 ? -1.0 : Math.max(0.5, Math.min(60.0, seconds));
    }

    public static int getSimulatedDonors(UUID id) {
        return id == null ? 0 : SIMULATED_DONORS.getOrDefault(id, 0);
    }

    public static void setSimulatedDonors(UUID id, int count) {
        if (id == null) return;
        if (count <= 0) SIMULATED_DONORS.remove(id);
        else SIMULATED_DONORS.put(id, Math.max(0, Math.min(10, count)));
    }

    public static int getRemainingTicks(UUID id) {
        return id == null ? 0 : Math.max(0, ACTIVE_TICKS.getOrDefault(id, 0));
    }

    public static String getActiveVariant(UUID id) {
        if (id == null) return "NONE";
        return ACTIVE_VARIANT.getOrDefault(id, "NONE");
    }

    public static void setActiveVariant(UUID id, String variant) {
        if (id == null) return;
        if (variant == null || "NONE".equalsIgnoreCase(variant)) ACTIVE_VARIANT.remove(id);
        else ACTIVE_VARIANT.put(id, variant.toUpperCase(Locale.ROOT));
    }

    public static void setRemainingTicksMemoryOnly(UUID id, int ticks) {
        if (id == null) return;
        if (ticks > 0) ACTIVE_TICKS.put(id, ticks);
        else {
            ACTIVE_TICKS.remove(id);
            ACTIVE_VARIANT.remove(id);
        }
    }

    public static void setRemainingTicks(ServerPlayer player, int ticks) {
        if (player == null) return;
        setRemainingTicksMemoryOnly(player.getUUID(), Math.max(0, ticks));
        saveToNbt(player);
    }

    public static double getMastery(UUID id, String variant) {
        if (id == null || variant == null) return 0.0;
        if ("DAIMA".equalsIgnoreCase(variant)) {
            return MASTERY_DAIMA_CACHE.getOrDefault(id, 0.0);
        }
        return MASTERY_GT_CACHE.getOrDefault(id, 0.0);
    }

    public static void setMastery(ServerPlayer player, String variant, double mastery) {
        if (player == null || variant == null || "NONE".equalsIgnoreCase(variant)) return;
        UUID id = player.getUUID();
        boolean isDaima = "DAIMA".equalsIgnoreCase(variant);
        Map<UUID, Double> cache = isDaima ? MASTERY_DAIMA_CACHE : MASTERY_GT_CACHE;
        double prev = cache.getOrDefault(id, 0.0);
        double clamped = Math.max(0.0, Math.min(100.0, mastery));
        cache.put(id, clamped);
        if (clamped >= 100.0 && FullPowerConfig.ENABLE_PERMANENT_MASTERY.get()) {
            ACTIVE_TICKS.remove(id);
            CHANNEL_TICKS.remove(id);
        ACTIVE_DONOR_COUNT.remove(id);
        }
        saveToNbt(player);
        if (prev < 100.0 && clamped >= 100.0 && FullPowerConfig.ENABLE_PERMANENT_MASTERY.get()) {
            FullPowerNetwork.sendToPlayer(player, new com.esepibe.dmzssj4fullpower.network.FullPowerAwakenFxS2C(!isDaima, 0.85f, true));
            if (player.level() != null) {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.9f, 1.05f);
            }
        }
    }

    public static void addMastery(ServerPlayer player, String variant, double amount) {
        if (player == null || amount <= 0.0 || variant == null || "NONE".equalsIgnoreCase(variant)
                || !FullPowerConfig.ENABLE_PERMANENT_MASTERY.get()) return;
        UUID id = player.getUUID();
        boolean isDaima = "DAIMA".equalsIgnoreCase(variant);
        Map<UUID, Double> cache = isDaima ? MASTERY_DAIMA_CACHE : MASTERY_GT_CACHE;
        final boolean[] unlockedNow = {false};
        double updated = cache.compute(id, (k, prev) -> {
            double p = prev == null ? 0.0 : prev;
            if (p >= 100.0) return 100.0;
            double next = Math.max(0.0, Math.min(100.0, p + amount));
            if (p < 100.0 && next >= 100.0) {
                unlockedNow[0] = true;
            }
            return next;
        });
        if (updated >= 100.0) {
            if (variant.equalsIgnoreCase(getActiveVariant(id))) {
                ACTIVE_TICKS.remove(id);
                ACTIVE_VARIANT.remove(id);
            }
            cooldownMapFor(variant).remove(id);
            CHANNEL_TICKS.remove(id);
            ACTIVE_DONOR_COUNT.remove(id);
        }
        saveToNbt(player);
        if (unlockedNow[0]) {
            FullPowerNetwork.sendToPlayer(player, new com.esepibe.dmzssj4fullpower.network.FullPowerAwakenFxS2C(!isDaima, 0.85f, true));
            if (player.level() != null) {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.9f, 1.05f);
            }
        }
    }

    public static int getActiveDonorCount(UUID id) {
        return id == null ? 0 : Math.max(0, ACTIVE_DONOR_COUNT.getOrDefault(id, 0));
    }

    public static void setActiveDonorCount(UUID id, int count) {
        if (id == null) return;
        if (count > 0) ACTIVE_DONOR_COUNT.put(id, count);
        else ACTIVE_DONOR_COUNT.remove(id);
    }

    public static int getChannelTicks(UUID id) {
        return id == null ? 0 : Math.max(0, CHANNEL_TICKS.getOrDefault(id, 0));
    }

    public static void setChannelTicks(UUID id, int ticks) {
        if (id == null) return;
        if (ticks > 0) CHANNEL_TICKS.put(id, ticks);
        else CHANNEL_TICKS.remove(id);
        ACTIVE_DONOR_COUNT.remove(id);
    }

    public static void loadFromNbt(ServerPlayer player) {
        if (player == null) return;
        CompoundTag root = player.getPersistentData().getCompound(NBT_ROOT);
        int ticks = Math.max(0, root.getInt(NBT_REMAINING_TICKS));
        String savedVar = root.getString(NBT_ACTIVE_VARIANT);
        int cdGt = Math.max(0, root.getInt(NBT_COOLDOWN_GT));
        int cdDaima = Math.max(0, root.getInt(NBT_COOLDOWN_DAIMA));
        int cdDonor = Math.max(0, root.getInt(NBT_COOLDOWN_DONOR));
        double mGt = root.getDouble(NBT_MASTERY_GT);
        double mDaima = root.getDouble(NBT_MASTERY_DAIMA);
        setRemainingTicksMemoryOnly(player.getUUID(), ticks);
        if (ticks > 0 && savedVar != null && !savedVar.isEmpty()) setActiveVariant(player.getUUID(), savedVar);
        setCooldownTicksMemoryOnly(player.getUUID(), "GT", cdGt);
        setCooldownTicksMemoryOnly(player.getUUID(), "DAIMA", cdDaima);
        setDonorCooldownTicksMemoryOnly(player.getUUID(), cdDonor);
        MASTERY_GT_CACHE.put(player.getUUID(), Math.max(0.0, Math.min(100.0, mGt)));
        MASTERY_DAIMA_CACHE.put(player.getUUID(), Math.max(0.0, Math.min(100.0, mDaima)));
    }

    public static void saveToNbt(ServerPlayer player) {
        if (player == null) return;
        UUID id = player.getUUID();
        CompoundTag root = new CompoundTag();
        root.putInt(NBT_REMAINING_TICKS, getRemainingTicks(id));
        root.putString(NBT_ACTIVE_VARIANT, getActiveVariant(id));
        root.putInt(NBT_COOLDOWN_GT, getCooldownTicks(id, "GT"));
        root.putInt(NBT_COOLDOWN_DAIMA, getCooldownTicks(id, "DAIMA"));
        root.putInt(NBT_COOLDOWN_DONOR, getDonorCooldownTicks(id));
        root.putDouble(NBT_MASTERY_GT, getMastery(id, "GT"));
        root.putDouble(NBT_MASTERY_DAIMA, getMastery(id, "DAIMA"));
        player.getPersistentData().put(NBT_ROOT, root);
    }

    public static void copyPersistence(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean wasDeath) {
        if (oldPlayer == null || newPlayer == null) return;
        CompoundTag oldRoot = oldPlayer.getPersistentData().getCompound(NBT_ROOT);
        int remTicks = wasDeath ? 0 : Math.max(0, oldRoot.getInt(NBT_REMAINING_TICKS));
        String actVar = wasDeath ? "NONE" : oldRoot.getString(NBT_ACTIVE_VARIANT);
        int cdGt = Math.max(0, oldRoot.getInt(NBT_COOLDOWN_GT));
        int cdDaima = Math.max(0, oldRoot.getInt(NBT_COOLDOWN_DAIMA));
        int cdDonor = Math.max(0, oldRoot.getInt(NBT_COOLDOWN_DONOR));
        double mGt = Math.max(0.0, Math.min(100.0, oldRoot.getDouble(NBT_MASTERY_GT)));
        double mDaima = Math.max(0.0, Math.min(100.0, oldRoot.getDouble(NBT_MASTERY_DAIMA)));
        CompoundTag copy = new CompoundTag();
        copy.putInt(NBT_REMAINING_TICKS, remTicks);
        copy.putString(NBT_ACTIVE_VARIANT, actVar == null ? "NONE" : actVar);
        copy.putInt(NBT_COOLDOWN_GT, cdGt);
        copy.putInt(NBT_COOLDOWN_DAIMA, cdDaima);
        copy.putInt(NBT_COOLDOWN_DONOR, cdDonor);
        copy.putDouble(NBT_MASTERY_GT, mGt);
        copy.putDouble(NBT_MASTERY_DAIMA, mDaima);
        newPlayer.getPersistentData().put(NBT_ROOT, copy);
        UUID newId = newPlayer.getUUID();
        setRemainingTicksMemoryOnly(newId, remTicks);
        if (remTicks > 0 && actVar != null && !actVar.isEmpty()) setActiveVariant(newId, actVar);
        CHANNEL_TICKS.remove(newId);
        ACTIVE_DONOR_COUNT.remove(newId);
        SUPPRESSED_PERMANENT.remove(newId);
        setCooldownTicksMemoryOnly(newId, "GT", cdGt);
        setCooldownTicksMemoryOnly(newId, "DAIMA", cdDaima);
        setDonorCooldownTicksMemoryOnly(newId, cdDonor);
        MASTERY_GT_CACHE.put(newId, mGt);
        MASTERY_DAIMA_CACHE.put(newId, mDaima);
    }

    public static void clearSession(UUID id) {
        if (id == null) return;
        ACTIVE_TICKS.remove(id);
        ACTIVE_VARIANT.remove(id);
        MASTERY_GT_CACHE.remove(id);
        MASTERY_DAIMA_CACHE.remove(id);
        COOLDOWN_GT_TICKS.remove(id);
        COOLDOWN_DAIMA_TICKS.remove(id);
        COOLDOWN_DONOR_TICKS.remove(id);
        CHANNEL_TICKS.remove(id);
        ACTIVE_DONOR_COUNT.remove(id);
        SIMULATED_DONORS.remove(id);
        SUPPRESSED_PERMANENT.remove(id);
    }

    public static void clearAll() {
        ACTIVE_TICKS.clear();
        ACTIVE_VARIANT.clear();
        MASTERY_GT_CACHE.clear();
        MASTERY_DAIMA_CACHE.clear();
        COOLDOWN_GT_TICKS.clear();
        COOLDOWN_DAIMA_TICKS.clear();
        COOLDOWN_DONOR_TICKS.clear();
        CHANNEL_TICKS.clear();
        ACTIVE_DONOR_COUNT.clear();
        SIMULATED_DONORS.clear();
        SUPPRESSED_PERMANENT.clear();
        runtimeRequiredDonorsOverride = -1;
        runtimeChannelSecondsOverride = -1.0;
        runtimeRecipientCooldownMinutesOverride = -1.0;
        runtimeDonorCooldownMinutesOverride = -1.0;
        runtimeLimitBreakerStyleOverride = null;
        runtimeFurHexOverride = null;
        runtimeHairHexOverride = null;
    }
}
