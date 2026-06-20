package com.github.tacowasa059.dominomod.registry;

import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

/**
 * Platform-agnostic registration facade. Each loader provides an implementation:
 * Forge wraps {@code DeferredRegister} (lazy, committed on the mod bus), Fabric registers
 * eagerly into the vanilla registries. The common {@link ModRegistry} drives both through
 * this interface so all registration logic lives in one place.
 */
public interface IRegistrationHelper {

    <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> block);

    <T extends Item> Supplier<T> registerItem(String name, Supplier<T> item);

    /**
     * Builds and registers the shared domino {@link BlockEntityType}. The actual
     * {@code BlockEntityType.Builder.of(...)} call lives in the loader implementation because the
     * vanilla {@code BlockEntitySupplier} interface is not accessible from the un-transformed common
     * (NeoForm) artifact; the loaders compile against access-widened Minecraft.
     *
     * @param blocks supplies every block the type is valid for (evaluated lazily, after registration).
     */
    Supplier<BlockEntityType<DominoBlockEntity>> registerBlockEntity(String name, Supplier<Block[]> blocks);

    Supplier<CreativeModeTab> registerCreativeTab(String name, Supplier<CreativeModeTab> tab);

    /** Commit any deferred registrations. No-op for loaders that register eagerly. */
    void commit();
}
