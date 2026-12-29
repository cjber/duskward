package dev.cjber.duskward.world;

import dev.cjber.duskward.block.DuskwardPortalBlock;
import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.registry.ModBlocks;
import java.util.function.IntBinaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Builds Duskward portals, the arrival platform and all dimension transfers. */
public final class DuskwardPortalHelper {
  private static final int MIN_WIDTH = 2;
  private static final int MAX_WIDTH = 4;
  private static final int MIN_HEIGHT = 3;
  private static final int MAX_HEIGHT = 5;
  private static final int SEARCH_RANGE = 512;
  private static final int SEARCH_STEP = 32;
  private static final int MAX_HEIGHT_SAMPLES = 1500;
  private static final int PLATFORM_CORNER = 3;

  private DuskwardPortalHelper() {}

  //? if <=1.20.1 {
  /*@FunctionalInterface
  public interface Transfer {
    Entity move(Entity entity, ServerLevel level, net.minecraft.world.level.portal.PortalInfo info);
  }

  private static Transfer transfer;

  public static void setTransfer(Transfer loaderTransfer) {
    transfer = loaderTransfer;
  }
  *///?}

  public static Entity teleport(Entity entity, ServerLevel level, Vec3 pos, float yaw, float pitch) {
    //? if <=1.20.1 {
    /*return transfer.move(entity, level,
        new net.minecraft.world.level.portal.PortalInfo(pos, Vec3.ZERO, yaw, pitch));
    *///?} else if >=1.21.11 {
    /*return entity.teleport(new net.minecraft.world.level.portal.TeleportTransition(
        level, pos, Vec3.ZERO, yaw, pitch, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING));
    *///?} else {
    return entity.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(
        level, pos, Vec3.ZERO, yaw, pitch, net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING));
    //?}
  }

  public static boolean tryLight(Level level, BlockPos clicked) {
    if (level.isClientSide() || !level.getBlockState(clicked).is(ModBlocks.DUSKSLATE)) {
      return false;
    }
    for (Direction.Axis axis : new Direction.Axis[] {Direction.Axis.X, Direction.Axis.Z}) {
      PortalFrame frame = findFrame(level, clicked, axis);
      if (frame == null) {
        continue;
      }
      fillPane(level, frame);
      level.playSound(
          null,
          clicked,
          SoundEvents.FLINTANDSTEEL_USE,
          SoundSource.BLOCKS,
          1.0F,
          level.getRandom().nextFloat() * 0.4F + 0.8F);
      return true;
    }
    return false;
  }

  /** Returns whether the block is Duskslate that is not part of a lit portal's frame. */
  public static boolean isUnlitFrame(Level level, BlockPos pos) {
    if (!isFrame(level, pos)) {
      return false;
    }
    for (BlockPos near : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
      BlockState state = level.getBlockState(near);
      if (!state.is(ModBlocks.DUSKWARD_PORTAL)) {
        continue;
      }
      boolean samePlane =
          state.getValue(DuskwardPortalBlock.AXIS) == Direction.Axis.X
              ? near.getZ() == pos.getZ()
              : near.getX() == pos.getX();
      if (samePlane) {
        return false;
      }
    }
    return true;
  }

  /** Returns the hint for a Duskslate frame that cannot light. */
  public static Component frameMessage() {
    return DuskwardMessages.frame(MIN_WIDTH, MAX_WIDTH, MIN_HEIGHT, MAX_HEIGHT);
  }

  private static void fillPane(Level level, PortalFrame frame) {
    BlockState portal =
        ModBlocks.DUSKWARD_PORTAL
            .defaultBlockState()
            .setValue(DuskwardPortalBlock.AXIS, frame.axis());
    for (int dx = 0; dx < frame.width(); dx++) {
      for (int dy = 0; dy < frame.height(); dy++) {
        // As in vanilla, no shape updates until the pane is full, or a gap would put it out.
        level.setBlock(frame.pos(dx, dy), portal, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
      }
    }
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
   * Builds the arrival platform once and returns its surface block: the top platform block on land
   * near the centre of the Duskward. An arrival already saved in the world state is kept where it
   * is.
   */
  public static BlockPos ensureArrival(MinecraftServer server) {
    ServerLevel level = server.getLevel(DuskwardDimension.LEVEL_KEY);
    if (level == null) {
      return null;
    }
    DuskwardState state = DuskwardState.get(server);
    BlockPos surface = state.getArrivalSurface();
    if (surface != null) {
      level.getChunkAt(surface);
      if (!arrivalIntact(level, surface)) {
        buildArrivalPlatform(level, surface, false);
      }
      return surface;
    }
    BlockPos column = findArrivalColumn(level, level.getChunkSource().randomState());
    level.getChunkAt(column);
    int y =
        level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column.getX(), column.getZ());
    surface = new BlockPos(column.getX(), y, column.getZ());
    state.setArrivalSurface(surface);
    buildArrivalPlatform(level, surface, true);
    return surface;
  }

  /**
   * Finds a dry arrival column, searching on a 32 block grid outward from 0,0, or from the nearest
   * point to it where the platform fits inside the world border. The centre and the four platform
   * corners must be dry, and at least half of the ring samples 12 to 22 blocks out must be dry so
   * waves have solid ground near the player. Skips columns whose platform would cross the world
   * border. Gives up after 1500 height samples to bound server thread time, falling back to where
   * the search started.
   */
  public static BlockPos findArrivalColumn(ServerLevel level, RandomState randomState) {
    ChunkGenerator generator = level.getChunkSource().getGenerator();
    int seaLevel = generator.getSeaLevel();
    WorldBorder border = level.getWorldBorder();
    int[] budget = {MAX_HEIGHT_SAMPLES};
    IntBinaryOperator height =
        (x, z) -> {
          if (budget[0] <= 0) {
            return Integer.MIN_VALUE;
          }
          budget[0]--;
          return generator.getFirstFreeHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, randomState);
        };
    int radius = SEARCH_RANGE / SEARCH_STEP;
    int originX = nearestInside(border.getMinX(), border.getMaxX());
    int originZ = nearestInside(border.getMinZ(), border.getMaxZ());
    for (BlockPos step :
        BlockPos.spiralAround(BlockPos.ZERO, radius, Direction.WEST, Direction.NORTH)) {
      if (budget[0] <= 0) {
        break;
      }
      int x = originX + step.getX() * SEARCH_STEP;
      int z = originZ + step.getZ() * SEARCH_STEP;
      if (platformInsideBorder(border, x, z) && isSuitable(height, seaLevel, x, z)) {
        return new BlockPos(x, 0, z);
      }
    }
    return new BlockPos(originX, 0, originZ);
  }

  /** The coordinate nearest 0 whose platform fits between two world border edges. */
  private static int nearestInside(double min, double max) {
    return Math.max(Mth.ceil(min) + PLATFORM_CORNER,
        Math.min(0, Mth.floor(max) - PLATFORM_CORNER - 1));
  }

  private static boolean platformInsideBorder(WorldBorder border, int x, int z) {
    return border.isWithinBounds(x - PLATFORM_CORNER, z - PLATFORM_CORNER)
        && border.isWithinBounds(x + PLATFORM_CORNER, z + PLATFORM_CORNER);
  }

  private static boolean isSuitable(IntBinaryOperator height, int seaLevel, int x, int z) {
    if (height.applyAsInt(x, z) < seaLevel) {
      return false;
    }
    for (int signX = -1; signX <= 1; signX += 2) {
      for (int signZ = -1; signZ <= 1; signZ += 2) {
        if (height.applyAsInt(x + signX * PLATFORM_CORNER, z + signZ * PLATFORM_CORNER)
            < seaLevel) {
          return false;
        }
      }
    }
    int dry = 0;
    int wet = 0;
    for (int r : new int[] {12, 22}) {
      for (int dx = -1; dx <= 1; dx++) {
        for (int dz = -1; dz <= 1; dz++) {
          if (dx == 0 && dz == 0) {
            continue;
          }
          if (height.applyAsInt(x + dx * r, z + dz * r) >= seaLevel) {
            dry++;
            if (dry == 8) {
              return true;
            }
          } else {
            wet++;
            if (wet > 8) {
              return false;
            }
          }
        }
      }
    }
    return false;
  }

  private static boolean arrivalIntact(ServerLevel level, BlockPos surface) {
    return level.getBlockState(surface).is(Blocks.OBSIDIAN)
        && level.getBlockState(surface.offset(0, 1, -2)).is(ModBlocks.DUSKWARD_PORTAL);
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
        Block floor = dz == -2 && dx >= -1 ? ModBlocks.DUSKSLATE : Blocks.OBSIDIAN;
        replace(level, surface.offset(dx, 0, dz), floor, !clear);
      }
    }
    PortalFrame frame =
        new PortalFrame(
            Direction.Axis.X, surface.getZ() - 2, surface.getX(), surface.getY() + 1, 2, 3);
    for (int dx = -1; dx <= frame.width(); dx++) {
      for (int dy = 0; dy <= frame.height(); dy++) {
        boolean pane = dx >= 0 && dx < frame.width() && dy < frame.height();
        replace(level, frame.pos(dx, dy), pane ? Blocks.AIR : ModBlocks.DUSKSLATE, !clear);
      }
    }
    fillPane(level, frame);
  }

  private static void replace(ServerLevel level, BlockPos pos, Block block, boolean drop) {
    if (level.getBlockState(pos).is(block)) {
      return;
    }
    if (drop) {
      level.destroyBlock(pos, true);
    }
    level.setBlockAndUpdate(pos, block.defaultBlockState());
  }

  /** Sends an entity between the Duskward and the dimension it came from. */
  public static void sendThroughPortal(
      Entity entity, ServerLevel currentLevel, DuskwardConfig config) {
    MinecraftServer server = currentLevel.getServer();
    DuskwardState state = DuskwardState.get(server);
    Vec3 source = entity.position();
    boolean leaving = DuskwardDimension.isDuskward(currentLevel);
    ServerLevel destination;
    BlockPos target;
    if (leaving) {
      DuskwardState.ReturnPoint point =
          entity instanceof ServerPlayer ? state.getReturnPoint(entity.getUUID()) : null;
      destination = point == null ? null : server.getLevel(point.dimension());
      if (destination == null) {
        destination = server.overworld();
        //? if >=1.21.11 {
        /*// The world spawn can be in any dimension. A position from another one means nothing here.
        var worldSpawn = destination.getRespawnData();
        BlockPos spawn = worldSpawn.dimension().equals(Level.OVERWORLD) ? worldSpawn.pos() : BlockPos.ZERO;
        *///?} else {
        BlockPos spawn = destination.getSharedSpawnPos();
        //?}
        destination.getChunkAt(spawn);
        target = destination.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn);
      } else {
        target = BlockPos.containing(point.x(), point.y(), point.z());
      }
    } else {
      destination = server.getLevel(DuskwardDimension.LEVEL_KEY);
      BlockPos surface = ensureArrival(server);
      if (destination == null || surface == null) {
        return;
      }
      target = surface.above();
    }

    Vec3 landing = findSafeLanding(destination, entity, target, leaving ? 1 : 0);
    if (landing == null) {
      entity.setPortalCooldown(config.portalCooldownTicks);
      if (entity instanceof ServerPlayer player) {
        DuskwardMessages.overlay(player, DuskwardMessages.blocked());
      }
      return;
    }
    Entity result = teleport(entity, destination, landing,
        leaving ? entity.getYRot() : 0.0F, leaving ? entity.getXRot() : 0.0F);
    if (result == null) {
      entity.setPortalCooldown(config.portalCooldownTicks);
      return;
    }
    result.setPortalCooldown(config.portalCooldownTicks);
    if (result instanceof ServerPlayer player) {
      if (leaving) {
        int lost = state.resetNights(player.getUUID());
        state.removeParticipant(player.getUUID());
        if (lost > 0) {
          player.sendSystemMessage(DuskwardMessages.left(lost));
        }
      } else {
        state.setReturnPoint(
            player.getUUID(), currentLevel.dimension(), source.x, source.y, source.z);
        DuskwardAdvancements.award(player, DuskwardAdvancements.ROOT);
        player.sendSystemMessage(Component.translatable("message.duskward.entered"));
      }
    }
    currentLevel.playSound(
        null,
        BlockPos.containing(source),
        SoundEvents.PORTAL_TRAVEL,
        SoundSource.PLAYERS,
        0.5F,
        1.0F);
  }

  private static Vec3 findSafeLanding(
      ServerLevel level, Entity entity, BlockPos target, int verticalReach) {
    // Land on the platform itself on entry. On return, also allow a step up or down.
    for (BlockPos pos : BlockPos.withinManhattan(target, 2, verticalReach, 2)) {
      if (level.isOutsideBuildHeight(pos.getY() - 1) || level.isOutsideBuildHeight(pos.getY() + 1)) {
        continue;
      }
      level.getChunkAt(pos);
      Vec3 landing = DismountHelper.findSafeDismountLocation(entity.getType(), level, pos, true);
      if (landing == null) {
        continue;
      }
      AABB bounds = entity.getDimensions(entity.getPose()).makeBoundingBox(landing);
      var border = level.getWorldBorder();
      if (bounds.minX < border.getMinX()
          || bounds.maxX > border.getMaxX()
          || bounds.minZ < border.getMinZ()
          || bounds.maxZ > border.getMaxZ()
          || level.containsAnyLiquid(bounds)
          || !level.noCollision(bounds)
          || intersectsHazard(level, entity, bounds)
          || playerAtLanding(level, bounds)
          || !level
              .getEntitiesOfClass(LivingEntity.class, bounds, LivingEntity::isAlive)
              .isEmpty()) {
        continue;
      }
      return landing;
    }
    return null;
  }

  private static boolean playerAtLanding(ServerLevel level, AABB bounds) {
    // A same-tick transfer can precede insertion into the destination chunk's entity index.
    for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
      if (player.level() == level && player.isAlive() && player.getBoundingBox().intersects(bounds)) {
        return true;
      }
    }
    return false;
  }

  private static boolean intersectsHazard(ServerLevel level, Entity entity, AABB bounds) {
    for (BlockPos pos :
        BlockPos.betweenClosed(
            BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ),
            BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ))) {
      BlockState state = level.getBlockState(pos);
      if (entity.getType().isBlockDangerous(state)
          || state.is(ModBlocks.DUSKWARD_PORTAL)
          || state.is(Blocks.NETHER_PORTAL)
          || state.is(Blocks.END_PORTAL)
          || state.is(Blocks.END_GATEWAY)) {
        return true;
      }
    }
    return false;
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
