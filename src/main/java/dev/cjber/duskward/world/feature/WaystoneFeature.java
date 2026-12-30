package dev.cjber.duskward.world.feature;

//? if >=26.1 {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.chunk.ChunkGenerator;
*///?} else {
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
//?}
import dev.cjber.duskward.block.DawnLanternBlock;
import dev.cjber.duskward.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * A ruined Duskslate shrine that exists only in the Duskward: a paved square, broken corner pillars
 * and a lit Dawn Lantern on a stone block, a place to hold a night.
 */
//? if >=26.1 {
/*public final class WaystoneFeature implements Feature {
  private static final MapCodec<WaystoneFeature> CODEC = MapCodec.unit(WaystoneFeature::new);

  @Override
  public MapCodec<WaystoneFeature> codec() {
    return CODEC;
  }
*///?} else {
public final class WaystoneFeature extends Feature<NoneFeatureConfiguration> {
  //?}
  private static final int RADIUS = 2;
  private static final int LANTERN_CHARGE = 12;
  private static final int MAX_FOUNDATION = 6;

  //? if >=26.1 {
  /*@Override
  public boolean place(
      WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
  *///?} else {
  public WaystoneFeature(Codec<NoneFeatureConfiguration> codec) {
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
    // Check every column before clearing a site, so steep slopes stay untouched.
    BlockPos floor = origin.below();
    BlockPos min = floor.offset(-RADIUS, 0, -RADIUS);
    BlockPos max = floor.offset(RADIUS, 0, RADIUS);
    for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
      if (foundationDepth(level, pos) < 0) {
        return false;
      }
    }
    BlockState slate = ModBlocks.DUSKSLATE.defaultBlockState();
    for (int dx = -RADIUS; dx <= RADIUS; dx++) {
      for (int dz = -RADIUS; dz <= RADIUS; dz++) {
        BlockPos pos = floor.offset(dx, 0, dz);
        int depth = foundationDepth(level, pos);
        for (int dy = 0; dy <= depth; dy++) {
          level.setBlock(pos.below(dy), slate, 2);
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
    BlockPos lantern = origin.above();
    level.setBlock(
        lantern,
        ModBlocks.DAWN_LANTERN
            .defaultBlockState()
            .setValue(DawnLanternBlock.CHARGE, LANTERN_CHARGE),
        2);
    // Chunk generation bypasses the normal block placement callback.
    level.scheduleTick(lantern, ModBlocks.DAWN_LANTERN, 0);
    return true;
  }

  private static int foundationDepth(WorldGenLevel level, BlockPos floor) {
    for (int depth = 1; depth <= MAX_FOUNDATION; depth++) {
      BlockPos pos = floor.below(depth);
      BlockState state = level.getBlockState(pos);
      if (state.isFaceSturdy(level, pos, Direction.UP)) {
        return depth - 1;
      }
      if (!state.canBeReplaced()) {
        break;
      }
    }
    return -1;
  }
}
