package dev.cjber.duskward.block;

import dev.cjber.duskward.registry.ModBlocks;
import dev.cjber.duskward.world.DuskwardTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class DuskwardPortalBlock extends Block {
  public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

  private static final VoxelShape X_PANE = Block.box(0, 0, 7, 16, 16, 9);
  private static final VoxelShape Z_PANE = Block.box(7, 0, 0, 9, 16, 16);

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(
      BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return state.getValue(AXIS) == Direction.Axis.X ? X_PANE : Z_PANE;
  }

  public DuskwardPortalBlock(Properties properties) {
    super(properties);
    registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(AXIS);
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState updateShape(
      BlockState state,
      //? if >=1.21.11 {
      /*net.minecraft.world.level.LevelReader level,
      net.minecraft.world.level.ScheduledTickAccess ticks,
      BlockPos pos,
      Direction direction,
      BlockPos neighborPos,
      BlockState neighborState,
      RandomSource random) {
      *///?} else {
      Direction direction,
      BlockState neighborState,
      LevelAccessor level,
      BlockPos pos,
      BlockPos neighborPos) {
    //?}
    Direction.Axis axis = state.getValue(AXIS);
    Direction.Axis changed = direction.getAxis();
    if ((changed.isVertical() || changed == axis)
        && !neighborState.is(ModBlocks.DUSKSLATE)
        && !(neighborState.is(ModBlocks.DUSKWARD_PORTAL) && neighborState.getValue(AXIS) == axis)) {
      return Blocks.AIR.defaultBlockState();
    }
    //? if >=1.21.11 {
    /*return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    *///?} else {
    return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    //?}
  }

  @Override
  @SuppressWarnings("deprecation")
  //? if >=1.21.11 {
  /*public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
      net.minecraft.world.entity.InsideBlockEffectApplier effects, boolean moving) {
  *///?} else {
  public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
    //?}
    //? if <=1.20.1 {
    /*boolean allowed = entity.canChangeDimensions();
    *///?} else {
    boolean allowed = entity.canUsePortal(false);
    //?}
    if (!level.isClientSide() && !entity.isPassenger() && allowed) {
      DuskwardTracker.portalInside(level, entity);
    }
  }

  @Override
  public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    double x = pos.getX() + random.nextDouble();
    double y = pos.getY() + random.nextDouble();
    double z = pos.getZ() + random.nextDouble();
    double dx = (random.nextDouble() - 0.5) * 0.5;
    double dy = (random.nextDouble() - 0.5) * 0.5;
    double dz = (random.nextDouble() - 0.5) * 0.5;
    level.addParticle(ParticleTypes.PORTAL, x, y, z, dx, dy, dz);
    if (random.nextInt(80) == 0) {
      level.addParticle(ParticleTypes.REVERSE_PORTAL, x, y, z, 0.0, 0.05, 0.0);
    }
  }
}
