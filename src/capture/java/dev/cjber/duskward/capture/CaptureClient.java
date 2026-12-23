package dev.cjber.duskward.capture;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.logic.Escalation.MobKind;
import dev.cjber.duskward.world.DuskwardPortalHelper;
import dev.cjber.duskward.world.DuskwardSpawner;
import dev.cjber.duskward.world.DuskwardState;
import dev.cjber.duskward.world.DuskwardTracker;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/**
 * Plays the scene script named by DUSKWARD_SCREENSHOT in a fresh fixed-seed world and saves its
 * screenshots. It lives in the capture source set, outside the published jar.
 *
 * <p>A script line is one of the directives in {@link #run} or a Minecraft command, which runs at
 * the current origin. The client reads lines appended while it runs, until a line says stop.
 */
public final class CaptureClient implements ClientModInitializer {
  private static final String WORLD_NAME = "duskward-capture";
  private static final long SEED = 2173160255171980908L;
  private static final int SCRIPT_TIMEOUT = 6000;
  private static final int SETTLED_TICKS = 40;

  private static Path script;
  private static boolean started;
  private static int nextLine;
  private static int idleTicks;
  private static int waitTicks;
  private static boolean settling;
  private static String pendingShot;
  private static int settledTicks;
  private static int loadedChunks;
  private static ServerLevel level;
  private static Vec3 origin;

  @Override
  public void onInitializeClient() {
    String path = System.getenv("DUSKWARD_SCREENSHOT");
    if (path != null) {
      script = Path.of(path);
      ClientTickEvents.END_CLIENT_TICK.register(CaptureClient::tick);
    }
  }

  private static void tick(Minecraft client) {
    if (!client.isRunning()) {
      return;
    }
    IntegratedServer server = client.getSingleplayerServer();
    if (client.player == null || client.level == null || server == null) {
      if (!started && client.screen != null && client.getOverlay() == null) {
        started = true;
        createWorld(client);
      }
      return;
    }
    trackSettling(client);
    if (++idleTicks > SCRIPT_TIMEOUT) {
      stop(client, "no progress after line " + nextLine);
    } else if (waitTicks > 0) {
      waitTicks--;
    } else if (settling) {
      settling = settledTicks < SETTLED_TICKS;
    } else if (pendingShot != null) {
      if (settledTicks >= SETTLED_TICKS) {
        Screenshot.grab(
            client.gameDirectory, pendingShot + ".png", client.getMainRenderTarget(), text -> {});
        pendingShot = null;
        idleTicks = 0;
      }
    } else {
      playNextLine(client, server);
    }
  }

  private static void createWorld(Minecraft client) {
    client.getWindow().setWindowed(1920, 1080);
    client.options.tutorialStep = TutorialSteps.NONE;
    client.options.renderDistance().set(12);
    client.options.gamma().set(1.0);
    client
        .createWorldOpenFlows()
        .createFreshLevel(
            WORLD_NAME,
            new LevelSettings(
                WORLD_NAME,
                GameType.SPECTATOR,
                false,
                Difficulty.NORMAL,
                true,
                new GameRules(),
                WorldDataConfiguration.DEFAULT),
            new WorldOptions(SEED, true, false),
            registries ->
                registries
                    .registryOrThrow(Registries.WORLD_PRESET)
                    .getOrThrow(WorldPresets.NORMAL)
                    .createWorldDimensions());
  }

  /** Counts the ticks since the last chunk arrived or was rebuilt. */
  private static void trackSettling(Minecraft client) {
    int chunks = client.level.getChunkSource().getLoadedChunksCount();
    if (chunks == loadedChunks
        && client.levelRenderer.hasRenderedAllChunks()
        && hasTerrain(client)) {
      settledTicks++;
    } else {
      settledTicks = 0;
      loadedChunks = chunks;
    }
  }

