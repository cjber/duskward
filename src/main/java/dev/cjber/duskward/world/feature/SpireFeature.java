package dev.cjber.duskward.world.feature;

import com.mojang.serialization.Codec;
import dev.cjber.duskward.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A tall Duskslate spire with a wide foot, the skyline of the Duskward. */
public final class SpireFeature extends Feature<NoneFeatureConfiguration> {
  public SpireFeature(Codec<NoneFeatureConfiguration> codec) {
    super(codec);
  }

  @Override
  public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
    WorldGenLevel level = context.level();
    BlockPos origin = context.origin();
    RandomSource random = context.random();
    if (!level.getBlockState(origin.below()).is(ModBlocks.GLOAM_TURF)) {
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
    level.setBlock(origin.above(height), ModBlocks.DUSKSLATE_SLAB.defaultBlockState(), 2);
    return true;
  }
}
