package dev.cjber.duskward.client;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.block.DuskwardPortalBlock;
import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.logic.Escalation.MobKind;
import dev.cjber.duskward.registry.ModBlocks;
import dev.cjber.duskward.registry.ModItems;
import dev.cjber.duskward.world.DuskwardDimension;
import dev.cjber.duskward.world.DuskwardPortalHelper;
import dev.cjber.duskward.world.DuskwardSpawner;
import dev.cjber.duskward.world.DuskwardState;
import dev.cjber.duskward.world.DuskwardTracker;
import java.util.Locale;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;

/**
 * Captures the screenshots in docs/screenshots from a fresh fixed-seed world when
 * DUSKWARD_SCREENSHOT is set. Development aid only; it stays inactive otherwise.
 */
public final class DuskwardScreenshotMode {
  private static final String WORLD_NAME = "duskward-capture";
  private static final long SEED = 20261217L;
  private static final int STATE_TIMEOUT = 2400;
  private static final int WARMUP_TICKS = 80;
  private static final String[] SHOTS = {
    "duskward-portal",
    "duskward-duskslate",
    "duskward-night",
    "duskward-escalation",
    "duskward-dawn"
  };

  private static boolean enabled;
  private static int state;
  private static int ticks;
  private static int shotIndex;
  private static int stage;
  private static int groundY;
  private static BlockPos surface;

  private DuskwardScreenshotMode() {}

  public static void init() {
    enabled = System.getenv("DUSKWARD_SCREENSHOT") != null;
    if (enabled) {
      ClientTickEvents.END_CLIENT_TICK.register(DuskwardScreenshotMode::tick);
    }
  }

  private static void tick(Minecraft client) {
    if (!enabled || state == -1) {
      return;
    }
    ticks++;
    if (ticks > STATE_TIMEOUT) {
      fail(client, "Timed out in capture state " + state + " shot " + shotIndex);
      return;
    }
    switch (state) {
      case 0 -> {
        if (ticks == 30) {
          client.getWindow().setWindowed(1280, 720);
        }
        if (ticks > 60
            && client.screen != null
            && client.getOverlay() == null
            && client.level == null) {
          try {
            client
                .createWorldOpenFlows()
                .createFreshLevel(
                    WORLD_NAME,
                    new LevelSettings(
                        WORLD_NAME,
                        GameType.SURVIVAL,
                        false,
                        Difficulty.NORMAL,
                        true,
                        new GameRules(),
                        WorldDataConfiguration.DEFAULT),
                    new WorldOptions(SEED, true, false),
                    DuskwardScreenshotMode::flatDimensions);
          } catch (RuntimeException exception) {
            Duskward.LOGGER.error("Capture world could not be created", exception);
            fail(client, "Could not create the capture world");
            return;
          }
          state = 1;
          ticks = 0;
        }
      }
      case 1 -> {
        if (client.player != null
            && client.level != null
            && client.getSingleplayerServer() != null
            && ticks > 20) {
          client.options.tutorialStep = TutorialSteps.NONE;
          client.getTutorial().setStep(TutorialSteps.NONE);
          client.options.hideGui = false;
          shotIndex = 0;
          stage = 0;
          state = 2;
          ticks = 0;
        }
      }
      case 2 -> tickShots(client);
      case 3 -> {
        if (ticks > 20) {
          Duskward.LOGGER.info("Screenshots captured");
          state = -1;
          client.stop();
        }
      }
      default -> {}
    }
  }

  private static void tickShots(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    if (server == null || client.player == null) {
      return;
    }
    if (shotIndex >= SHOTS.length) {
      state = 3;
      ticks = 0;
      return;
    }
    if (stage == 0) {
      if (ticks >= 12) {
        client.gui.getChat().clearMessages(true);
        client.getToasts().clear();
        int current = shotIndex;
        try {
          server.execute(() -> setUpShot(server, current));
        } catch (RuntimeException exception) {
          Duskward.LOGGER.error("Capture setup failed for {}", SHOTS[current], exception);
          fail(client, "Setup failed for " + SHOTS[current]);
          return;
        }
        stage = 1;
        ticks = 0;
      }
    } else if (stage == 1) {
      if (shotIndex != 4) {
        client.getToasts().clear();
      }
      int waitTicks = shotIndex == 4 ? 85 : WARMUP_TICKS;
      if (ticks >= waitTicks) {
        Screenshot.grab(
            client.gameDirectory,
            SHOTS[shotIndex] + ".png",
            client.getMainRenderTarget(),
            message -> {});
        stage = 2;
        ticks = 0;
      }
    } else if (stage == 2 && ticks >= 12) {
      shotIndex++;
      stage = 0;
      ticks = 0;
    }
  }

