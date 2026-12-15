package com.esepibe.dmzssj4fullpower.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class FullPowerConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue REQUIRED_SAIYAN_DONORS;
    public static final ForgeConfigSpec.BooleanValue REQUIRE_SAIYAN_RACE_FOR_DONORS;
    public static final ForgeConfigSpec.DoubleValue CHANNEL_SECONDS;
    public static final ForgeConfigSpec.DoubleValue DURATION_MINUTES;
    public static final ForgeConfigSpec.DoubleValue RECIPIENT_COOLDOWN_MINUTES;
    public static final ForgeConfigSpec.DoubleValue DONOR_COOLDOWN_MINUTES;

    public static final ForgeConfigSpec.DoubleValue EXTRA_MULTIPLIER_BONUS;
    public static final ForgeConfigSpec.DoubleValue KI_DRAIN_REDUCTION;
    public static final ForgeConfigSpec.BooleanValue RESTORE_KI_ON_ACTIVATE;

    public static final ForgeConfigSpec.BooleanValue ENABLE_PERMANENT_MASTERY;
    public static final ForgeConfigSpec.DoubleValue MASTERY_PER_HIT_DEALT;
    public static final ForgeConfigSpec.DoubleValue MASTERY_PER_HIT_RECEIVED;
    public static final ForgeConfigSpec.DoubleValue MASTERY_PASSIVE_PER_5S;
    public static final ForgeConfigSpec.DoubleValue MASTERY_BONUS_ON_COMPLETION;
    public static final ForgeConfigSpec.BooleanValue ALLOW_PVP_MASTERY;
    public static final ForgeConfigSpec.DoubleValue MIN_DAMAGE_FOR_MASTERY;

    public static final ForgeConfigSpec.BooleanValue ENABLE_LIMIT_BREAKER_FUR_STYLE;
    public static final ForgeConfigSpec.ConfigValue<String> LIMIT_BREAKER_FUR_HEX;
    public static final ForgeConfigSpec.ConfigValue<String> LIMIT_BREAKER_HAIR_HEX;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ADVANCEMENTS;

    public static final ForgeConfigSpec.BooleanValue ENABLE_CHANNEL_ANIMATION;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CHANNEL_LEVITATION;
    public static final ForgeConfigSpec.DoubleValue CHANNEL_LIFT_HEIGHT;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CHANNEL_SOUNDS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_PARTICLES;
    public static final ForgeConfigSpec.BooleanValue SEND_MESSAGES;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("ritual");
        REQUIRED_SAIYAN_DONORS = builder
                .comment("Number of helpers transferring Ki simultaneously to trigger SSJ4 Full Power (default: 1).")
                .defineInRange("requiredSaiyanDonors", 1, 1, 10);
        REQUIRE_SAIYAN_RACE_FOR_DONORS = builder
                .comment("If true, only Saiyan players count as valid donors.")
                .define("requireSaiyanRaceForDonors", true);
        CHANNEL_SECONDS = builder
                .comment("Seconds donors must sustain Ki Share to finish channeling.")
                .defineInRange("channelSeconds", 8.0, 1.0, 60.0);
        DURATION_MINUTES = builder
                .comment("Duration in minutes of temporary SSJ4 Full Power.")
                .defineInRange("durationMinutes", 5.0, 0.25, 60.0);
        RECIPIENT_COOLDOWN_MINUTES = builder
                .comment("Cooldown in minutes for the recipient after activating SSJ4 Full Power (default: 15.0).")
                .defineInRange("recipientCooldownMinutes", 15.0, 0.0, 240.0);
        DONOR_COOLDOWN_MINUTES = builder
                .comment("Cooldown in minutes for each Ki helper after contributing to SSJ4 Full Power (default: 15.0).")
                .defineInRange("donorCooldownMinutes", 15.0, 0.0, 240.0);
        builder.pop();

        builder.push("bonuses");
        EXTRA_MULTIPLIER_BONUS = builder
                .comment("Extra combat form multiplier boost (0.25 = +25%).")
                .defineInRange("extraMultiplierBonus", 0.25, 0.01, 2.0);
        KI_DRAIN_REDUCTION = builder
                .comment("Ki drain reduction fraction (0.35 = 35% less Ki drain).")
                .defineInRange("kiDrainReduction", 0.35, 0.0, 0.95);
        RESTORE_KI_ON_ACTIVATE = builder
                .comment("Restores recipient Ki to full upon awakening.")
                .define("restoreKiOnActivate", true);
        builder.pop();

        builder.push("mastery");
        ENABLE_PERMANENT_MASTERY = builder
                .comment("Makes Full Power permanent in SSJ4 at 100% mastery.")
                .define("enablePermanentMastery", true);
        MASTERY_PER_HIT_DEALT = builder
                .comment("Mastery gained per valid combat hit dealt while active.")
                .defineInRange("masteryPerHitDealt", 0.50, 0.0, 25.0);
        MASTERY_PER_HIT_RECEIVED = builder
                .comment("Mastery gained per valid combat hit received while active.")
                .defineInRange("masteryPerHitReceived", 0.50, 0.0, 25.0);
        MASTERY_PASSIVE_PER_5S = builder
                .comment("Passive mastery gained every 5 seconds while active.")
                .defineInRange("masteryPassivePer5s", 0.20, 0.0, 25.0);
        MASTERY_BONUS_ON_COMPLETION = builder
                .comment("Bonus mastery when finishing a full cycle.")
                .defineInRange("masteryBonusOnCompletion", 8.0, 0.0, 100.0);
        ALLOW_PVP_MASTERY = builder
                .comment("If false, hitting or being hit by other players does not grant mastery (prevents co-op farming).")
                .define("allowPvpMastery", false);
        MIN_DAMAGE_FOR_MASTERY = builder
                .comment("Minimum damage required on a combat hit to grant mastery.")
                .defineInRange("minDamageForMastery", 2.0, 0.1, 100.0);
        builder.pop();

        builder.push("visuals_and_animation");
        ENABLE_LIMIT_BREAKER_FUR_STYLE = builder
                .comment("Enable Limit Breaker fur & hair color override + aura on SSJ4 GT Full Power.")
                .define("enableLimitBreakerFurStyle", true);
        LIMIT_BREAKER_FUR_HEX = builder
                .comment("Hex color for SSJ4 GT body fur in Limit Breaker Full Power (e.g. #C9184A).")
                .define("limitBreakerFurHex", "#C9184A");
        LIMIT_BREAKER_HAIR_HEX = builder
                .comment("Hex color for SSJ4 GT hair/fur accents in Limit Breaker Full Power (e.g. #FF2A6D).")
                .define("limitBreakerHairHex", "#FF2A6D");
        ENABLE_ADVANCEMENTS = builder
                .comment("Grant Dragon Ball / Full Power advancements when milestones are reached.")
                .define("enableAdvancements", true);
        ENABLE_CHANNEL_ANIMATION = builder
                .comment("Enable Ki transfer streams and spiral during channeling.")
                .define("enableChannelAnimation", true);
        ENABLE_CHANNEL_LEVITATION = builder
                .comment("Lift recipient gently during channeling when there is headroom above.")
                .define("enableChannelLevitation", false);
        CHANNEL_LIFT_HEIGHT = builder
                .comment("Maximum vertical lift in blocks.")
                .defineInRange("channelLiftHeight", 2.2, 0.0, 8.0);
        ENABLE_CHANNEL_SOUNDS = builder
                .comment("Play charge and awakening sounds.")
                .define("enableChannelSounds", true);
        ENABLE_PARTICLES = builder
                .comment("Spawn a brief 1-second awakening burst on activation (no continuous dust particles).")
                .define("enableParticles", true);
        SEND_MESSAGES = builder
                .comment("Send status messages.")
                .define("sendMessages", true);
        builder.pop();

        SPEC = builder.build();
    }

    private FullPowerConfig() {}
}
