package com.github.tacowasa059.dominomod.block;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import javax.annotation.Nullable;

import java.util.List;

/** Block item for dominoes that shows the controls in its tooltip. */
public class DominoBlockItem extends BlockItem {

    public DominoBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.dominomod.domino.tooltip.left").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.dominomod.domino.tooltip.right").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.dominomod.domino.tooltip.walk").withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
