package dev.cjber.duskward.block;

import dev.cjber.duskward.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
//? if >=1.21.11 {
/*import net.minecraft.world.level.block.VegetationBlock;
*///?} else {
import net.minecraft.world.level.block.BushBlock;
//?}
import net.minecraft.world.level.block.state.BlockState;

/** A glowing flower that grows on Gloam Turf, the surface of the Duskward. */
//? if >=1.21.11 {
/*public final class DuskbloomBlock extends VegetationBlock {
*///?} else {
public final class DuskbloomBlock extends BushBlock {
  //?}
  //? if >=1.21 && <26.1 {
  private static final com.mojang.serialization.MapCodec<DuskbloomBlock> CODEC =
      simpleCodec(DuskbloomBlock::new);

  @Override
  protected com.mojang.serialization.MapCodec<DuskbloomBlock> codec() {
    return CODEC;
  }
  //?}

  public DuskbloomBlock(Properties properties) {
    super(properties);
  }

  @Override
  public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
    // Forge also accepts vanilla soils through its general plant support check.
    return level.getBlockState(pos.below()).is(ModBlocks.GLOAM_TURF);
  }
}
