package dev.cjber.duskward.world.feature;

//? if >=26.1 {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.chunk.ChunkGenerator;
*///?} else {
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
//?}
import dev.cjber.duskward.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;

/** A tall Duskslate spire with a wide foot, the skyline of the Duskward. */
//? if >=26.1 {
/*public final class SpireFeature implements Feature {
  private static final MapCodec<SpireFeature> CODEC = MapCodec.unit(SpireFeature::new);

  @Override
  public MapCodec<SpireFeature> codec() {
    return CODEC;
  }
*///?} else {
public final class SpireFeature extends Feature<NoneFeatureConfiguration> {
  //?}
  //? if >=26.1 {
  /*@Override
  public boolean place(
      WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
  *///?} else {
  public SpireFeature(Codec<NoneFeatureConfiguration> codec) {
    super(codec);
  }

  @Override
  public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
    WorldGenLevel level = context.level();
    BlockPos origin = context.origin();
    RandomSource random = context.random();
    //?}
    if (level.getBlockState(origin.below()).getBlock() != ModBlocks.GLOAM_TURF) {
      return false;
    }
    BlockState slate = ModBlocks.DUSKSLATE.defaultBlockState();
    int height = 7 + random.nextInt(9);
    int foot = height / 3;
    for (int dy = -2; dy < height; dy++) {
      for (int dx = -1; dx <= 1; dx++) {
        for (int dz = -1; dz <= 1; dz++) {
          boolean column = dx == 0 && dz == 0;
          boolean corner = dx != 0 && dz != 0;
          if (column || (dy < foot && !(corner && random.nextInt(3) == 0))) {
            level.setBlock(origin.offset(dx, dy, dz), slate, 2);
          }
        }
      }
    }
    BlockPos crown = origin.above(height);
    level.setBlock(crown, Blocks.AMETHYST_BLOCK.defaultBlockState(), 2);
    level.setBlock(crown.above(), Blocks.AMETHYST_CLUSTER.defaultBlockState(), 2);
    for (Direction side : Direction.Plane.HORIZONTAL) {
      BlockPos arm = crown.below().relative(side);
      level.setBlock(arm, slate, 2);
      level.setBlock(arm.above(), ModBlocks.DUSKSLATE_SLAB.defaultBlockState(), 2);
    }
    return true;
  }
}
