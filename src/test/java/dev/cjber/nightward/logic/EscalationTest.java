package dev.cjber.nightward.logic;

import dev.cjber.nightward.config.NightwardConfig;
import dev.cjber.nightward.logic.Escalation.MobKind;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class EscalationTest {
  private static NightwardConfig config() {
    return new NightwardConfig();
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
    Assertions.assertTrue(Escalation.unlockedMobs(5).contains(MobKind.ENDERMAN));
    Assertions.assertTrue(Escalation.unlockedMobs(7).contains(MobKind.BLAZE));
    Assertions.assertTrue(Escalation.unlockedMobs(9).contains(MobKind.WITHER_SKELETON));
    Assertions.assertEquals(MobKind.values().length, Escalation.unlockedMobs(9).size());
  }

  @Test
  void spawnRateRisesAndClamps() {
    NightwardConfig config = config();
    int night1 = Escalation.spawnIntervalTicks(1, config);
    int night2 = Escalation.spawnIntervalTicks(2, config);
    Assertions.assertTrue(night2 < night1);
    Assertions.assertEquals(
        config.minSpawnIntervalTicks, Escalation.spawnIntervalTicks(50, config));
    Assertions.assertEquals(1, Escalation.spawnsPerCycle(1, config));
    Assertions.assertTrue(Escalation.spawnsPerCycle(4, config) > 1);
    Assertions.assertEquals(config.maxSpawnsPerCycle, Escalation.spawnsPerCycle(100, config));
  }

  @Test
  void mobCapRisesAndClamps() {
    NightwardConfig config = config();
    int night1 = Escalation.mobCap(1, config);
    int night2 = Escalation.mobCap(2, config);
    Assertions.assertEquals(config.baseSpawnCap, night1);
    Assertions.assertEquals(config.baseSpawnCap + config.spawnCapPerNight, night2);
    Assertions.assertEquals(config.maxSpawnCap, Escalation.mobCap(1000, config));
  }

  @Test
  void statsRiseAndClamp() {
    NightwardConfig config = config();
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
    Assertions.assertEquals(4, Escalation.gearTier(8));
    Assertions.assertEquals(0.0F, Escalation.equipmentChance(1));
    Assertions.assertTrue(Escalation.equipmentChance(2) > 0.0F);
    Assertions.assertEquals(0.85F, Escalation.equipmentChance(50), 1.0E-6);
  }
}
