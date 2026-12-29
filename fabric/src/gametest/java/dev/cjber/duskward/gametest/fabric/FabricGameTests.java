package dev.cjber.duskward.gametest.fabric;

import dev.cjber.duskward.gametest.DuskwardGameTests;
import net.minecraft.gametest.framework.GameTestHelper;
//? if <1.21.11 {
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;

public final class FabricGameTests implements FabricGameTest {
//?} else {
/*public final class FabricGameTests {
*///?}
  private final DuskwardGameTests test = new DuskwardGameTests();

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_recipes", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void ingredientsTeachRecipes(GameTestHelper helper) {
    test.ingredientsTeachRecipes(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_dimension", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void dimensionExists(GameTestHelper helper) {
    test.dimensionExists(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_portal", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void portalFrameLights(GameTestHelper helper) {
    test.portalFrameLights(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_portal", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void portalGoesOutWhenFrameBreaks(GameTestHelper helper) {
    test.portalGoesOutWhenFrameBreaks(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_portal", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void portalFillsFrameHoldingTallSeagrass(GameTestHelper helper) {
    test.portalFillsFrameHoldingTallSeagrass(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_portal", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void frameRefusalTellsPlayerWhatItNeeds(GameTestHelper helper) {
    test.frameRefusalTellsPlayerWhatItNeeds(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_portal", timeoutTicks = 2000)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 2000, environment = "duskward_test:portal")
  *///?}
  public void arrivalPortalGoesOutAndRestores(GameTestHelper helper) {
    test.arrivalPortalGoesOutAndRestores(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_arrival", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void arrivalPlatformIsBuilt(GameTestHelper helper) {
    test.arrivalPlatformIsBuilt(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_arrival", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void arrivalColumnFindsDryLand(GameTestHelper helper) {
    test.arrivalColumnFindsDryLand(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_arrival", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void arrivalColumnStaysInsideWorldBorder(GameTestHelper helper) {
    test.arrivalColumnStaysInsideWorldBorder(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_sleep", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void sleepInDuskwardKeepsSpawnButNotNight(GameTestHelper helper) {
    test.sleepInDuskwardKeepsSpawnButNotNight(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_simultaneous_arrival", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void simultaneousArrivalPlacesPlayersApart(GameTestHelper helper) {
    test.simultaneousArrivalPlacesPlayersApart(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_return_landing", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void returnLandingFindsSupportedFloor(GameTestHelper helper) {
    test.returnLandingFindsSupportedFloor(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_spawner", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void spawnerScalesAndDawnClears(GameTestHelper helper) {
    test.spawnerScalesAndDawnClears(helper);
  }

  //? if <=1.20.1 {
  /*@GameTest(template = EMPTY_STRUCTURE, batch = "duskward_cave", timeoutTicks = 100)
  *///?} elif <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_cave", timeoutTicks = 100, skyAccess = true)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default", skyAccess = true)
  *///?}
  public void waveSpawnsUnderTheRoof(GameTestHelper helper) {
    test.waveSpawnsUnderTheRoof(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_wave_limits", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void wavesKeepToTheirNearbyLimits(GameTestHelper helper) {
    test.wavesKeepToTheirNearbyLimits(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_streak", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void streakTracksNightsAndLeavingResets(GameTestHelper helper) {
    test.streakTracksNightsAndLeavingResets(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_spectator", timeoutTicks = 2000)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 2000, environment = "duskward_test:spectator")
  *///?}
  public void spectatorForfeitsNightWithoutLosingStreak(GameTestHelper helper) {
    test.spectatorForfeitsNightWithoutLosingStreak(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_disconnect", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void disconnectRemovesParticipantAndKeepsCompletedNights(GameTestHelper helper) {
    test.disconnectRemovesParticipantAndKeepsCompletedNights(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_blocks", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void duskslateBuildingSetCraftsAndRegisters(GameTestHelper helper) {
    test.duskslateBuildingSetCraftsAndRegisters(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_late_mobs", timeoutTicks = 2000)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 2000, environment = "duskward_test:late_mobs")
  *///?}
  public void lateMobsSpawnAndBonusLootDrops(GameTestHelper helper) {
    test.lateMobsSpawnAndBonusLootDrops(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_bossbar", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void nightBossBarTracksNightAndClears(GameTestHelper helper) {
    test.nightBossBarTracksNightAndClears(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_advancements", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void advancementsLoadAndAwardWithStreaks(GameTestHelper helper) {
    test.advancementsLoadAndAwardWithStreaks(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_death", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void deathOnDawnTickDoesNotAwardAnotherNight(GameTestHelper helper) {
    test.deathOnDawnTickDoesNotAwardAnotherNight(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_lantern", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void minedDawnLanternKeepsItsCharge(GameTestHelper helper) {
    test.minedDawnLanternKeepsItsCharge(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_lantern_burn", timeoutTicks = 1400)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 1400, environment = "duskward_test:lantern_burn")
  *///?}
  public void movingADawnLanternDoesNotDelayItsBurn(GameTestHelper helper) {
    test.movingADawnLanternDoesNotDelayItsBurn(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_lantern", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void dawnLanternChargesDrainsAndWards(GameTestHelper helper) {
    test.dawnLanternChargesDrainsAndWards(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_waystone", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void waystoneBuildsFloorAndLightsLantern(GameTestHelper helper) {
    test.waystoneBuildsFloorAndLightsLantern(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_wraith", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void duskwraithSpawnsBlindsAndDropsEssence(GameTestHelper helper) {
    test.duskwraithSpawnsBlindsAndDropsEssence(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_wraith_ward", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void chargedDawnLanternWardsNewDarkness(GameTestHelper helper) {
    test.chargedDawnLanternWardsNewDarkness(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_wraith_walls", timeoutTicks = 2000)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 2000, environment = "duskward_test:wraith_walls")
  *///?}
  public void duskwraithPassesThroughWalls(GameTestHelper helper) {
    test.duskwraithPassesThroughWalls(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_wraith_prey", timeoutTicks = 2000)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 2000, environment = "duskward_test:wraith_prey")
  *///?}
  public void duskwraithKeepsToItsPrey(GameTestHelper helper) {
    test.duskwraithKeepsToItsPrey(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_idle_wraith", timeoutTicks = 2000)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 2000, environment = "duskward_test:idle_wraith")
  *///?}
  public void idlePlayerIsFoundByDuskwraith(GameTestHelper helper) {
    test.idlePlayerIsFoundByDuskwraith(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_gloamhound", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void gloamhoundSlowsAndDropsLoot(GameTestHelper helper) {
    test.gloamhoundSlowsAndDropsLoot(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_look", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void dimensionHasItsOwnSurface(GameTestHelper helper) {
    test.dimensionHasItsOwnSurface(helper);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE, batch = "duskward_look", timeoutTicks = 100)
  //?} else {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "duskward_test:default")
  *///?}
  public void duskbloomGrowsOnlyOnTurf(GameTestHelper helper) {
    test.duskbloomGrowsOnlyOnTurf(helper);
  }
}