  private static WorldDimensions flatDimensions(RegistryAccess registryAccess) {
    return registryAccess
        .registryOrThrow(Registries.WORLD_PRESET)
        .getOrThrow(WorldPresets.FLAT)
        .createWorldDimensions();
  }

  private static void setUpShot(IntegratedServer server, int shot) {
    ServerPlayer player = server.getPlayerList().getPlayers().get(0);
    ServerLevel overworld = server.overworld();
    ServerLevel duskward = server.getLevel(DuskwardDimension.LEVEL_KEY);
    if (duskward == null) {
      Duskward.LOGGER.error("Duskward dimension is missing during capture");
      return;
    }
    switch (shot) {
      case 0 -> {
        prepareOverworldScene(overworld, player);
        frameOverworldPortal(overworld, player);
      }
      case 1 -> {
        prepareDuskslateShowcase(overworld);
        frameDuskslateShowcase(overworld, player);
      }
      case 2 -> {
        prepareDuskwardScene(server, duskward, player);
        frameDuskwardPortal(duskward, player, 10.5);
        triggerNight(server, duskward, player, 4);
        spawnNightFiveMobs(duskward, surface);
      }
      case 3 -> {
        frameDuskwardPortal(duskward, player, 9.5);
        triggerNight(server, duskward, player, 10);
        spawnNightElevenMobs(duskward, surface);
      }
      case 4 -> {
        prepareDawn(server, duskward, player);
        frameDuskwardPortal(duskward, player, 10.5);
      }
      default -> {}
    }
  }

