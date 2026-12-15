package dev.cjber.nightward.world;

import dev.cjber.nightward.config.NightwardConfig;
import dev.cjber.nightward.logic.Escalation;
import dev.cjber.nightward.registry.ModBlocks;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/** Tracks nights survived, escalates spawns at night, clears the day and runs portal waits. */
public final class NightwardTracker {
  private static final Map<UUID, PendingPortal> PENDING_PORTALS = new HashMap<>();
  private static final Map<ResourceKey<Level>, Boolean> LAST_NIGHT = new HashMap<>();
  private static final Map<UUID, Integer> SPAWN_TIMERS = new HashMap<>();
  private static NightwardConfig config = new NightwardConfig();

  private NightwardTracker() {}

  public static void register(NightwardConfig loadedConfig) {
    config = loadedConfig;
    ServerTickEvents.END_WORLD_TICK.register(NightwardTracker::tickNightwardLevel);
    ServerTickEvents.END_SERVER_TICK.register(NightwardTracker::tickServer);
    ServerEntityEvents.ENTITY_LOAD.register(NightwardTracker::onEntityLoad);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> resetCaches());
  }

  private static void resetCaches() {
    PENDING_PORTALS.clear();
    LAST_NIGHT.clear();
    SPAWN_TIMERS.clear();
  }

  public static void portalInside(Level level, BlockPos pos, Entity entity) {
    if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
      return;
    }
    if (entity.getPortalCooldown() > 0) {
      return;
    }
    PENDING_PORTALS.computeIfAbsent(entity.getUUID(), id -> new PendingPortal(entity, serverLevel));
  }

  private static void onEntityLoad(Entity entity, ServerLevel level) {
    if (!NightwardDimension.isNightward(level) || !(entity instanceof Mob mob)) {
      return;
    }
    boolean night = Escalation.isNightTime(level.getDayTime());
    if (!night) {
      if (mob instanceof Enemy || mob.getTags().contains(NightwardSpawner.MOB_TAG)) {
        mob.discard();
      }
    } else if (mob instanceof Enemy && !mob.getTags().contains(NightwardSpawner.MOB_TAG)) {
      mob.addTag(NightwardSpawner.MOB_TAG);
    }
  }

  public static void tickNightwardLevel(ServerLevel level) {
    if (!NightwardDimension.isNightward(level)) {
      return;
    }
    boolean night = Escalation.isNightTime(level.getDayTime());
    Boolean wasNight = LAST_NIGHT.put(level.dimension(), night);
    NightwardState state = NightwardState.get(level.getServer());
    if (wasNight != null) {
      if (Escalation.nightJustFell(wasNight, night)) {
        announceNightfall(level, state);
      } else if (Escalation.dawnJustBroke(wasNight, night)) {
        handleDawn(level, state);
      }
    }
    if (night) {
      spawnTick(level, state);
    }
  }

  private static void announceNightfall(ServerLevel level, NightwardState state) {
    List<ServerPlayer> players = playersIn(level);
    List<UUID> participants = new ArrayList<>();
    for (ServerPlayer player : players) {
      participants.add(player.getUUID());
      int night = Escalation.nightNumber(state.getNights(player.getUUID()));
      player.sendSystemMessage(Component.literal("Night " + night + " falls on the Nightward."));
    }
    state.startNight(participants);
  }

  public static void handleDawn(ServerLevel level, NightwardState state) {
    NightwardSpawner.clearAll(level);
    for (ServerPlayer player : playersIn(level)) {
      SPAWN_TIMERS.put(player.getUUID(), 0);
      if (!state.isParticipant(player.getUUID())) {
        continue;
      }
      int total = state.addNight(player.getUUID());
      player.sendSystemMessage(
          Component.literal("Dawn breaks. You survived night " + total + " in the Nightward."));
    }
    state.clearParticipants();
  }

  private static void spawnTick(ServerLevel level, NightwardState state) {
    for (ServerPlayer player : playersIn(level)) {
      int night = Escalation.nightNumber(state.getNights(player.getUUID()));
      int timer = SPAWN_TIMERS.merge(player.getUUID(), 1, Integer::sum);
      int interval = Escalation.spawnIntervalTicks(night, config);
      if (timer >= interval) {
        SPAWN_TIMERS.put(player.getUUID(), 0);
        NightwardSpawner.spawnCycleForPlayer(level, player, night, config, level.random);
      }
    }
  }

  private static List<ServerPlayer> playersIn(ServerLevel level) {
    List<ServerPlayer> players = new ArrayList<>();
    for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
      if (player.level() == level) {
        players.add(player);
      }
    }
    return players;
  }

  public static void tickServer(MinecraftServer server) {
    tickPendingPortals();
    NightwardState state = NightwardState.get(server);
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      if (!NightwardDimension.isNightward(player.level())) {
        int lost = state.resetNights(player.getUUID());
        state.removeParticipant(player.getUUID());
        SPAWN_TIMERS.remove(player.getUUID());
        if (lost > 0) {
          player.sendSystemMessage(
              Component.literal(
                  "You left the Nightward. Your streak of " + lost + " nights is over."));
        }
      } else if (player.isDeadOrDying()) {
        state.resetNights(player.getUUID());
        state.removeParticipant(player.getUUID());
        SPAWN_TIMERS.remove(player.getUUID());
      }
    }
  }

  private static void tickPendingPortals() {
    Iterator<Map.Entry<UUID, PendingPortal>> iterator = PENDING_PORTALS.entrySet().iterator();
    while (iterator.hasNext()) {
      PendingPortal pending = iterator.next().getValue();
      Entity entity = pending.entity;
      ServerLevel level = pending.level;
      if (entity.isRemoved()
          || !entity.isAlive()
          || entity.isPassenger()
          || entity.getPortalCooldown() > 0
          || entity.level() != level
          || !isInsidePortal(entity, level)) {
        iterator.remove();
        continue;
      }
      pending.ticks++;
      if (pending.ticks >= config.portalWaitTicks) {
        iterator.remove();
        NightwardPortalHelper.sendThroughPortal(entity, level, config);
      }
    }
  }

  private static boolean isInsidePortal(Entity entity, ServerLevel level) {
    BlockPos feet = entity.blockPosition();
    if (level.getBlockState(feet).is(ModBlocks.NIGHTWARD_PORTAL)) {
      return true;
    }
    BlockPos mid =
        BlockPos.containing(
            entity.getX(), entity.getY() + entity.getEyeHeight() * 0.5, entity.getZ());
    return level.getBlockState(mid).is(ModBlocks.NIGHTWARD_PORTAL);
  }

  public static boolean isInNightward(ServerPlayer player) {
    return NightwardDimension.isNightward(player.level());
  }

  private static final class PendingPortal {
    final Entity entity;
    final ServerLevel level;
    int ticks;

    PendingPortal(Entity entity, ServerLevel level) {
      this.entity = entity;
      this.level = level;
    }
  }
}
