package dev.cjber.duskward.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DuskwardConfigTest {
  @Test
  void legacyConfigIsMovedWhenNewOneIsMissing(@TempDir Path dir) throws IOException {
    Files.writeString(dir.resolve("nightward.json"), "{\"baseSpawnCap\": 3}");
    DuskwardConfig.migrateLegacyFile(dir);
    Assertions.assertFalse(Files.exists(dir.resolve("nightward.json")));
    Assertions.assertEquals(
        "{\"baseSpawnCap\": 3}", Files.readString(dir.resolve("duskward.json")));
  }

  @Test
  void existingConfigIsNotOverwritten(@TempDir Path dir) throws IOException {
    Files.writeString(dir.resolve("nightward.json"), "old");
    Files.writeString(dir.resolve("duskward.json"), "new");
    DuskwardConfig.migrateLegacyFile(dir);
    Assertions.assertEquals("new", Files.readString(dir.resolve("duskward.json")));
    Assertions.assertTrue(Files.exists(dir.resolve("nightward.json")));
  }

  @Test
  void defaultsSurviveClamping() {
    DuskwardConfig config = new DuskwardConfig();
    config.clamp();
    Assertions.assertTrue(config.showBossBar);
    Assertions.assertEquals(0.08, config.bonusDropBaseChance, 1.0E-9);
    Assertions.assertEquals(0.04, config.bonusDropChancePerNight, 1.0E-9);
    Assertions.assertEquals(12, config.baseSpawnCap);
    Assertions.assertEquals(200, config.killProgressTicks);
    Assertions.assertEquals(900, config.idleWraithTicks);
    Assertions.assertEquals(80, config.maxSpawnCap);
    Assertions.assertEquals(1, config.extraSpawnsPerCycle);
    Assertions.assertEquals(0.50, config.bonusDropMaxChance, 1.0E-9);
    Assertions.assertTrue(config.lanternWardsDarkness);
  }

  @Test
  void invalidValuesAreClamped() {
    DuskwardConfig config = new DuskwardConfig();
    config.portalWaitTicks = 0;
    config.idleWraithTicks = 30000;
    config.baseSpawnCap = 500;
    config.maxSpawnCap = 10;
    config.maxNearbyRanged = -1;
    config.maxNearbyWraiths = 500;
    config.healthPerNight = Double.NaN;
    config.damagePerNight = -5.0;
    config.spawnMinRadius = 70;
    config.spawnMaxRadius = 2;
    config.bonusDropBaseChance = 2.0;
    config.bonusDropChancePerNight = -1.0;
    config.bonusDropMaxChance = 3.0;
    config.extraSpawnsPerCycle = -1;
    config.clamp();
    Assertions.assertEquals(1, config.portalWaitTicks);
    Assertions.assertEquals(24000, config.idleWraithTicks);
    Assertions.assertEquals(200, config.baseSpawnCap);
    Assertions.assertEquals(config.baseSpawnCap, config.maxSpawnCap);
    Assertions.assertEquals(0, config.maxNearbyRanged);
    Assertions.assertEquals(200, config.maxNearbyWraiths);
    Assertions.assertEquals(0.15, config.healthPerNight, 1.0E-9);
    Assertions.assertEquals(0.0, config.damagePerNight, 1.0E-9);
    Assertions.assertEquals(64, config.spawnMinRadius);
    Assertions.assertEquals(64, config.spawnMaxRadius);
    Assertions.assertEquals(1.0, config.bonusDropBaseChance, 1.0E-9);
    Assertions.assertEquals(0.0, config.bonusDropChancePerNight, 1.0E-9);
    Assertions.assertEquals(1.0, config.bonusDropMaxChance, 1.0E-9);
    Assertions.assertEquals(0, config.extraSpawnsPerCycle);
  }
}
