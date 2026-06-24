package com.github.tacowasa059.dominomod.neoforge;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import com.github.tacowasa059.dominomod.registry.IRegistrationHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Set;
import java.util.function.Supplier;

/** NeoForge registration backed by {@link DeferredRegister}s committed to the mod event bus. */
public class NeoForgeRegistrationHelper implements IRegistrationHelper {

    private final DeferredRegister<Block> blocks = DeferredRegister.create(Registries.BLOCK, Constants.MOD_ID);
    private final DeferredRegister<Item> items = DeferredRegister.create(Registries.ITEM, Constants.MOD_ID);
    private final DeferredRegister<BlockEntityType<?>> blockEntities = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Constants.MOD_ID);
    private final DeferredRegister<CreativeModeTab> tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);

    private final IEventBus modBus;

    public NeoForgeRegistrationHelper(IEventBus modBus) {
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
        blocks.register(modBus);
        items.register(modBus);
        blockEntities.register(modBus);
        tabs.register(modBus);
    }
}
