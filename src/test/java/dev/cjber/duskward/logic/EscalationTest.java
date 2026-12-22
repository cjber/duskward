package dev.cjber.duskward.logic;

import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.logic.Escalation.MobGroup;
import dev.cjber.duskward.logic.Escalation.MobKind;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class EscalationTest {
  private static DuskwardConfig config() {
    return new DuskwardConfig();
  }

  @Test
  void nightNumberStartsAtOne() {
    Assertions.assertEquals(1, Escalation.nightNumber(0));
    Assertions.assertEquals(3, Escalation.nightNumber(2));
    Assertions.assertEquals(1, Escalation.nightNumber(-5));
  }

  @Test
  void nightTimeMatchesVanillaNight() {
    Assertions.assertFalse(Escalation.isNightTime(0));
    Assertions.assertFalse(Escalation.isNightTime(12999));
    Assertions.assertTrue(Escalation.isNightTime(13000));
    Assertions.assertTrue(Escalation.isNightTime(22999));
    Assertions.assertFalse(Escalation.isNightTime(23000));
    Assertions.assertFalse(Escalation.isNightTime(24000));
    Assertions.assertTrue(Escalation.isNightTime(13000 + 24000L));
  }

  @Test
  void transitionsDetectBoundaries() {
    Assertions.assertTrue(Escalation.nightJustFell(false, true));
    Assertions.assertFalse(Escalation.nightJustFell(true, true));
    Assertions.assertTrue(Escalation.dawnJustBroke(true, false));
    Assertions.assertFalse(Escalation.dawnJustBroke(false, false));
  }

  @Test
  void mobsUnlockAsNightsPass() {
    List<MobKind> first = Escalation.unlockedMobs(1);
    Assertions.assertTrue(first.contains(MobKind.ZOMBIE));
    Assertions.assertTrue(first.contains(MobKind.SKELETON));
    Assertions.assertTrue(first.contains(MobKind.SPIDER));
    Assertions.assertFalse(first.contains(MobKind.CREEPER));

    Assertions.assertTrue(Escalation.unlockedMobs(2).contains(MobKind.CREEPER));
    Assertions.assertTrue(Escalation.unlockedMobs(4).contains(MobKind.WITCH));
    Assertions.assertTrue(Escalation.unlockedMobs(4).contains(MobKind.DUSKWRAITH));
    Assertions.assertFalse(Escalation.unlockedMobs(3).contains(MobKind.DUSKWRAITH));
    Assertions.assertTrue(Escalation.unlockedMobs(5).contains(MobKind.ENDERMAN));
    Assertions.assertTrue(Escalation.unlockedMobs(6).contains(MobKind.PHANTOM));
    Assertions.assertTrue(Escalation.unlockedMobs(7).contains(MobKind.BLAZE));
    Assertions.assertTrue(Escalation.unlockedMobs(8).contains(MobKind.PILLAGER));
    Assertions.assertTrue(Escalation.unlockedMobs(9).contains(MobKind.WITHER_SKELETON));
    Assertions.assertTrue(Escalation.unlockedMobs(11).contains(MobKind.EVOKER));
    Assertions.assertEquals(MobKind.values().length, Escalation.unlockedMobs(11).size());
  }

  @Test
  void nightFractionFallsFromDuskToDawn() {
    Assertions.assertEquals(0.0F, Escalation.nightRemainingFraction(1000), 1.0E-6F);
    Assertions.assertEquals(1.0F, Escalation.nightRemainingFraction(13000), 1.0E-6F);
    Assertions.assertEquals(0.5F, Escalation.nightRemainingFraction(18000), 1.0E-6F);
    Assertions.assertTrue(Escalation.nightRemainingFraction(22999) > 0.0F);
    Assertions.assertEquals(0.0F, Escalation.nightRemainingFraction(23000), 1.0E-6F);
    Assertions.assertEquals(0.5F, Escalation.nightRemainingFraction(18000 + 24000L), 1.0E-6F);
  }

  @Test
  void bonusDropChanceRisesAndClamps() {
    DuskwardConfig config = config();
    Assertions.assertEquals(
        config.bonusDropBaseChance, Escalation.bonusDropChance(1, config), 1.0E-6F);
    Assertions.assertTrue(
        Escalation.bonusDropChance(5, config) > Escalation.bonusDropChance(1, config));
    Assertions.assertEquals(
        config.bonusDropMaxChance, Escalation.bonusDropChance(1000, config), 1.0E-6F);
  }

  @Test
  void spawnRateRisesAndClamps() {
    DuskwardConfig config = config();
    int night1 = Escalation.spawnIntervalTicks(1, config);
    int night2 = Escalation.spawnIntervalTicks(2, config);
    Assertions.assertTrue(night2 < night1);
    Assertions.assertEquals(
        config.minSpawnIntervalTicks, Escalation.spawnIntervalTicks(50, config));
    Assertions.assertEquals(2, Escalation.spawnsPerCycle(1, config));
    Assertions.assertEquals(3, Escalation.spawnsPerCycle(4, config));
    Assertions.assertEquals(4, Escalation.spawnsPerCycle(7, config));
    config.extraSpawnsPerCycle = 0;
    Assertions.assertEquals(1, Escalation.spawnsPerCycle(1, config));
    Assertions.assertEquals(config.maxSpawnsPerCycle, Escalation.spawnsPerCycle(100, config));
  }

  @Test
  void mobCapRisesAndClamps() {
    DuskwardConfig config = config();
    int night1 = Escalation.mobCap(1, config);
    int night2 = Escalation.mobCap(2, config);
    Assertions.assertEquals(config.baseSpawnCap, night1);
    Assertions.assertEquals(config.baseSpawnCap + config.spawnCapPerNight, night2);
    Assertions.assertEquals(config.maxSpawnCap, Escalation.mobCap(1000, config));
  }

  @Test
  void statsRiseAndClamp() {
    DuskwardConfig config = config();
    Assertions.assertEquals(1.0, Escalation.healthMultiplier(1, config));
    Assertions.assertEquals(
        1.0 + config.healthPerNight, Escalation.healthMultiplier(2, config), 1.0E-9);
    Assertions.assertEquals(
        config.maxHealthMultiplier, Escalation.healthMultiplier(1000, config), 1.0E-9);
    Assertions.assertEquals(0.0F, Escalation.damageBonus(1, config));
    Assertions.assertTrue(Escalation.damageBonus(2, config) > 0.0F);
    Assertions.assertEquals(config.maxDamageBonus, Escalation.damageBonus(1000, config), 1.0E-4);
    Assertions.assertEquals(0.0, Escalation.speedBonus(1, config), 1.0E-9);
    Assertions.assertEquals(config.maxSpeedBonus, Escalation.speedBonus(1000, config), 1.0E-9);
  }

  @Test
  void gearUnlocksByNight() {
    Assertions.assertEquals(0, Escalation.gearTier(1));
    Assertions.assertEquals(1, Escalation.gearTier(2));
    Assertions.assertEquals(2, Escalation.gearTier(4));
    Assertions.assertEquals(3, Escalation.gearTier(6));
    Assertions.assertEquals(3, Escalation.gearTier(8));
    Assertions.assertEquals(0.0F, Escalation.equipmentChance(1));
    Assertions.assertTrue(Escalation.equipmentChance(2) > 0.0F);
    Assertions.assertEquals(0.85F, Escalation.equipmentChance(50), 1.0E-6);
  }

  @Test
  void spawnPoolDropsOnlyTheGroupsAtTheirLimit() {
    DuskwardConfig config = config();
    int ranged = config.maxNearbyRanged;
    int wraiths = config.maxNearbyWraiths;
    Assertions.assertEquals(
        Escalation.spawnPool(11), Escalation.spawnPool(11, ranged - 1, wraiths - 1, config));
    Assertions.assertEquals(
        Set.of(MobGroup.MELEE, MobGroup.WRAITH),
        groups(Escalation.spawnPool(11, ranged, 0, config)));
    Assertions.assertEquals(
        Set.of(MobGroup.MELEE, MobGroup.RANGED),
        groups(Escalation.spawnPool(11, 0, wraiths, config)));
    Assertions.assertEquals(
        Set.of(MobGroup.MELEE), groups(Escalation.spawnPool(11, ranged + 1, wraiths + 1, config)));
  }

  private static Set<MobGroup> groups(List<MobKind> pool) {
    return pool.stream().map(MobKind::group).collect(Collectors.toSet());
  }

  @Test
  void idleWraithVisitGrowsUpToTheMobCap() {
    DuskwardConfig config = config();
    int cap = Escalation.mobCap(1, config);
    Assertions.assertEquals(1, Escalation.idleWraithsForVisit(1, 1, 0, config));
    Assertions.assertEquals(3, Escalation.idleWraithsForVisit(3, 1, 0, config));
    Assertions.assertEquals(3, Escalation.idleWraithsForVisit(1, 7, 0, config));
    Assertions.assertEquals(2, Escalation.idleWraithsForVisit(3, 1, cap - 2, config));
    Assertions.assertEquals(1, Escalation.idleWraithsForVisit(3, 1, cap + 4, config));
  }

  @Test
  void ownMobsUnlockEarlyAndCarryTheSpawnPool() {
    Assertions.assertFalse(Escalation.unlockedMobs(1).contains(MobKind.GLOAMHOUND));
    Assertions.assertTrue(Escalation.unlockedMobs(2).contains(MobKind.GLOAMHOUND));
    Assertions.assertTrue(MobKind.GLOAMHOUND.weight() > MobKind.ZOMBIE.weight());
    Assertions.assertTrue(MobKind.DUSKWRAITH.weight() > MobKind.ZOMBIE.weight());
    for (int night = 4; night <= 11; night++) {
      var pool = Escalation.spawnPool(night);
      long own = pool.stream().filter(kind -> kind.weight() > 1).count();
      Assertions.assertTrue(own * 2 > pool.size(), "own mobs are most of night " + night);
    }
  }
}
