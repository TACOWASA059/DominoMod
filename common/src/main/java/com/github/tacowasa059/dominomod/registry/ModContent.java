package com.github.tacowasa059.dominomod.registry;

import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Holds the registered objects as lazy suppliers so both common and loader code can reach them.
 * Populated by {@link ModRegistry#register}.
 */
public final class ModContent {

    private ModContent() {
    }

    /** Domino blocks keyed by id (e.g. "aliceblue_domino"), in registration order. */
    public static final Map<String, Supplier<Block>> BLOCKS = new LinkedHashMap<>();

    /** Domino block items keyed by the same id. */
    public static final Map<String, Supplier<Item>> ITEMS = new LinkedHashMap<>();

    public static Supplier<BlockEntityType<DominoBlockEntity>> DOMINO_BLOCK_ENTITY;

    public static Supplier<CreativeModeTab> TAB;
}
