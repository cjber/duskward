package dev.cjber.nightward.block;

import dev.cjber.nightward.world.NightwardTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public final class NightwardPortalBlock extends Block {
  public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

  public NightwardPortalBlock(Properties properties) {
    super(properties);
    registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(AXIS);
  }

  @Override
  @SuppressWarnings("deprecation")
  public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
    if (!level.isClientSide && !entity.isPassenger() && entity.canChangeDimensions()) {
      NightwardTracker.portalInside(level, pos, entity);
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
