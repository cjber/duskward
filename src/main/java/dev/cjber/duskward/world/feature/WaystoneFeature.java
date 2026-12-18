package dev.cjber.duskward.world.feature;

import com.mojang.serialization.Codec;
import dev.cjber.duskward.block.DawnLanternBlock;
import dev.cjber.duskward.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A ruined Duskslate shrine that exists only in the Duskward: a paved square, broken corner pillars
 * and a lit Dawn Lantern on a stone block, a place to hold a night.
 */
public final class WaystoneFeature extends Feature<NoneFeatureConfiguration> {
  private static final int RADIUS = 2;
  private static final int LANTERN_CHARGE = 12;

  public WaystoneFeature(Codec<NoneFeatureConfiguration> codec) {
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
    for (int dx = -RADIUS; dx <= RADIUS; dx++) {
      for (int dz = -RADIUS; dz <= RADIUS; dz++) {
        BlockPos floor = origin.offset(dx, -1, dz);
        for (int depth = 0;
            depth < 3 && !level.getBlockState(floor.below(depth)).isAir();
            depth++) {
          level.setBlock(floor.below(depth), slate, 2);
        }
        for (int dy = 0; dy < 6; dy++) {
          level.setBlock(origin.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
        }
      }
    }
    for (int sx : new int[] {-RADIUS, RADIUS}) {
      for (int sz : new int[] {-RADIUS, RADIUS}) {
        int height = 1 + random.nextInt(4);
        for (int dy = 0; dy < height; dy++) {
          level.setBlock(origin.offset(sx, dy, sz), slate, 2);
        }
        if (random.nextBoolean()) {
          level.setBlock(
              origin.offset(sx, height, sz), ModBlocks.DUSKSLATE_SLAB.defaultBlockState(), 2);
        }
      }
    }
    level.setBlock(origin, slate, 2);
    level.setBlock(
        origin.above(),
        ModBlocks.DAWN_LANTERN
            .defaultBlockState()
            .setValue(DawnLanternBlock.CHARGE, LANTERN_CHARGE),
        2);
    return true;
  }
}
