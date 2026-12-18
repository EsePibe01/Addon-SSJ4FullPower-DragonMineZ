package com.esepibe.dmzssj4fullpower.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class FullPowerClientConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_DBZ_HUD;
    public static final ForgeConfigSpec.ConfigValue<String> DBZ_HUD_ANCHOR;
    public static final ForgeConfigSpec.IntValue DBZ_HUD_OFFSET_X;
    public static final ForgeConfigSpec.IntValue DBZ_HUD_OFFSET_Y;
    public static final ForgeConfigSpec.IntValue DBZ_HUD_CUSTOM_X;
    public static final ForgeConfigSpec.IntValue DBZ_HUD_CUSTOM_Y;
    public static final ForgeConfigSpec.BooleanValue DBZ_HUD_VERTICAL;
    public static final ForgeConfigSpec.DoubleValue DBZ_HUD_SCALE;
    public static final ForgeConfigSpec.ConfigValue<String> DBZ_HUD_STYLE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_AWAKEN_FX;
    public static final ForgeConfigSpec.BooleanValue HIDE_CHESTPLATE_IN_SSJ4;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("hud");
        ENABLE_DBZ_HUD = builder
                .comment("Show DBZ-styled Full Power timer HUD exclusively for Saiyans.")
                .define("enableDbzHud", true);
        DBZ_HUD_ANCHOR = builder
                .comment("Default corner anchor when customX/customY are -1: BOTTOM_LEFT, TOP_LEFT, TOP_RIGHT, BOTTOM_RIGHT.")
                .define("dbzHudAnchor", "BOTTOM_LEFT");
        DBZ_HUD_OFFSET_X = builder
                .comment("Horizontal margin in pixels from the default corner.")
                .defineInRange("dbzHudOffsetX", 12, 0, 1000);
        DBZ_HUD_OFFSET_Y = builder
                .comment("Vertical margin in pixels from the default corner.")
                .defineInRange("dbzHudOffsetY", 12, 0, 1000);
        DBZ_HUD_CUSTOM_X = builder
                .comment("Custom X position set via /ssj4fphud drag editor (-1 = use default corner).")
                .defineInRange("dbzHudCustomX", -1, -1, 4096);
        DBZ_HUD_CUSTOM_Y = builder
                .comment("Custom Y position set via /ssj4fphud drag editor (-1 = use default corner).")
                .defineInRange("dbzHudCustomY", -1, -1, 4096);
        DBZ_HUD_VERTICAL = builder
                .comment("If true, renders the DBZ HUD in a sleek vertical pillar layout.")
                .define("dbzHudVertical", false);
        DBZ_HUD_SCALE = builder
                .comment("Visual scale multiplier of the DBZ HUD (0.6 to 1.8, default: 1.0).")
                .defineInRange("dbzHudScale", 1.0, 0.6, 1.8);
        DBZ_HUD_STYLE = builder
                .comment("DBZ aesthetic preset: DBZ_CLASSIC, DB_SUPER, DB_GT, SCOUTER.")
                .define("dbzHudStyle", "DBZ_CLASSIC");
        ENABLE_AWAKEN_FX = builder
                .comment("Enable brief DBZ anime camera shake and screen-edge flash when SSJ4 Full Power awakens nearby.")
                .define("enableAwakenFx", true);
        HIDE_CHESTPLATE_IN_SSJ4 = builder
                .comment("Visually hide equipped chestplate armor while transformed into any SSJ4 form (does not remove it from inventory).")
                .define("hideChestplateInSsj4", true);
        builder.pop();

        SPEC = builder.build();
    }

    private FullPowerClientConfig() {}
}
