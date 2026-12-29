package dev.cjber.duskward.gametest.forge;

import dev.cjber.duskward.gametest.DuskwardGameTests;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@PrefixGameTestTemplate(false)
public final class ForgeGameTests {
  private final DuskwardGameTests test = new DuskwardGameTests();

  @GameTest(template = "empty", batch = "duskward_recipes", timeoutTicks = 100)
  public void ingredientsTeachRecipes(GameTestHelper helper) {
    test.ingredientsTeachRecipes(helper);
  }

  @GameTest(template = "empty", batch = "duskward_dimension", timeoutTicks = 100)
  public void dimensionExists(GameTestHelper helper) {
    test.dimensionExists(helper);
  }

  @GameTest(template = "empty", batch = "duskward_portal", timeoutTicks = 100)
  public void portalFrameLights(GameTestHelper helper) {
    test.portalFrameLights(helper);
  }

  @GameTest(template = "empty", batch = "duskward_portal", timeoutTicks = 100)
  public void portalGoesOutWhenFrameBreaks(GameTestHelper helper) {
    test.portalGoesOutWhenFrameBreaks(helper);
  }

  @GameTest(template = "empty", batch = "duskward_portal", timeoutTicks = 100)
  public void portalFillsFrameHoldingTallSeagrass(GameTestHelper helper) {
    test.portalFillsFrameHoldingTallSeagrass(helper);
  }

  @GameTest(template = "empty", batch = "duskward_portal", timeoutTicks = 100)
  public void frameRefusalTellsPlayerWhatItNeeds(GameTestHelper helper) {
    test.frameRefusalTellsPlayerWhatItNeeds(helper);
  }

  @GameTest(template = "empty", batch = "duskward_portal", timeoutTicks = 2000)
  public void arrivalPortalGoesOutAndRestores(GameTestHelper helper) {
    test.arrivalPortalGoesOutAndRestores(helper);
  }

  @GameTest(template = "empty", batch = "duskward_arrival", timeoutTicks = 100)
  public void arrivalPlatformIsBuilt(GameTestHelper helper) {
    test.arrivalPlatformIsBuilt(helper);
  }

  @GameTest(template = "empty", batch = "duskward_arrival", timeoutTicks = 100)
  public void arrivalColumnFindsDryLand(GameTestHelper helper) {
    test.arrivalColumnFindsDryLand(helper);
  }

  @GameTest(template = "empty", batch = "duskward_arrival", timeoutTicks = 100)
  public void arrivalColumnStaysInsideWorldBorder(GameTestHelper helper) {
    test.arrivalColumnStaysInsideWorldBorder(helper);
  }

  @GameTest(template = "empty", batch = "duskward_sleep", timeoutTicks = 100)
  public void sleepInDuskwardKeepsSpawnButNotNight(GameTestHelper helper) {
    test.sleepInDuskwardKeepsSpawnButNotNight(helper);
  }

  @GameTest(template = "empty", batch = "duskward_simultaneous_arrival", timeoutTicks = 100)
  public void simultaneousArrivalPlacesPlayersApart(GameTestHelper helper) {
    test.simultaneousArrivalPlacesPlayersApart(helper);
  }

  @GameTest(template = "empty", batch = "duskward_return_landing", timeoutTicks = 100)
  public void returnLandingFindsSupportedFloor(GameTestHelper helper) {
    test.returnLandingFindsSupportedFloor(helper);
  }

  @GameTest(template = "empty", batch = "duskward_spawner", timeoutTicks = 100)
  public void spawnerScalesAndDawnClears(GameTestHelper helper) {
    test.spawnerScalesAndDawnClears(helper);
  }

  @GameTest(template = "empty", batch = "duskward_cave", timeoutTicks = 100)
  public void waveSpawnsUnderTheRoof(GameTestHelper helper) {
    test.waveSpawnsUnderTheRoof(helper);
  }

  @GameTest(template = "empty", batch = "duskward_wave_limits", timeoutTicks = 100)
  public void wavesKeepToTheirNearbyLimits(GameTestHelper helper) {
    test.wavesKeepToTheirNearbyLimits(helper);
  }

  @GameTest(template = "empty", batch = "duskward_streak", timeoutTicks = 100)
  public void streakTracksNightsAndLeavingResets(GameTestHelper helper) {
    AtomicBoolean cancelled = new AtomicBoolean();
    Consumer<LivingDropsEvent> cancelDrops =
        event -> {
          event.setCanceled(true);
          cancelled.set(event.isCanceled());
        };
    var events = MinecraftForge.EVENT_BUS;
    events.addListener(EventPriority.HIGHEST, cancelDrops);
    try {
      test.streakTracksNightsAndLeavingResets(helper);
    } finally {
      events.unregister(cancelDrops);
    }
    if (!cancelled.get()) {
      helper.fail("Expected the hostile's ordinary drops to be cancelled");
    }
  }

