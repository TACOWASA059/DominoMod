package com.github.tacowasa059.dominomod.forge;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import com.github.tacowasa059.dominomod.registry.IRegistrationHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;
import java.util.function.Supplier;

/** Forge registration backed by {@link DeferredRegister}s that are committed to the mod bus group. */
public class ForgeRegistrationHelper implements IRegistrationHelper {

    private final DeferredRegister<Block> blocks = DeferredRegister.create(ForgeRegistries.BLOCKS, Constants.MOD_ID);
    private final DeferredRegister<Item> items = DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID);
    private final DeferredRegister<BlockEntityType<?>> blockEntities = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Constants.MOD_ID);
    private final DeferredRegister<CreativeModeTab> tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);

    private final BusGroup modBus;

    public ForgeRegistrationHelper(BusGroup modBus) {
        this.modBus = modBus;
    }

    @Override
    public <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> block) {
        return blocks.register(name, block);
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(String name, Supplier<T> item) {
        return items.register(name, item);
    }

    @Override
    public Supplier<BlockEntityType<DominoBlockEntity>> registerBlockEntity(String name, Supplier<Block[]> blocks) {
        return blockEntities.register(name,
                () -> new BlockEntityType<>(DominoBlockEntity::new, Set.of(blocks.get())));
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String name, Supplier<CreativeModeTab> tab) {
        return tabs.register(name, tab);
    }

    @Override
    public void commit() {
        // 1.21.9+/EventBus 7: DeferredRegister.register now takes the mod BusGroup, not an IEventBus.
        blocks.register(modBus);
        items.register(modBus);
        blockEntities.register(modBus);
        tabs.register(modBus);
    }
}
