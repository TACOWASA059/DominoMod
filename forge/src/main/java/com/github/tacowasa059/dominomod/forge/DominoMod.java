package com.github.tacowasa059.dominomod.forge;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.registry.ModRegistry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Constants.MOD_ID)
public class DominoMod {

    public DominoMod(FMLJavaModLoadingContext context) {
        // EventBus 7: the per-mod bus is now a BusGroup, obtained from the injected loading context.
        BusGroup modBus = context.getModBusGroup();
        ModRegistry.register(new ForgeRegistrationHelper(modBus));

        if (FMLEnvironment.dist == Dist.CLIENT) {
            // RegisterRenderers moved off the mod bus to its own static bus in Forge 61.
            EntityRenderersEvent.RegisterRenderers.BUS.addListener(ForgeClientSetup::onRegisterRenderers);
        }
    }
}
