package com.github.tacowasa059.dominomod.forge;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.registry.ModRegistry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Constants.MOD_ID)
public class DominoMod {

    public DominoMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRegistry.register(new ForgeRegistrationHelper(modBus));

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modBus.addListener(ForgeClientSetup::onRegisterRenderers);
        }
    }
}
