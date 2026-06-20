package com.github.tacowasa059.dominomod.fabric;

import com.github.tacowasa059.dominomod.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;

public class DominoModFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        ModRegistry.register(new FabricRegistrationHelper());
    }
}
