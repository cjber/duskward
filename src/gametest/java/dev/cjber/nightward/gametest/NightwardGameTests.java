package dev.cjber.nightward.gametest;

import dev.cjber.nightward.config.NightwardConfig;
import dev.cjber.nightward.logic.Escalation.MobKind;
import dev.cjber.nightward.registry.ModBlocks;
import dev.cjber.nightward.world.NightwardDimension;
import dev.cjber.nightward.world.NightwardPortalHelper;
import dev.cjber.nightward.world.NightwardSpawner;
import dev.cjber.nightward.world.NightwardState;
import dev.cjber.nightward.world.NightwardTracker;
import net.fabricmc.fabric.api.dimension.v1.FabricDimensions;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;

public class NightwardGameTests implements FabricGameTest {
  private static ServerLevel requireNightward(GameTestHelper helper) {
    ServerLevel nightward = helper.getLevel().getServer().getLevel(NightwardDimension.LEVEL_KEY);
    if (nightward == null) {
      helper.fail("Nightward dimension is missing");
    }
    return nightward;
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "nightward_dimension")
  public void dimensionExists(GameTestHelper helper) {
    ServerLevel nightward = requireNightward(helper);
    if (!nightward.dimensionType().hasSkyLight()) {
      helper.fail("Nightward has no sky light");
    }
    if (nightward.dimensionType().hasFixedTime()) {
      helper.fail("Nightward has fixed time and cannot cycle day and night");
    }
    if (!nightward.dimensionType().natural()) {
      helper.fail("Nightward is not natural");
    }
    if (!nightward.dimensionType().bedWorks()) {
      helper.fail("Nightward beds should work");
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "nightward_portal")
  public void portalFrameLights(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    for (int dx = 1; dx <= 4; dx++) {
      for (int dy = 1; dy <= 5; dy++) {
        helper.setBlock(dx, dy, 2, Blocks.AIR);
      }
    }
    for (int dx = 1; dx <= 4; dx++) {
      helper.setBlock(dx, 1, 2, ModBlocks.DUSKSLATE);
      helper.setBlock(dx, 5, 2, ModBlocks.DUSKSLATE);
    }
    for (int dy = 2; dy <= 4; dy++) {
      helper.setBlock(1, dy, 2, ModBlocks.DUSKSLATE);
      helper.setBlock(4, dy, 2, ModBlocks.DUSKSLATE);
    }
    BlockPos frame = helper.absolutePos(new BlockPos(1, 2, 2));
    if (!NightwardPortalHelper.tryLight(level, frame)) {
      helper.fail("Valid frame did not light");
    }
    for (int dx = 2; dx <= 3; dx++) {
      for (int dy = 2; dy <= 4; dy++) {
        BlockPos pos = helper.absolutePos(new BlockPos(dx, dy, 2));
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModBlocks.NIGHTWARD_PORTAL)) {
          helper.fail("Portal block missing at " + pos);
        }
      }
    }
    // Break a corner and make sure a separate broken frame does not light.
    for (int dx = 6; dx <= 9; dx++) {
      for (int dy = 1; dy <= 5; dy++) {
        helper.setBlock(dx, dy, 2, Blocks.AIR);
      }
    }
    for (int dx = 6; dx <= 9; dx++) {
      helper.setBlock(dx, 1, 2, ModBlocks.DUSKSLATE);
      if (dx != 9) {
        helper.setBlock(dx, 5, 2, ModBlocks.DUSKSLATE);
      }
    }
    for (int dy = 2; dy <= 4; dy++) {
      helper.setBlock(6, dy, 2, ModBlocks.DUSKSLATE);
      helper.setBlock(9, dy, 2, ModBlocks.DUSKSLATE);
    }
    BlockPos broken = helper.absolutePos(new BlockPos(6, 2, 2));
    if (NightwardPortalHelper.tryLight(level, broken)) {
      helper.fail("Broken frame lit");
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "nightward_arrival")
  public void arrivalPlatformIsBuilt(GameTestHelper helper) {
    ServerLevel nightward = requireNightward(helper);
    BlockPos surface = NightwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    if (surface == null) {
      helper.fail("Arrival platform was not built");
    }
    if (!nightward.getBlockState(surface).is(Blocks.OBSIDIAN)) {
      helper.fail("Arrival platform does not have an obsidian surface");
    }
    if (!nightward.getBlockState(surface.offset(0, 1, -2)).is(ModBlocks.NIGHTWARD_PORTAL)) {
      helper.fail("Arrival portal is missing");
    }
    if (!nightward.getBlockState(surface.offset(0, 1, 0)).isAir()
        || !nightward.getBlockState(surface.offset(0, 2, 0)).isAir()) {
      helper.fail("Arrival standing space is blocked");
    }
    BlockPos again = NightwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    if (!surface.equals(again)) {
      helper.fail("Arrival platform moved on second check");
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "nightward_spawner")
  public void spawnerScalesAndDawnClears(GameTestHelper helper) {
    ServerLevel nightward = requireNightward(helper);
    NightwardConfig config = new NightwardConfig();
    BlockPos surface = NightwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    BlockPos spawnPos = surface.offset(-1, 1, 0);
    helper.getLevel().setDayTime(14000);
    Mob night1 =
        NightwardSpawner.spawnMobAt(
            nightward, MobKind.ZOMBIE, spawnPos, 1, config, nightward.random);
    Mob night6 =
        NightwardSpawner.spawnMobAt(
            nightward, MobKind.ZOMBIE, surface.offset(-2, 1, 0), 6, config, nightward.random);
    if (night1 == null || night6 == null) {
      helper.fail("Could not spawn test zombies");
    }
    float health1 = night1.getMaxHealth();
    float health6 = night6.getMaxHealth();
    if (health1 < 18.0F || health1 > 22.0F) {
      helper.fail("Night 1 zombie health was " + health1);
    }
    if (health6 < 30.0F || health6 > 40.0F) {
      helper.fail("Night 6 zombie health was " + health6);
    }
    if (night6.getAttributeValue(Attributes.ATTACK_DAMAGE) <= 3.0) {
      helper.fail("Night 6 zombie damage did not scale");
    }
    if (!night1.getTags().contains(NightwardSpawner.MOB_TAG)
        || !night6.getTags().contains(NightwardSpawner.MOB_TAG)) {
      helper.fail("Spawned mobs were not tagged");
    }
    Zombie clearTarget = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 3, 1);
    clearTarget.addTag(NightwardSpawner.MOB_TAG);
    NightwardSpawner.clearAll(helper.getLevel());
    if (!clearTarget.isRemoved()) {
      helper.fail("clearAll did not discard a tagged mob");
    }
    Mob nightLoad =
        net.minecraft.world.entity.EntityType.ZOMBIE.spawn(
            nightward, spawnPos, net.minecraft.world.entity.MobSpawnType.EVENT);
    if (nightLoad == null) {
      helper.fail("Could not spawn night load zombie");
    }
    net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD
        .invoker()
        .onLoad(nightLoad, nightward);
    if (!nightLoad.getTags().contains(NightwardSpawner.MOB_TAG)) {
      helper.fail("Hostile loaded at night was not tagged for dawn cleanup");
    }
    helper.getLevel().setDayTime(1000);
    Mob dayMob =
        NightwardSpawner.spawnMobAt(
            nightward, MobKind.ZOMBIE, spawnPos, 1, config, nightward.random);
    if (dayMob == null) {
      helper.fail("Could not spawn day zombie");
    }
    net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD
        .invoker()
        .onLoad(dayMob, nightward);
    if (!dayMob.isRemoved()) {
      helper.fail("Hostile mob survived in the Nightward during the day");
    }
    night1.discard();
    night6.discard();
    nightLoad.discard();
    dayMob.discard();
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "nightward_streak")
  public void streakTracksNightsAndLeavingResets(GameTestHelper helper) {
    ServerLevel nightward = requireNightward(helper);
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    BlockPos surface = NightwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    Vec3 target = new Vec3(surface.getX() + 0.5, surface.getY() + 1.0, surface.getZ() + 0.5);
    Entity moved =
        FabricDimensions.teleport(player, nightward, new PortalInfo(target, Vec3.ZERO, 0.0F, 0.0F));
    if (moved == null || moved.level() != nightward) {
      helper.fail("Mock player could not enter the Nightward");
    }
    NightwardState state = NightwardState.get(helper.getLevel().getServer());
    state.resetNights(player.getUUID());

    ServerLevel overworld = helper.getLevel();
    overworld.setDayTime(1000);
    NightwardTracker.tickNightwardLevel(nightward);
    overworld.setDayTime(14000);
    NightwardTracker.tickNightwardLevel(nightward);
    if (state.getNights(player.getUUID()) != 0) {
      helper.fail("Streak changed during the night");
    }
    overworld.setDayTime(1000);
    NightwardTracker.tickNightwardLevel(nightward);
    if (state.getNights(player.getUUID()) != 1) {
      helper.fail("Survived night did not raise streak: " + state.getNights(player.getUUID()));
    }
    NightwardTracker.tickServer(helper.getLevel().getServer());
    if (state.getNights(player.getUUID()) != 1) {
      helper.fail("Streak reset while still in the Nightward");
    }
    NightwardPortalHelper.sendThroughPortal(player, nightward, new NightwardConfig());
    if (player.level().dimension().equals(NightwardDimension.LEVEL_KEY)) {
      helper.fail("Player did not leave the Nightward");
    }
    if (state.getNights(player.getUUID()) != 0) {
      helper.fail("Leaving the Nightward did not reset the streak");
    }
    overworld.setDayTime(1000);
    NightwardTracker.tickNightwardLevel(nightward);
    overworld.setDayTime(14000);
    NightwardTracker.tickNightwardLevel(nightward);
    Entity reentered =
        FabricDimensions.teleport(player, nightward, new PortalInfo(target, Vec3.ZERO, 0.0F, 0.0F));
    if (reentered == null || reentered.level() != nightward) {
      helper.fail("Mock player could not re-enter the Nightward");
    }
    overworld.setDayTime(1000);
    NightwardTracker.tickNightwardLevel(nightward);
    if (state.getNights(player.getUUID()) != 0) {
      helper.fail("A late entrant was credited with surviving the night");
    }
    helper.succeed();
  }
}
