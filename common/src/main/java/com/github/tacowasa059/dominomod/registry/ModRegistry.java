package com.github.tacowasa059.dominomod.registry;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.DominoColors;
import com.github.tacowasa059.dominomod.block.DominoBlock;
import com.github.tacowasa059.dominomod.block.DominoBlockItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

/**
 * Central registration for every domino block, its item, the shared block entity type and the
 * creative tab. Loader entry points build an {@link IRegistrationHelper} and pass it here, so the
 * registration logic itself stays loader-independent.
 */
public final class ModRegistry {

    public static final String ICON_ID = "red_domino";

    /** Id of the shared block entity type; its client renderer is registered under the same id. */
    public static final String BLOCK_ENTITY_ID = "domino";

    private ModRegistry() {
    }

    public static void register(IRegistrationHelper helper) {
        for (String id : DominoColors.IDS) {
            // 1.21.2+ requires the registry id to be baked into the Properties before construction.
            ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, idOf(id));
            ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, idOf(id));
            Supplier<Block> block = helper.registerBlock(id, () -> new DominoBlock(dominoProperties().setId(blockKey)));
            ModContent.BLOCKS.put(id, block);
            // 1.21.2+ items default to an "item.<ns>.<path>" translation key; useBlockDescriptionPrefix()
            // makes the BlockItem use the block's "block.<ns>.<path>" key, which is what the lang file has.
            ModContent.ITEMS.put(id, helper.registerItem(id,
                    () -> new DominoBlockItem(block.get(),
                            new Item.Properties().useBlockDescriptionPrefix().setId(itemKey))));
        }

        ModContent.DOMINO_BLOCK_ENTITY = helper.registerBlockEntity(BLOCK_ENTITY_ID,
                () -> ModContent.BLOCKS.values().stream().map(Supplier::get).toArray(Block[]::new));

        ModContent.TAB = helper.registerCreativeTab("domino_mod", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("itemGroup.dominomod"))
                .icon(() -> new ItemStack(ModContent.ITEMS.get(ICON_ID).get()))
                .displayItems((parameters, output) -> {
                    for (String id : DominoColors.IDS) {
                        output.accept(ModContent.ITEMS.get(id).get());
                    }
                })
                .build());

        helper.commit();
    }

    private static Identifier idOf(String name) {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
    }

    private static BlockBehaviour.Properties dominoProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GRAY)
                .strength(1.0F)
                .sound(BlockSoundSets.STONE)
                .noOcclusion();
    }
}