  @GameTest(template = "empty", batch = "duskward_spectator", timeoutTicks = 2000)
  public void spectatorForfeitsNightWithoutLosingStreak(GameTestHelper helper) {
    test.spectatorForfeitsNightWithoutLosingStreak(helper);
  }

  @GameTest(template = "empty", batch = "duskward_disconnect", timeoutTicks = 100)
  public void disconnectRemovesParticipantAndKeepsCompletedNights(GameTestHelper helper) {
    test.disconnectRemovesParticipantAndKeepsCompletedNights(helper);
  }

  @GameTest(template = "empty", batch = "duskward_blocks", timeoutTicks = 100)
  public void duskslateBuildingSetCraftsAndRegisters(GameTestHelper helper) {
    test.duskslateBuildingSetCraftsAndRegisters(helper);
  }

  @GameTest(template = "empty", batch = "duskward_late_mobs", timeoutTicks = 2000)
  public void lateMobsSpawnAndBonusLootDrops(GameTestHelper helper) {
    test.lateMobsSpawnAndBonusLootDrops(helper);
  }

  @GameTest(template = "empty", batch = "duskward_bossbar", timeoutTicks = 100)
  public void nightBossBarTracksNightAndClears(GameTestHelper helper) {
    test.nightBossBarTracksNightAndClears(helper);
  }

  @GameTest(template = "empty", batch = "duskward_advancements", timeoutTicks = 100)
  public void advancementsLoadAndAwardWithStreaks(GameTestHelper helper) {
    test.advancementsLoadAndAwardWithStreaks(helper);
  }

  @GameTest(template = "empty", batch = "duskward_death", timeoutTicks = 100)
  public void deathOnDawnTickDoesNotAwardAnotherNight(GameTestHelper helper) {
    test.deathOnDawnTickDoesNotAwardAnotherNight(helper);
  }

  @GameTest(template = "empty", batch = "duskward_lantern", timeoutTicks = 100)
  public void minedDawnLanternKeepsItsCharge(GameTestHelper helper) {
    test.minedDawnLanternKeepsItsCharge(helper);
  }

  @GameTest(template = "empty", batch = "duskward_lantern_burn", timeoutTicks = 1400)
  public void movingADawnLanternDoesNotDelayItsBurn(GameTestHelper helper) {
    test.movingADawnLanternDoesNotDelayItsBurn(helper);
  }

  @GameTest(template = "empty", batch = "duskward_lantern", timeoutTicks = 100)
  public void dawnLanternChargesDrainsAndWards(GameTestHelper helper) {
    test.dawnLanternChargesDrainsAndWards(helper);
  }

  @GameTest(template = "empty", batch = "duskward_waystone", timeoutTicks = 100)
  public void waystoneBuildsFloorAndLightsLantern(GameTestHelper helper) {
    test.waystoneBuildsFloorAndLightsLantern(helper);
  }

  @GameTest(template = "empty", batch = "duskward_wraith", timeoutTicks = 100)
  public void duskwraithSpawnsBlindsAndDropsEssence(GameTestHelper helper) {
    test.duskwraithSpawnsBlindsAndDropsEssence(helper);
  }

  @GameTest(template = "empty", batch = "duskward_wraith_ward", timeoutTicks = 100)
  public void chargedDawnLanternWardsNewDarkness(GameTestHelper helper) {
    test.chargedDawnLanternWardsNewDarkness(helper);
  }

  @GameTest(template = "empty", batch = "duskward_wraith_walls", timeoutTicks = 2000)
  public void duskwraithPassesThroughWalls(GameTestHelper helper) {
    test.duskwraithPassesThroughWalls(helper);
  }

  @GameTest(template = "empty", batch = "duskward_wraith_prey", timeoutTicks = 2000)
  public void duskwraithKeepsToItsPrey(GameTestHelper helper) {
    test.duskwraithKeepsToItsPrey(helper);
  }

  @GameTest(template = "empty", batch = "duskward_idle_wraith", timeoutTicks = 2000)
  public void idlePlayerIsFoundByDuskwraith(GameTestHelper helper) {
    test.idlePlayerIsFoundByDuskwraith(helper);
  }

  @GameTest(template = "empty", batch = "duskward_gloamhound", timeoutTicks = 100)
  public void gloamhoundSlowsAndDropsLoot(GameTestHelper helper) {
    test.gloamhoundSlowsAndDropsLoot(helper);
  }

  @GameTest(template = "empty", batch = "duskward_look", timeoutTicks = 100)
  public void dimensionHasItsOwnSurface(GameTestHelper helper) {
    test.dimensionHasItsOwnSurface(helper);
  }

  @GameTest(template = "empty", batch = "duskward_look", timeoutTicks = 100)
  public void duskbloomGrowsOnlyOnTurf(GameTestHelper helper) {
    test.duskbloomGrowsOnlyOnTurf(helper);
  }
}
