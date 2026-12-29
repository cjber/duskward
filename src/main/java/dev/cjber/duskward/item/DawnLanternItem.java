package dev.cjber.duskward.item;

import dev.cjber.duskward.block.DawnLanternBlock;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Show the same charge that the block will restore on placement. */
public final class DawnLanternItem extends BlockItem {
  public DawnLanternItem(Block block, Properties properties) {
    super(block, properties);
  }

  @Override
  @SuppressWarnings("deprecation")
  //? if >=1.21.11 {
  /*public void appendHoverText(ItemStack stack, TooltipContext context,
      net.minecraft.world.item.component.TooltipDisplay display,
      java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
    super.appendHoverText(stack, context, display, tooltip, flag);
    tooltip.accept(DawnLanternBlock.chargeText(stack));
  }
  *///?} else if >=1.21 {
  public void appendHoverText(ItemStack stack, TooltipContext context,
      List<Component> tooltip, TooltipFlag flag) {
    super.appendHoverText(stack, context, tooltip, flag);
    tooltip.add(DawnLanternBlock.chargeText(stack));
  }
  //?} else {
  /*public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
    super.appendHoverText(stack, level, tooltip, flag);
    tooltip.add(DawnLanternBlock.chargeText(stack));
  }
  *///?}
}
