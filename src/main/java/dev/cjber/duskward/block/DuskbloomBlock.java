package dev.cjber.duskward.block;

import dev.cjber.duskward.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;

/** A glowing flower that grows on Gloam Turf, the surface of the Duskward. */
public final class DuskbloomBlock extends BushBlock {
  public DuskbloomBlock(Properties properties) {
    super(properties);
  }

  @Override
  protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
    return state.is(ModBlocks.GLOAM_TURF) || state.is(BlockTags.DIRT);
  }
}
