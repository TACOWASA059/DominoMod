package com.github.tacowasa059.dominomod.neoforge;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.registry.ModRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(Constants.MOD_ID)
public class DominoMod {

    public DominoMod(IEventBus modBus) {
        ModRegistry.register(new NeoForgeRegistrationHelper(modBus));

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            modBus.addListener(NeoForgeClientSetup::onRegisterRenderers);
        }
    }
}
