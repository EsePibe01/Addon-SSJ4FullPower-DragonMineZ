package com.esepibe.dmzssj4fullpower.init;

import com.esepibe.dmzssj4fullpower.DmzSsj4FullPowerMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class FullPowerSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, DmzSsj4FullPowerMod.MOD_ID);

    public static final RegistryObject<SoundEvent> OST_SSJ4 = register("ost_ssj4");
    public static final RegistryObject<SoundEvent> OST_DAIMA_SSJ4 = register("ost_daimassj4");

    private FullPowerSounds() {}

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(DmzSsj4FullPowerMod.MOD_ID, name)));
    }

    public static void register(IEventBus modBus) {
        SOUND_EVENTS.register(modBus);
    }
}
