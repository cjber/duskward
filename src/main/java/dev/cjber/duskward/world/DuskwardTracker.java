package dev.cjber.duskward.world;

import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.logic.Escalation;
import dev.cjber.duskward.registry.ModBlocks;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;

/** Tracks nights survived, escalates spawns at night, clears the day and runs portal waits. */
public final class DuskwardTracker {
  private static final Map<UUID, PendingPortal> PENDING_PORTALS = new HashMap<>();
  private static final Map<UUID, Integer> PENDING_HUNT_TICKS = new HashMap<>();
  private static final Map<ResourceKey<Level>, Boolean> LAST_NIGHT = new HashMap<>();
  private static final Map<UUID, Integer> SPAWN_TIMERS = new HashMap<>();
  private static final Map<UUID, IdleWraith> IDLE_WRAITHS = new HashMap<>();
  private static final Set<Mob> PENDING_DISCARD = new HashSet<>();
  private static DuskwardConfig config = new DuskwardConfig();

  private DuskwardTracker() {}

  public static void register(DuskwardConfig loadedConfig) {
    config = loadedConfig;
    // Remove daytime mobs before they can act. The end tick catches later arrivals.
    ServerTickEvents.START_WORLD_TICK.register(DuskwardTracker::discardPendingMobs);
    ServerTickEvents.END_WORLD_TICK.register(DuskwardTracker::tickDuskwardLevel);
    ServerTickEvents.END_SERVER_TICK.register(DuskwardTracker::tickServer);
    ServerEntityEvents.ENTITY_LOAD.register(DuskwardTracker::onEntityLoad);
    ServerLivingEntityEvents.AFTER_DEATH.register(DuskwardTracker::onDeath);
    // Let sleep reach our check so vanilla night and monster messages do not imply sleep works
    // here.
    EntitySleepEvents.ALLOW_SLEEP_TIME.register((player, pos, vanillaResult) ->
        isDuskwardPlayer(player) ? InteractionResult.SUCCESS : InteractionResult.PASS);
    EntitySleepEvents.ALLOW_NEARBY_MONSTERS.register((player, pos, vanillaResult) ->
        isDuskwardPlayer(player) ? InteractionResult.SUCCESS : InteractionResult.PASS);
    EntitySleepEvents.ALLOW_SLEEPING.register(DuskwardTracker::onAllowSleep);
    // A real logout disconnects first. LAN host shutdown removes guests without disconnecting.
    ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
      if (!(entity instanceof ServerPlayer player)
          || entity.getRemovalReason() != Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
        return;
      }
      DuskwardHud.remove(player);
      PENDING_HUNT_TICKS.remove(player.getUUID());
      MinecraftServer server = level.getServer();
      if (server.isRunning()
          && !server.isStopped()
          && player.hasDisconnected()
          && !server.isSingleplayerOwner(player.getGameProfile())) {
        DuskwardState.get(server).removeParticipant(player.getUUID());
      }
    });
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> resetCaches());
  }

  private static boolean isDuskwardPlayer(Player player) {
    return player instanceof ServerPlayer && DuskwardDimension.isDuskward(player.level());
  }

  private static Player.BedSleepingProblem onAllowSleep(Player player, BlockPos sleepingPos) {
    if (!isDuskwardPlayer(player)) {
      return null;
    }
    player.displayClientMessage(DuskwardMessages.noSleep(), true);
    return Player.BedSleepingProblem.OTHER_PROBLEM;
  }

  private static void resetCaches() {
    PENDING_PORTALS.clear();
    PENDING_HUNT_TICKS.clear();
    LAST_NIGHT.clear();
    SPAWN_TIMERS.clear();
    IDLE_WRAITHS.clear();
    PENDING_DISCARD.clear();
    DuskwardHud.clearAll();
  }

  private static void onDeath(LivingEntity entity, DamageSource source) {
    if (!(entity instanceof Mob mob)
        || !(mob.level() instanceof ServerLevel level)
        || !DuskwardDimension.isDuskward(level)) {
      return;
    }
    if (mob instanceof Enemy
        && !mob.getTags().contains(DuskwardSpawner.IDLE_WRAITH_TAG)
        && mob.getKillCredit() instanceof ServerPlayer player
        && player.level() == level
        && player.isAlive()
        && player.gameMode.getGameModeForPlayer().isSurvival()) {
      IDLE_WRAITHS.remove(player.getUUID());
      int saved =
          DuskwardState.get(level.getServer())
              .recordKill(level.getDayTime(), config.killProgressTicks);
      if (saved > 0) {
        PENDING_HUNT_TICKS.merge(player.getUUID(), saved, Integer::sum);
      }
    }
    if (!mob.getTags().contains(DuskwardSpawner.MOB_TAG)) {
      return;
    }
    int night = DuskwardSpawner.storedNight(mob);
    float chance = Escalation.bonusDropChance(night, config);
    if (chance > 0.0F && level.random.nextFloat() < chance) {
      DuskwardSpawner.dropBonusLoot(level, mob);
    }
  }

  public static void portalInside(Level level, Entity entity) {
    if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
      return;
    }
    if (entity.getPortalCooldown() > 0) {
      return;
    }
    PENDING_PORTALS.computeIfAbsent(entity.getUUID(), id -> new PendingPortal(entity, serverLevel));
  }

  private static void onEntityLoad(Entity entity, ServerLevel level) {
    if (!DuskwardDimension.isDuskward(level) || !(entity instanceof Mob mob)) {
      return;
    }
    boolean night = isEncounterNight(level);
    if (!night) {
      if (mob instanceof Enemy || mob.getTags().contains(DuskwardSpawner.MOB_TAG)) {
        // Discarding during load mutates section visibility inside PersistentEntitySectionManager.
        PENDING_DISCARD.add(mob);
      }
    } else if (mob instanceof Enemy && !mob.getTags().contains(DuskwardSpawner.MOB_TAG)) {
      mob.addTag(DuskwardSpawner.MOB_TAG);
    }
  }

  public static boolean isEncounterNight(ServerLevel level) {
    long time = level.getDayTime();
    if (DuskwardDimension.isDuskward(level)) {
      time = DuskwardState.get(level.getServer()).encounterTime(time);
    }
    return Escalation.isNightTime(time);
  }

  public static void tickDuskwardLevel(ServerLevel level) {
    if (!DuskwardDimension.isDuskward(level)) {
      return;
    }
    discardPendingMobs(level);
    DuskwardState state = DuskwardState.get(level.getServer());
    long dayTime = state.tickEncounter(level.getDayTime());
    boolean night = Escalation.isNightTime(dayTime);
    Boolean wasNight = LAST_NIGHT.put(level.dimension(), night);
    if (wasNight != null) {
      if (Escalation.nightJustFell(wasNight, night)) {
        announceNightfall(level, state);
      } else if (Escalation.dawnJustBroke(wasNight, night)) {
        handleDawn(level, state);
      }
    }
    List<ServerPlayer> players = playersIn(level);
    if (night) {
      spawnTick(level, state, players);
    }
    for (ServerPlayer player : players) {
      int nightNumber = Escalation.nightNumber(state.getNights(player.getUUID()));
      DuskwardHud.update(player, nightNumber, night, dayTime, config.showBossBar);
    }
  }

  private static void discardPendingMobs(ServerLevel level) {
    if (!DuskwardDimension.isDuskward(level) || PENDING_DISCARD.isEmpty()) {
      return;
    }
    List<Mob> pending = new ArrayList<>(PENDING_DISCARD);
    PENDING_DISCARD.clear();
    for (Mob mob : pending) {
      if (!mob.isRemoved() && mob.level() == level) {
        mob.discard();
      }
    }
  }

  private static void announceNightfall(ServerLevel level, DuskwardState state) {
    IDLE_WRAITHS.clear();
    List<ServerPlayer> players = playersIn(level);
    List<UUID> participants = new ArrayList<>();
    for (ServerPlayer player : players) {
      participants.add(player.getUUID());
      int night = Escalation.nightNumber(state.getNights(player.getUUID()));
      player.sendSystemMessage(Component.translatable("message.duskward.nightfall", night));
    }
    state.startNight(participants);
  }

  public static void handleDawn(ServerLevel level, DuskwardState state) {
    DuskwardSpawner.clearAll(level);
    SPAWN_TIMERS.clear();
    IDLE_WRAITHS.clear();
    for (ServerPlayer player : playersIn(level)) {
      if (!state.isParticipant(player.getUUID())) {
        continue;
      }
      int total = state.addNight(player.getUUID());
      awardNightMilestone(player, total);
      player.sendSystemMessage(Component.translatable("message.duskward.dawn", total));
    }
    state.clearParticipants();
  }

  private static void awardNightMilestone(ServerPlayer player, int nights) {
    if (nights >= 1) {
      DuskwardAdvancements.award(player, DuskwardAdvancements.FIRST_DAWN);
    }
    if (nights >= 7) {
      DuskwardAdvancements.award(player, DuskwardAdvancements.ONE_WEEK);
    }
    if (nights >= 14) {
      DuskwardAdvancements.award(player, DuskwardAdvancements.TWO_WEEKS);
    }
  }

  private static void spawnTick(
      ServerLevel level, DuskwardState state, List<ServerPlayer> players) {
    for (ServerPlayer player : players) {
      int night = Escalation.nightNumber(state.getNights(player.getUUID()));
      int timer = SPAWN_TIMERS.merge(player.getUUID(), 1, Integer::sum);
      int interval = Escalation.spawnIntervalTicks(night, config);
      if (timer >= interval) {
        SPAWN_TIMERS.put(player.getUUID(), 0);
        DuskwardSpawner.spawnCycleForPlayer(level, player, night, config, level.random);
      }
      if (player.gameMode.getGameModeForPlayer().isSurvival()) {
        IdleWraith idle = IDLE_WRAITHS.computeIfAbsent(player.getUUID(), id -> new IdleWraith());
        idle.ticks++;
        if (config.idleWraithTicks > 0 && idle.ticks >= config.idleWraithTicks) {
          int visit = idle.visits + 1;
          int count =
              Escalation.idleWraithsForVisit(
                  visit,
                  night,
                  DuskwardSpawner.countNearbyWraiths(level, player, config.spawnCapRadius),
                  config);
          if (DuskwardSpawner.spawnIdleWraiths(level, player, night, config, level.random, count)
              > 0) {
            idle.ticks = 0;
            idle.visits = visit;
          }
        }
      }
    }
  }

  private static List<ServerPlayer> playersIn(ServerLevel level) {
    List<ServerPlayer> players = new ArrayList<>();
    for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
      if (player.level() == level
          && player.isAlive()
          && player.gameMode.getGameModeForPlayer() != GameType.SPECTATOR) {
        players.add(player);
      }
    }
    return players;
  }

  public static void tickServer(MinecraftServer server) {
    // Minecraft has one action bar. Combine sweeping hits and let portal warnings take priority.
    for (var entry : PENDING_HUNT_TICKS.entrySet()) {
      ServerPlayer killer = server.getPlayerList().getPlayer(entry.getKey());
      if (killer != null && killer.isAlive() && isInDuskward(killer)) {
        killer.displayClientMessage(DuskwardMessages.hunt(entry.getValue()), true);
      }
    }
    PENDING_HUNT_TICKS.clear();
    tickPendingPortals();
    DuskwardState state = DuskwardState.get(server);
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      boolean outside = !isInDuskward(player);
      if (outside || player.isDeadOrDying()) {
        int lost = state.resetNights(player.getUUID());
        if (lost > 0) {
          player.sendSystemMessage(
              outside ? DuskwardMessages.left(lost) : DuskwardMessages.died(lost));
        }
      } else if (player.gameMode.getGameModeForPlayer() != GameType.SPECTATOR) {
        continue;
      }
      state.removeParticipant(player.getUUID());
      SPAWN_TIMERS.remove(player.getUUID());
      IDLE_WRAITHS.remove(player.getUUID());
      DuskwardHud.remove(player);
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
      if (entity instanceof ServerPlayer player && (pending.ticks - 1) % 10 == 0) {
        float progress = (float) pending.ticks / config.portalWaitTicks;
        player.playNotifySound(
            SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.7F, 0.6F + progress);
        level.sendParticles(
            player,
            ParticleTypes.REVERSE_PORTAL,
            false,
            player.getX(),
            player.getEyeY(),
            player.getZ(),
            6 + (int) (24 * progress),
            0.45,
            0.55,
            0.45,
            0.06);
      }
      if (pending.ticks >= config.portalWaitTicks) {
        iterator.remove();
        DuskwardPortalHelper.sendThroughPortal(entity, level, config);
      }
    }
  }

  private static boolean isInsidePortal(Entity entity, ServerLevel level) {
    var bounds = entity.getBoundingBox();
    for (BlockPos pos :
        BlockPos.betweenClosed(
            BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ),
            BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ))) {
      var state = level.getBlockState(pos);
      if (state.is(ModBlocks.DUSKWARD_PORTAL)
          && state.getShape(level, pos).bounds().move(pos).intersects(bounds)) {
        return true;
      }
    }
    return false;
  }

  public static boolean isInDuskward(ServerPlayer player) {
    return DuskwardDimension.isDuskward(player.level());
  }

  private static final class IdleWraith {
    int ticks;
    int visits;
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
