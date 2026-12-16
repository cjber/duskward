package dev.cjber.nightward.world;

import dev.cjber.nightward.block.NightwardPortalBlock;
import dev.cjber.nightward.config.NightwardConfig;
import dev.cjber.nightward.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.dimension.v1.FabricDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;

/** Builds Nightward portals, the arrival platform and all dimension transfers. */
public final class NightwardPortalHelper {
  private static final int MIN_WIDTH = 2;
  private static final int MAX_WIDTH = 4;
  private static final int MIN_HEIGHT = 3;
  private static final int MAX_HEIGHT = 5;

  private NightwardPortalHelper() {}

  public static boolean tryLight(Level level, BlockPos clicked) {
    if (level.isClientSide || !level.getBlockState(clicked).is(ModBlocks.DUSKSLATE)) {
      return false;
    }
    for (Direction.Axis axis : new Direction.Axis[] {Direction.Axis.X, Direction.Axis.Z}) {
      PortalFrame frame = findFrame(level, clicked, axis);
      if (frame == null) {
        continue;
      }
      BlockState portal =
          ModBlocks.NIGHTWARD_PORTAL.defaultBlockState().setValue(NightwardPortalBlock.AXIS, axis);
      for (int dx = 0; dx < frame.width(); dx++) {
        for (int dy = 0; dy < frame.height(); dy++) {
          level.setBlockAndUpdate(frame.pos(dx, dy), portal);
        }
      }
      level.playSound(
          null,
          clicked,
          SoundEvents.FLINTANDSTEEL_USE,
          SoundSource.BLOCKS,
          1.0F,
          level.random.nextFloat() * 0.4F + 0.8F);
      return true;
    }
    return false;
  }

  private static PortalFrame findFrame(Level level, BlockPos clicked, Direction.Axis axis) {
    int clickedHorizontal = axis == Direction.Axis.X ? clicked.getX() : clicked.getZ();
    int clickedY = clicked.getY();
    int fixed = axis == Direction.Axis.X ? clicked.getZ() : clicked.getX();
    for (int width = MIN_WIDTH; width <= MAX_WIDTH; width++) {
      for (int height = MIN_HEIGHT; height <= MAX_HEIGHT; height++) {
        for (int minY = clickedY - height; minY <= clickedY + 1; minY++) {
          for (int minH = clickedHorizontal - width; minH <= clickedHorizontal + 1; minH++) {
            PortalFrame frame = new PortalFrame(axis, fixed, minH, minY, width, height);
            if (clickedOnBorder(frame, clickedHorizontal, clickedY) && frameValid(level, frame)) {
              return frame;
            }
          }
        }
      }
    }
    return null;
  }

  private static boolean clickedOnBorder(PortalFrame frame, int horizontal, int y) {
    boolean inHorizontal =
        horizontal >= frame.minHorizontal() - 1
            && horizontal <= frame.minHorizontal() + frame.width();
    boolean inY = y >= frame.minY() - 1 && y <= frame.minY() + frame.height();
    if (!inHorizontal || !inY) {
      return false;
    }
    boolean interior =
        horizontal >= frame.minHorizontal()
            && horizontal < frame.minHorizontal() + frame.width()
            && y >= frame.minY()
            && y < frame.minY() + frame.height();
    return !interior;
  }

  private static boolean frameValid(Level level, PortalFrame frame) {
    for (int dx = -1; dx <= frame.width(); dx++) {
      if (!isFrame(level, frame.borderPos(dx, -1))
          || !isFrame(level, frame.borderPos(dx, frame.height()))) {
        return false;
      }
    }
    for (int dy = 0; dy < frame.height(); dy++) {
      if (!isFrame(level, frame.borderPos(-1, dy))
          || !isFrame(level, frame.borderPos(frame.width(), dy))) {
        return false;
      }
    }
    for (int dx = 0; dx < frame.width(); dx++) {
      for (int dy = 0; dy < frame.height(); dy++) {
        BlockState state = level.getBlockState(frame.pos(dx, dy));
        if (!state.isAir() && !state.canBeReplaced()) {
          return false;
        }
      }
    }
    return true;
  }