  /** Returns whether every chunk in the render distance around the player has arrived. */
  private static boolean hasTerrain(Minecraft client) {
    ChunkPos center = client.player.chunkPosition();
    int radius = client.options.getEffectiveRenderDistance();
    // ChunkMap includes neighbors one chunk beyond the radius along each axis.
    int bound = radius + 1;
    for (int dx = -bound; dx <= bound; dx++) {
      for (int dz = -bound; dz <= bound; dz++) {
        if (ChunkMap.isChunkInRange(dx, dz, 0, 0, radius)
            && !client.level.getChunkSource().hasChunk(center.x + dx, center.z + dz)) {
          return false;
        }
      }
    }
    return true;
  }

  private static void playNextLine(Minecraft client, IntegratedServer server) {
    try {
      List<String> lines = Files.readAllLines(script);
      if (nextLine >= lines.size()) {
        return;
      }
      String line = lines.get(nextLine++).strip();
      idleTicks = 0;
      if (!line.isEmpty() && !line.startsWith("#")) {
        run(client, server, line);
      }
    } catch (IOException | RuntimeException exception) {
      Duskward.LOGGER.error("Scene script failed", exception);
      stop(client, "line " + nextLine);
    }
  }

  private static void run(Minecraft client, IntegratedServer server, String line) {
    String[] words = line.split(" +");
    switch (words[0]) {
      // origin <dimension> <x> <y> <z>: where commands run and what other coordinates add to
      case "origin" -> {
        level =
            server.getLevel(
                ResourceKey.create(Registries.DIMENSION, new ResourceLocation(words[1])));
        origin = vec(words, 2);
      }
      // camera <x> <y> <z> <target x> <target y> <target z> <field of view>
      case "camera" -> {
        Vec3 eye = origin.add(vec(words, 1));
        Vec2 angles = angles(origin.add(vec(words, 4)).subtract(eye));
        client.options.fov().set(Integer.parseInt(words[7]));
        settledTicks = -SETTLED_TICKS;
        server.executeBlocking(() -> {
          ServerPlayer player = player(server);
          player.teleportTo(level, eye.x, eye.y - player.getEyeHeight(), eye.z, angles.y, angles.x);
        });
      }
      // brightness <0 to 1>: the video setting, which starts at its brightest
      case "brightness" -> client.options.gamma().set(Double.parseDouble(words[1]));
      case "hud" -> client.options.hideGui = words[1].equals("off");
      case "arrival" -> server.executeBlocking(() -> DuskwardPortalHelper.ensureArrival(server));
      case "shotnow" -> Screenshot.grab(
          client.gameDirectory, words[1] + ".png", client.getMainRenderTarget(), text -> {});
      case "searchcost" -> server.executeBlocking(() -> {
        var source = level.getChunkSource();
        for (int calls : new int[] {4225, 4225 * 21}) {
          long start = System.nanoTime();
          for (int i = 0; i < calls; i++) {
            source.getGenerator().getBaseHeight((i % 300) * 16, (i / 300) * 16,
                net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, source.randomState());
          }
          Duskward.LOGGER.info("WALK {} heights took {} ms", calls, (System.nanoTime() - start) / 1000000);
        }
      });
      case "atarrival" -> server.executeBlocking(() -> {
        level = server.getLevel(dev.cjber.duskward.world.DuskwardDimension.LEVEL_KEY);
        origin = Vec3.atLowerCornerOf(DuskwardPortalHelper.ensureArrival(server));
        Duskward.LOGGER.info("WALK arrival {}", origin);
      });
      case "use" -> {
        BlockPos pos = BlockPos.containing(origin.add(vec(words, 1)));
        var result = client.gameMode.useItemOn(client.player, net.minecraft.world.InteractionHand.MAIN_HAND,
            new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false));
        Duskward.LOGGER.info("WALK used {} {}", level.getBlockState(pos), result);
      }
      case "report" -> server.executeBlocking(() -> {
        ServerPlayer player = player(server);
        var mobs = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(64));
        Duskward.LOGGER.info("WALK time {} sleeping {} respawn {} {} mobs {}", level.getDayTime(),
            player.isSleeping(), player.getRespawnDimension().location(), player.getRespawnPosition(),
            mobs.stream().map(m -> m.getType().toShortString() + m.getTags()).toList());
      });
      case "clear" -> {
        client.gui.getChat().clearMessages(true);
        client.getToasts().clear();
      }
      case "wait" -> waitTicks = Integer.parseInt(words[1]);
      // settle: waits for the view to finish loading, before a message that fades
      case "settle" -> settling = true;
      case "shot" -> pendingShot = words[1];
      case "night" ->
          server.executeBlocking(
              () -> startNight(server, Integer.parseInt(words[1]), Integer.parseInt(words[2])));
      case "dawn" -> server.executeBlocking(() -> passTime(server, Integer.parseInt(words[1])));
      case "mob" -> server.executeBlocking(() -> spawnMob(words));
      // player <command>: a command the player types, with its reply in chat
      case "player" -> client.player.connection.sendCommand(line.substring("player ".length()));
      case "cull" -> server.executeBlocking(CaptureClient::cull);
      case "stop" -> stop(client, null);
      default ->
          server.executeBlocking(() ->
              server
                  .getCommands()
                  .performPrefixedCommand(
                      server.createCommandSourceStack().withLevel(level).withPosition(origin),
                      line));
    }
  }

  private static ServerPlayer player(IntegratedServer server) {
    return server.getPlayerList().getPlayers().get(0);
  }

  private static Vec3 vec(String[] words, int first) {
    return new Vec3(
        Double.parseDouble(words[first]),
        Double.parseDouble(words[first + 1]),
        Double.parseDouble(words[first + 2]));
  }

  private static Vec2 angles(Vec3 direction) {
    return new Vec2(
        (float) -Math.toDegrees(Math.atan2(direction.y, direction.horizontalDistance())),
        (float) Math.toDegrees(Math.atan2(-direction.x, direction.z)));
  }

  /** night <number> <day time>: lets that night fall on a player who survived the ones before. */
  private static void startNight(IntegratedServer server, int night, int dayTime) {
    DuskwardState state = DuskwardState.get(server);
    ServerPlayer player = player(server);
    passTime(server, 1000);
    state.resetNights(player.getUUID());
    for (int survived = 1; survived < night; survived++) {
      state.addNight(player.getUUID());
    }
    passTime(server, dayTime);
  }

  /** dawn <day time>: moves the shared clock and lets the Duskward react to it. */
  private static void passTime(IntegratedServer server, int dayTime) {
    server.overworld().setDayTime(dayTime);
    DuskwardTracker.tickDuskwardLevel(level);
  }

  /** mob <kind> <x> <y> <z> <yaw> <night>: a Duskward mob of that night, held in place. */
  private static void spawnMob(String[] words) {
    Vec3 pos = origin.add(vec(words, 2));
    float yaw = Float.parseFloat(words[5]);
    Mob mob =
        DuskwardSpawner.spawnMobAt(
            level,
            MobKind.valueOf(words[1].toUpperCase(Locale.ROOT)),
            BlockPos.containing(pos),
            Integer.parseInt(words[6]),
            new DuskwardConfig(),
            RandomSource.create(Arrays.hashCode(words)));
    mob.setNoAi(true);
    mob.addTag("staged");
    mob.moveTo(pos.x, pos.y, pos.z, yaw, 0.0F);
    mob.setYHeadRot(yaw);
    mob.setYBodyRot(yaw);
  }

  /** cull: removes every entity the script did not place with mob, without a death animation. */
  private static void cull() {
    List<Entity> strays = new ArrayList<>();
    for (Entity entity : level.getAllEntities()) {
      if (!(entity instanceof ServerPlayer) && !entity.getTags().contains("staged")) {
        strays.add(entity);
      }
    }
    strays.forEach(Entity::discard);
  }

  private static void stop(Minecraft client, String failure) {
    if (failure == null) {
      Duskward.LOGGER.info("Screenshots captured");
    } else {
      Duskward.LOGGER.error("Screenshot capture failed: {}", failure);
    }
    client.stop();
  }
}