  private static void prepareOverworldScene(ServerLevel level, ServerPlayer player) {
    groundY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0) - 1;
    int g = groundY;
    command(level, "gamerule doDaylightCycle false");
    command(level, "gamerule doWeatherCycle false");
    command(level, "gamerule doMobSpawning false");
    command(level, "gamerule announceAdvancements false");
    command(level, "difficulty normal");
    command(level, "weather clear");
    command(level, "time set 6000");
    command(level, String.format(Locale.ROOT, "fill -9 %d -7 9 %d 12 minecraft:grass_block", g, g));
    command(
        level, String.format(Locale.ROOT, "fill -9 %d -7 9 %d 12 minecraft:air", g + 1, g + 10));
    buildPortalFrame(level, 0, g, 0);
    // Pillars and walls flank the portal frame.
    for (int y = g + 1; y <= g + 4; y++) {
      set(level, -4, y, 0, ModBlocks.DUSKSLATE.defaultBlockState());
      set(level, 4, y, 0, ModBlocks.DUSKSLATE.defaultBlockState());
    }
    command(level, String.format(Locale.ROOT, "setblock -3 %d 0 duskward:duskslate_wall", g + 1));
    command(level, String.format(Locale.ROOT, "setblock 3 %d 0 duskward:duskslate_wall", g + 1));
    command(
        level,
        String.format(
            Locale.ROOT, "setblock -4 %d 1 duskward:duskslate_stairs[facing=north]", g + 1));
    command(
        level,
        String.format(
            Locale.ROOT, "setblock 4 %d 1 duskward:duskslate_stairs[facing=north]", g + 1));
    command(level, String.format(Locale.ROOT, "setblock -4 %d 0 minecraft:lantern", g + 5));
    command(level, String.format(Locale.ROOT, "setblock 4 %d 0 minecraft:lantern", g + 5));
    // Slab path inlaid into the grass in front of the portal.
    for (int dx = -1; dx <= 1; dx++) {
      for (int dz = 1; dz <= 5; dz++) {
        command(
            level,
            String.format(
                Locale.ROOT, "setblock %d %d %d duskward:duskslate_slab[type=bottom]", dx, g, dz));
      }
    }
    command(level, "clear @a");
    command(level, "kill @e[type=!player]");
    giveHotbar(player);
    if (!DuskwardPortalHelper.tryLight(level, new BlockPos(-2, g, 0))) {
      Duskward.LOGGER.warn("Capture portal frame did not light");
    }
  }

  private static void buildPortalFrame(ServerLevel level, int cx, int gy, int cz) {
    // Frame interior is 3 wide and 4 high, with the bottom edge at gy.
    for (int dx = -2; dx <= 2; dx++) {
      set(level, cx + dx, gy, cz, ModBlocks.DUSKSLATE.defaultBlockState());
      set(level, cx + dx, gy + 5, cz, ModBlocks.DUSKSLATE.defaultBlockState());
    }
    for (int dy = 1; dy <= 4; dy++) {
      set(level, cx - 2, gy + dy, cz, ModBlocks.DUSKSLATE.defaultBlockState());
      set(level, cx + 2, gy + dy, cz, ModBlocks.DUSKSLATE.defaultBlockState());
    }
  }

  private static void frameOverworldPortal(ServerLevel level, ServerPlayer player) {
    double x = 0.5;
    double y = groundY + 1.0;
    double z = 10.5;
    float[] angles = look(x, y + 1.62, z, 0.5, groundY + 2.8, -1.0);
    player.teleportTo(level, x, y, z, angles[0], angles[1]);
  }

  private static void prepareDuskslateShowcase(ServerLevel level) {
    int cx = 18;
    int cz = 8;
    int g = groundY;
    command(
        level,
        String.format(
            Locale.ROOT,
            "fill %d %d %d %d %d %d minecraft:air",
            cx - 6,
            g + 1,
            cz - 5,
            cx + 6,
            g + 9,
            cz + 10));
    command(
        level,
        String.format(
            Locale.ROOT,
            "fill %d %d %d %d %d %d minecraft:grass_block",
            cx - 6,
            g,
            cz - 5,
            cx + 6,
            g,
            cz + 10));
    // A 5x5 Duskslate plinth with wall, pillar and slab details.
    command(
        level,
        String.format(
            Locale.ROOT,
            "fill %d %d %d %d %d %d duskward:duskslate",
            cx - 2,
            g + 1,
            cz - 2,
            cx + 2,
            g + 1,
            cz + 2));
    for (int px : new int[] {cx - 2, cx + 2}) {
      for (int pz : new int[] {cz - 2, cz + 2}) {
        set(level, px, g + 2, pz, ModBlocks.DUSKSLATE.defaultBlockState());
        set(level, px, g + 3, pz, ModBlocks.DUSKSLATE.defaultBlockState());
        command(
            level,
            String.format(
                Locale.ROOT,
                "setblock %d %d %d duskward:duskslate_slab[type=bottom]",
                px,
                g + 4,
                pz));
      }
    }
    for (int dx = -1; dx <= 1; dx++) {
      command(
          level,
          String.format(
              Locale.ROOT, "setblock %d %d %d duskward:duskslate_wall", cx + dx, g + 2, cz - 2));
      command(
          level,
          String.format(
              Locale.ROOT, "setblock %d %d %d duskward:duskslate_wall", cx + dx, g + 2, cz + 2));
      command(
          level,
          String.format(
              Locale.ROOT, "setblock %d %d %d duskward:duskslate_wall", cx - 2, g + 2, cz + dx));
      command(
          level,
          String.format(
              Locale.ROOT, "setblock %d %d %d duskward:duskslate_wall", cx + 2, g + 2, cz + dx));
      command(
          level,
          String.format(
              Locale.ROOT,
              "setblock %d %d %d duskward:duskslate_stairs[facing=north]",
              cx + dx,
              g + 1,
              cz + 3));
      for (int dz = 4; dz <= 5; dz++) {
        command(
            level,
            String.format(
                Locale.ROOT,
                "setblock %d %d %d duskward:duskslate_slab[type=bottom]",
                cx + dx,
                g + 1,
                cz + dz));
      }
    }
  }

  private static void frameDuskslateShowcase(ServerLevel level, ServerPlayer player) {
    int cx = 18;
    int cz = 8;
    double x = cx + 0.5;
    double y = groundY + 1.0;
    double z = cz + 11.5;
    float[] angles = look(x, y + 1.62, z, cx + 0.5, groundY + 2.4, cz + 1.0);
    player.teleportTo(level, x, y, z, angles[0], angles[1]);
  }

  private static void prepareDuskwardScene(
      IntegratedServer server, ServerLevel duskward, ServerPlayer player) {
    surface = DuskwardPortalHelper.ensureArrival(server);
    if (surface == null) {
      Duskward.LOGGER.error("Arrival platform could not be built during capture");
      return;
    }
    int sx = surface.getX();
    int sy = surface.getY();
    int sz = surface.getZ();
    command(
        duskward,
        String.format(
            Locale.ROOT,
            "fill %d %d %d %d %d %d minecraft:air",
            sx - 7,
            sy + 1,
            sz - 5,
            sx + 7,
            sy + 9,
            sz + 11));
    command(
        duskward,
        String.format(
            Locale.ROOT,
            "fill %d %d %d %d %d %d minecraft:grass_block",
            sx - 7,
            sy,
            sz - 5,
            sx + 7,
            sy,
            sz + 11));
    command(
        duskward,
        String.format(
            Locale.ROOT,
            "fill %d %d %d %d %d %d minecraft:obsidian",
            sx - 2,
            sy,
            sz - 2,
            sx + 2,
            sy,
            sz + 2));
    // Rebuild the return portal in the arrival platform.
    command(
        duskward,
        String.format(
            Locale.ROOT,
            "fill %d %d %d %d %d %d duskward:duskslate",
            sx - 1,
            sy,
            sz - 2,
            sx + 2,
            sy,
            sz - 2));
    command(
        duskward,
        String.format(
            Locale.ROOT,
            "fill %d %d %d %d %d %d duskward:duskslate",
            sx - 1,
            sy + 4,
            sz - 2,
            sx + 2,
            sy + 4,
            sz - 2));
    for (int dy = 1; dy <= 3; dy++) {
      set(duskward, sx - 1, sy + dy, sz - 2, ModBlocks.DUSKSLATE.defaultBlockState());
      set(duskward, sx + 2, sy + dy, sz - 2, ModBlocks.DUSKSLATE.defaultBlockState());
    }
    BlockState portal =
        ModBlocks.DUSKWARD_PORTAL
            .defaultBlockState()
            .setValue(DuskwardPortalBlock.AXIS, Direction.Axis.X);
    for (int dx = 0; dx <= 1; dx++) {
      for (int dy = 1; dy <= 3; dy++) {
        set(duskward, sx + dx, sy + dy, sz - 2, portal);
      }
    }
    int[][] lanterns = {
      {sx - 5, sy + 1, sz + 4},
      {sx + 5, sy + 1, sz + 4},
      {sx - 5, sy + 1, sz - 2},
      {sx + 5, sy + 1, sz - 2},
      {sx - 4, sy + 1, sz + 8},
      {sx + 4, sy + 1, sz + 8}
    };
    for (int[] lantern : lanterns) {
      command(
          duskward,
          String.format(
              Locale.ROOT,
              "setblock %d %d %d minecraft:lantern",
              lantern[0],
              lantern[1],
              lantern[2]));
    }
    command(duskward, "gamerule doMobSpawning false");
    command(duskward, "gamerule announceAdvancements false");
    command(duskward, "weather clear");
    command(duskward, "clear @a");
    command(duskward, "kill @e[type=!player]");
    giveHotbar(player);
  }

  private static void frameDuskwardPortal(ServerLevel level, ServerPlayer player, double offsetZ) {
    if (surface == null) {
      return;
    }
    double x = surface.getX() + 0.5;
    double y = surface.getY() + 1.0;
    double z = surface.getZ() + offsetZ;
    float[] angles =
        look(x, y + 1.62, z, surface.getX() + 0.5, surface.getY() + 2.4, surface.getZ() - 1.0);
    player.teleportTo(level, x, y, z, angles[0], angles[1]);
    level.getChunkAt(new BlockPos(surface.getX(), surface.getY(), surface.getZ()));
  }

  private static void giveHotbar(ServerPlayer player) {
    player.getInventory().clearContent();
    player.getInventory().setItem(0, new ItemStack(ModItems.NIGHT_EMBER));
    player.getInventory().setItem(1, new ItemStack(ModItems.DUSKSLATE));
    player.getInventory().setItem(2, new ItemStack(ModItems.DUSKSLATE_STAIRS));
    player.getInventory().setItem(3, new ItemStack(ModItems.DUSKSLATE_SLAB));
    player.getInventory().setItem(4, new ItemStack(ModItems.DUSKSLATE_WALL));
  }

  private static void triggerNight(
      IntegratedServer server, ServerLevel duskward, ServerPlayer player, int nightsBefore) {
    ServerLevel overworld = server.overworld();
    DuskwardState state = DuskwardState.get(server);
    state.removeParticipant(player.getUUID());
    overworld.setDayTime(1000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    setNights(state, player, nightsBefore);
    state.removeParticipant(player.getUUID());
    overworld.setDayTime(13400);
    DuskwardTracker.tickDuskwardLevel(duskward);
    command(duskward, "kill @e[type=!player]");
    server
        .getCommands()
        .performPrefixedCommand(player.createCommandSourceStack(), "duskward status");
  }

  private static void spawnNightFiveMobs(ServerLevel level, BlockPos s) {
    DuskwardConfig config = new DuskwardConfig();
    int sx = s.getX();
    int sy = s.getY();
    int sz = s.getZ();
    stagedMob(level, MobKind.ZOMBIE, sx - 3, sy + 1, sz - 1, 5, config);
    stagedMob(level, MobKind.SKELETON, sx + 3, sy + 1, sz - 1, 5, config);
    stagedMob(level, MobKind.CREEPER, sx - 3, sy + 1, sz + 3, 5, config);
    stagedMob(level, MobKind.HUSK, sx + 3, sy + 1, sz + 3, 5, config);
    stagedMob(level, MobKind.WITCH, sx, sy + 1, sz + 4, 5, config);
  }

  private static void spawnNightElevenMobs(ServerLevel level, BlockPos s) {
    DuskwardConfig config = new DuskwardConfig();
    int sx = s.getX();
    int sy = s.getY();
    int sz = s.getZ();
    stagedMob(level, MobKind.WITHER_SKELETON, sx - 3, sy + 1, sz - 1, 11, config);
    stagedMob(level, MobKind.BLAZE, sx + 3, sy + 1, sz - 1, 11, config);
    stagedMob(level, MobKind.PILLAGER, sx - 3, sy + 1, sz + 3, 11, config);
    stagedMob(level, MobKind.EVOKER, sx + 3, sy + 1, sz + 3, 11, config);
    Mob phantom = stagedMob(level, MobKind.PHANTOM, sx, sy + 3, sz + 1, 11, config);
    if (phantom != null) {
      phantom.setPos(sx + 0.5, sy + 3.4, sz + 1.5);
    }
  }

  private static Mob stagedMob(
      ServerLevel level, MobKind kind, int x, int y, int z, int night, DuskwardConfig config) {
    Mob mob =
        DuskwardSpawner.spawnMobAt(level, kind, new BlockPos(x, y, z), night, config, level.random);
    if (mob == null) {
      return null;
    }
    mob.setNoAi(true);
    mob.setPersistenceRequired();
    mob.setDeltaMovement(Vec3.ZERO);
    mob.setPos(x + 0.5, y, z + 0.5);
    mob.setYRot(0.0F);
    mob.setYHeadRot(0.0F);
    mob.setYBodyRot(0.0F);
    return mob;
  }

  private static void prepareDawn(
      IntegratedServer server, ServerLevel duskward, ServerPlayer player) {
    command(duskward, "kill @e[type=!player]");
    ServerLevel overworld = server.overworld();
    DuskwardState state = DuskwardState.get(server);
    setNights(state, player, 0);
    state.removeParticipant(player.getUUID());
    overworld.setDayTime(1000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    overworld.setDayTime(13400);
    DuskwardTracker.tickDuskwardLevel(duskward);
    overworld.setDayTime(1000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    command(duskward, "kill @e[type=!player]");
  }

  private static void setNights(DuskwardState state, ServerPlayer player, int nights) {
    state.resetNights(player.getUUID());
    for (int i = 0; i < nights; i++) {
      state.addNight(player.getUUID());
    }
  }

  private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
    level.setBlockAndUpdate(new BlockPos(x, y, z), state);
  }

  private static void command(ServerLevel level, String command) {
    MinecraftServer server = level.getServer();
    server
        .getCommands()
        .performPrefixedCommand(
            server
                .createCommandSourceStack()
                .withLevel(level)
                .withPermission(4)
                .withSuppressedOutput(),
            command);
  }

  private static float[] look(
      double x, double y, double z, double targetX, double targetY, double targetZ) {
    double dx = targetX - x;
    double dy = targetY - y;
    double dz = targetZ - z;
    double horizontal = Math.sqrt(dx * dx + dz * dz);
    float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
    float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
    return new float[] {yaw, pitch};
  }

  private static void fail(Minecraft client, String message) {
    Duskward.LOGGER.error("Screenshot capture failed: {}", message);
    state = -1;
    client.stop();
  }
}
