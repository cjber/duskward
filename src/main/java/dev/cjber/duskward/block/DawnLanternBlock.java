package dev.cjber.duskward.block;

import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.logic.Lantern;
import dev.cjber.duskward.registry.ModItems;
import dev.cjber.duskward.registry.ModParticles;
import dev.cjber.duskward.world.DuskwardTracker;
import dev.cjber.duskward.world.DuskwardMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A lantern that keeps the night out. While it holds a charge no Duskward mob spawns near it, and
 * the charge falls one step for every stretch of night it burns through.
 */
@SuppressWarnings("deprecation") // overriding these is how blocks define behaviour
public final class DawnLanternBlock extends Block {
  public static final IntegerProperty CHARGE =
      IntegerProperty.create("charge", 0, Lantern.MAX_CHARGE);
  private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);

  public DawnLanternBlock(Properties properties) {
    super(properties);
    registerDefaultState(stateDefinition.any().setValue(CHARGE, 0));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(CHARGE);
  }

  public static Component chargeText(ItemStack stack) {
    //? if <=1.20.1 {
    /*CompoundTag blockState = stack.getTagElement(BlockItem.BLOCK_STATE_TAG);
    Tag stored = blockState == null ? null : blockState.get(CHARGE.getName());
    int charge = stored == null ? 0 : CHARGE.getValue(stored.getAsString()).orElse(0);
    *///?} else {
    var properties = stack.get(net.minecraft.core.component.DataComponents.BLOCK_STATE);
    Integer stored = properties == null ? null : properties.get(CHARGE);
    int charge = stored == null ? 0 : stored;
    //?}
    return Component.translatable("tooltip.duskward.lantern_charge", charge, Lantern.MAX_CHARGE);
  }

  @Override
  public VoxelShape getShape(
      BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  @Override
  //? if <=1.20.1 {
  /*public InteractionResult use(
  *///?} else if >=1.21.11 {
  /*public InteractionResult useItemOn(
      ItemStack held,
  *///?} else {
  public net.minecraft.world.ItemInteractionResult useItemOn(
      ItemStack held,
  //?}
      BlockState state,
      Level level,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit) {
    //? if <=1.20.1 {
    /*ItemStack held = player.getItemInHand(hand);
    *///?}
    int charge = state.getValue(CHARGE);
    if (held.is(ModItems.DUSK_ESSENCE)) {
      if (charge < Lantern.MAX_CHARGE && !level.isClientSide()) {
        int added = DuskwardConfig.active().essenceCharge;
        setCharge(level, pos, state, Lantern.refuel(charge, added));
        if (!player.getAbilities().instabuild) {
          held.shrink(1);
        }
        level.playSound(
            null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 0.8F);
        //? if >=1.21 && <1.21.11 {
        return net.minecraft.world.ItemInteractionResult.CONSUME;
        //?} else {
        /*return InteractionResult.CONSUME;
        *///?}
      }
    }
    if (!level.isClientSide()) {
      DuskwardMessages.overlay(player, Component.translatable("message.duskward.lantern_charge", charge, Lantern.MAX_CHARGE));
    }
    //? if >=1.21 && <1.21.11 {
    return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide());
    //?} else {
    /*return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    *///?}
  }

  private static void setCharge(Level level, BlockPos pos, BlockState state, int charge) {
    level.setBlock(pos, state.setValue(CHARGE, charge), Block.UPDATE_ALL);
  }

  /** Any charged lantern burns, however it was placed. A tick already pending is not doubled. */
  @Override
  public void onPlace(
      BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
    if (!level.isClientSide() && state.getValue(CHARGE) > 0) {
      scheduleBurn(level, pos);
    }
  }

  @Override
  public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    int charge = state.getValue(CHARGE);
    if (charge == 0) {
      return;
    }
    // Generation queues an immediate tick. Only a shared burn boundary costs charge.
    int next =
        Lantern.drain(
            charge,
            DuskwardTracker.isEncounterNight(level),
            level.getGameTime(),
            DuskwardConfig.active().lanternTicksPerCharge);
    if (next != charge) {
      level.setBlock(pos, state.setValue(CHARGE, next), Block.UPDATE_ALL);
    }
    if (next > 0) {
      scheduleBurn(level, pos);
    }
  }

  private void scheduleBurn(Level level, BlockPos pos) {
    int period = DuskwardConfig.active().lanternTicksPerCharge;
    level.scheduleTick(pos, this, Lantern.ticksUntilBurn(level.getGameTime(), period));
  }

  @Override
  public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    if (state.getValue(CHARGE) > 0 && random.nextInt(6) == 0) {
      level.addParticle(
          ModParticles.DUSK_MOTE,
          pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4,
          pos.getY() + 0.9,
          pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4,
          0.0,
          0.02,
          0.0);
    }
  }

  /**
   * Whether a charged Dawn Lantern stands close enough to {@code pos} to keep mobs from spawning.
   */
  public static boolean isWarded(ServerLevel level, BlockPos pos, int radius) {
    BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
    for (int dx = -radius; dx <= radius; dx++) {
      for (int dz = -radius; dz <= radius; dz++) {
        for (int dy = -Lantern.WARD_HEIGHT; dy <= Lantern.WARD_HEIGHT; dy++) {
          cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
          if (!level.isLoaded(cursor)) {
            continue;
          }
          BlockState state = level.getBlockState(cursor);
          if (state.getBlock() instanceof DawnLanternBlock && state.getValue(CHARGE) > 0) {
            return true;
          }
        }
      }
    }
    return false;
  }
}
