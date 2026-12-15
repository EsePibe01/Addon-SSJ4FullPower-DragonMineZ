package com.esepibe.dmzssj4fullpower;

import com.esepibe.dmzssj4fullpower.config.FullPowerClientConfig;
import com.esepibe.dmzssj4fullpower.config.FullPowerConfig;
import com.esepibe.dmzssj4fullpower.init.FullPowerSounds;
import com.esepibe.dmzssj4fullpower.network.FullPowerNetwork;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(DmzSsj4FullPowerMod.MOD_ID)
public class DmzSsj4FullPowerMod {
    public static final String MOD_ID = "dmz_ssj4fullpower";

    public DmzSsj4FullPowerMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, FullPowerConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, FullPowerClientConfig.SPEC);
        FullPowerSounds.register(FMLJavaModLoadingContext.get().getModEventBus());
        FullPowerNetwork.register();
    }
}
