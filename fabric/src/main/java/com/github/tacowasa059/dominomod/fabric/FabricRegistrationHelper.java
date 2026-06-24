package com.github.tacowasa059.dominomod.fabric;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import com.github.tacowasa059.dominomod.registry.IRegistrationHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

import java.util.function.Supplier;

/** Fabric registration: objects are registered eagerly into the vanilla registries. */
public class FabricRegistrationHelper implements IRegistrationHelper {

    @Override
    public <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> block) {
        T value = Registry.register(BuiltInRegistries.BLOCK, id(name), block.get());
        return () -> value;
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(String name, Supplier<T> item) {
        T value = Registry.register(BuiltInRegistries.ITEM, id(name), item.get());
        return () -> value;
    }

    @Override
    public Supplier<BlockEntityType<DominoBlockEntity>> registerBlockEntity(String name, Supplier<Block[]> blocks) {
        BlockEntityType<DominoBlockEntity> value = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id(name),
                FabricBlockEntityTypeBuilder.create(DominoBlockEntity::new, blocks.get()).build());
        return () -> value;
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String name, Supplier<CreativeModeTab> tab) {
        CreativeModeTab value = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id(name), tab.get());
        return () -> value;
    }

    @Override
    public void commit() {
        // Nothing to do: Fabric registers eagerly.
    }

    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
    }
}