  private static boolean isFrame(Level level, BlockPos pos) {
    return level.getBlockState(pos).is(ModBlocks.DUSKSLATE);
  }

  /**
   * Builds the arrival platform once and returns its surface block: the top platform block at 0,0.
   */
  public static BlockPos ensureArrival(MinecraftServer server) {
    ServerLevel level = server.getLevel(NightwardDimension.LEVEL_KEY);
    if (level == null) {
      return null;
    }
    NightwardState state = NightwardState.get(server);
    BlockPos surface = state.getArrivalSurface();
    if (surface != null) {
      level.getChunkAt(surface);
      if (!arrivalIntact(level, surface)) {
        buildArrivalPlatform(level, surface, false);
      }
      return surface;
    }
    level.getChunkAt(BlockPos.ZERO);
    int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0);
    surface = new BlockPos(0, y, 0);
    state.setArrivalSurface(surface);
    buildArrivalPlatform(level, surface, true);
    return surface;
  }

  private static boolean arrivalIntact(ServerLevel level, BlockPos surface) {
    return level.getBlockState(surface).is(Blocks.OBSIDIAN)
        && level.getBlockState(surface.offset(0, 1, -2)).is(ModBlocks.NIGHTWARD_PORTAL);
  }

  private static void buildArrivalPlatform(ServerLevel level, BlockPos surface, boolean clear) {
    level.getChunkAt(surface);
    if (clear) {
      for (int dx = -3; dx <= 3; dx++) {
        for (int dy = 1; dy <= 7; dy++) {
          for (int dz = -3; dz <= 3; dz++) {
            BlockPos pos = surface.offset(dx, dy, dz);
            if (!level.getBlockState(pos).isAir()) {
              level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
          }
        }
      }
    }
    for (int dx = -2; dx <= 2; dx++) {
      for (int dz = -2; dz <= 2; dz++) {
        level.setBlockAndUpdate(surface.offset(dx, 0, dz), Blocks.OBSIDIAN.defaultBlockState());
      }
    }
    for (int dx = -1; dx <= 2; dx++) {
      level.setBlockAndUpdate(surface.offset(dx, 0, -2), ModBlocks.DUSKSLATE.defaultBlockState());
      level.setBlockAndUpdate(surface.offset(dx, 4, -2), ModBlocks.DUSKSLATE.defaultBlockState());
    }
    for (int dy = 1; dy <= 3; dy++) {
      level.setBlockAndUpdate(surface.offset(-1, dy, -2), ModBlocks.DUSKSLATE.defaultBlockState());
      level.setBlockAndUpdate(surface.offset(2, dy, -2), ModBlocks.DUSKSLATE.defaultBlockState());
    }
    BlockState portal =
        ModBlocks.NIGHTWARD_PORTAL
            .defaultBlockState()
            .setValue(NightwardPortalBlock.AXIS, Direction.Axis.X);
    for (int dx = 0; dx <= 1; dx++) {
      for (int dy = 1; dy <= 3; dy++) {
        level.setBlockAndUpdate(surface.offset(dx, dy, -2), portal);
      }
    }
  }

  /** Sends an entity between the Nightward and the dimension it came from. */
  public static void sendThroughPortal(
      Entity entity, ServerLevel currentLevel, NightwardConfig config) {
    MinecraftServer server = currentLevel.getServer();
    NightwardState state = NightwardState.get(server);
    BlockPos sourcePos = entity.blockPosition();
    if (NightwardDimension.isNightward(currentLevel)) {
      ServerLevel destination = server.overworld();
      Vec3 target = defaultOverworldSpawn(server);
      if (entity instanceof ServerPlayer player) {
        NightwardState.ReturnPoint point = state.getReturnPoint(player.getUUID());
        if (point != null) {
          ServerLevel pointLevel = server.getLevel(point.dimension());
          if (pointLevel != null) {
            destination = pointLevel;
            target = new Vec3(point.x(), point.y(), point.z());
          }
        }
        int lost = state.resetNights(player.getUUID());
        state.removeParticipant(player.getUUID());
        if (lost > 0) {
          player.sendSystemMessage(
              Component.literal(
                  "You left the Nightward. Your streak of " + lost + " nights is over."));
        }
      }
      Vec3 safe = safeArrivalPos(destination, target);
      transfer(entity, destination, safe, entity.getYRot(), entity.getXRot(), config);
    } else {
      ServerLevel nightward = server.getLevel(NightwardDimension.LEVEL_KEY);
      if (nightward == null) {
        return;
      }
      BlockPos surface = ensureArrival(server);
      if (surface == null) {
        return;
      }
      if (entity instanceof ServerPlayer player) {
        state.setReturnPoint(
            player.getUUID(),
            currentLevel.dimension(),
            player.getX(),
            player.getY(),
            player.getZ());
      }
      Vec3 target = new Vec3(surface.getX() + 0.5, surface.getY() + 1.0, surface.getZ() + 0.5);
      transfer(entity, nightward, target, 0.0F, 0.0F, config);
      if (entity instanceof ServerPlayer player) {
        player.sendSystemMessage(
            Component.literal("Welcome to the Nightward. Survive the night to raise your streak."));
      }
    }
    currentLevel.playSound(
        null, sourcePos, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.5F, 1.0F);
  }

  private static void transfer(
      Entity entity,
      ServerLevel destination,
      Vec3 pos,
      float yaw,
      float pitch,
      NightwardConfig config) {
    Entity result =
        FabricDimensions.teleport(entity, destination, new PortalInfo(pos, Vec3.ZERO, yaw, pitch));
    if (result != null) {
      result.setPortalCooldown(config.portalCooldownTicks);
    }
  }

  private static Vec3 defaultOverworldSpawn(MinecraftServer server) {
    ServerLevel overworld = server.overworld();
    BlockPos spawn = overworld.getSharedSpawnPos();
    int y = spawn.getY();
    if (overworld.isLoaded(spawn)) {
      y =
          overworld.getHeight(
              Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ());
    }
    return new Vec3(spawn.getX() + 0.5, y, spawn.getZ() + 0.5);
  }

  private static Vec3 safeArrivalPos(ServerLevel level, Vec3 wanted) {
    BlockPos base = BlockPos.containing(wanted);
    if (isSafeStanding(level, base)) {
      return wanted;
    }
    List<BlockPos> candidates = new ArrayList<>();
    candidates.add(base.above());
    candidates.add(base.offset(1, 0, 0));
    candidates.add(base.offset(-1, 0, 0));
    candidates.add(base.offset(0, 0, 1));
    candidates.add(base.offset(0, 0, -1));
    candidates.add(base.offset(0, 1, 1));
    candidates.add(base.offset(0, 1, -1));
    candidates.add(base.offset(1, 0, 1));
    candidates.add(base.offset(-1, 0, -1));
    for (BlockPos pos : candidates) {
      if (isSafeStanding(level, pos)) {
        return new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
      }
    }
    return wanted;
  }

  private static boolean isSafeStanding(ServerLevel level, BlockPos pos) {
    level.getChunkAt(pos);
    BlockState feet = level.getBlockState(pos);
    BlockState head = level.getBlockState(pos.above());
    return !feet.is(ModBlocks.NIGHTWARD_PORTAL)
        && feet.getCollisionShape(level, pos).isEmpty()
        && head.getCollisionShape(level, pos.above()).isEmpty();
  }

  private record PortalFrame(
      Direction.Axis axis, int fixed, int minHorizontal, int minY, int width, int height) {
    BlockPos pos(int dx, int dy) {
      int horizontal = minHorizontal + dx;
      int y = minY + dy;
      return axis == Direction.Axis.X
          ? new BlockPos(horizontal, y, fixed)
          : new BlockPos(fixed, y, horizontal);
    }

    BlockPos borderPos(int dx, int dy) {
      return pos(dx, dy);
    }
  }
}
