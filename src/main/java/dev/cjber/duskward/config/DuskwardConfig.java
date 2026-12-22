package dev.cjber.duskward.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dev.cjber.duskward.Duskward;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Saved settings for Duskward. Every field has a default and is clamped on load, so the mod works
 * with no config file and a hand-edited file cannot break the rules.
 */
public final class DuskwardConfig {
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  static final String FILE_NAME = "duskward.json";
  private static final String LEGACY_FILE_NAME = "nightward.json";

  public int portalWaitTicks = 60;
  public int portalCooldownTicks = 100;
  public int killProgressTicks = 200;
  public int idleWraithTicks = 900;
  public int baseSpawnCap = 12;
  public int spawnCapPerNight = 6;
  public int maxSpawnCap = 80;
  public int maxNearbyRanged = 3;
  public int maxNearbyWraiths = 3;
  public int spawnCapRadius = 48;
  public int baseSpawnIntervalTicks = 140;
  public int spawnIntervalStepTicks = 15;
  public int minSpawnIntervalTicks = 20;
  public int maxSpawnsPerCycle = 4;
  public int extraSpawnsPerCycle = 1;
  public double healthPerNight = 0.05;
  public double maxHealthMultiplier = 4.0;
  public double damagePerNight = 0.25;
  public double maxDamageBonus = 6.0;
  public double speedPerNight = 0.012;
  public double maxSpeedBonus = 0.10;
  public int spawnMinRadius = 12;
  public int spawnMaxRadius = 32;
  public boolean showBossBar = true;
  public double bonusDropBaseChance = 0.08;
  public double bonusDropChancePerNight = 0.04;
  public double bonusDropMaxChance = 0.50;
  public int lanternRadius = 12;
  public int lanternTicksPerCharge = 640;
  public int essenceCharge = 8;
  public boolean lanternWardsDarkness = true;

  private static volatile DuskwardConfig active = new DuskwardConfig();

  /** The settings the running game loaded, or the defaults before any are loaded. */
  public static DuskwardConfig active() {
    return active;
  }

  public static DuskwardConfig load() {
    Path dir = FabricLoader.getInstance().getConfigDir();
    migrateLegacyFile(dir);
    Path path = dir.resolve(FILE_NAME);
    if (!Files.exists(path)) {
      DuskwardConfig config = new DuskwardConfig();
      save(path, config);
      active = config;
      return config;
    }
    try (Reader reader = Files.newBufferedReader(path)) {
      DuskwardConfig loaded = GSON.fromJson(reader, DuskwardConfig.class);
      DuskwardConfig config = loaded != null ? loaded : new DuskwardConfig();
      config.clamp();
      save(path, config);
      active = config;
      return config;
    } catch (IOException | JsonParseException e) {
      Duskward.LOGGER.warn("Could not read {}, using defaults without overwriting", path, e);
      return new DuskwardConfig();
    }
  }

  /** Moves the config from the mod's former name so existing settings carry over. */
  static void migrateLegacyFile(Path dir) {
    Path legacy = dir.resolve(LEGACY_FILE_NAME);
    Path current = dir.resolve(FILE_NAME);
    if (Files.exists(legacy) && !Files.exists(current)) {
      try {
        Files.move(legacy, current);
      } catch (IOException e) {
        Duskward.LOGGER.warn("Could not move {} to {}", legacy, current, e);
      }
    }
  }

  void clamp() {
    portalWaitTicks = clamp(portalWaitTicks, 1, 600);
    portalCooldownTicks = clamp(portalCooldownTicks, 0, 1200);
    killProgressTicks = clamp(killProgressTicks, 0, 10000);
    idleWraithTicks = clamp(idleWraithTicks, 0, 24000);
    baseSpawnCap = clamp(baseSpawnCap, 0, 200);
    spawnCapPerNight = clamp(spawnCapPerNight, 0, 100);
    maxSpawnCap = clamp(maxSpawnCap, baseSpawnCap, 500);
    maxNearbyRanged = clamp(maxNearbyRanged, 0, 200);
    maxNearbyWraiths = clamp(maxNearbyWraiths, 0, 200);
    spawnCapRadius = clamp(spawnCapRadius, 8, 128);
    baseSpawnIntervalTicks = clamp(baseSpawnIntervalTicks, 1, 12000);
    spawnIntervalStepTicks = clamp(spawnIntervalStepTicks, 0, 1000);
    minSpawnIntervalTicks = clamp(minSpawnIntervalTicks, 1, baseSpawnIntervalTicks);
    maxSpawnsPerCycle = clamp(maxSpawnsPerCycle, 1, 20);
    extraSpawnsPerCycle = clamp(extraSpawnsPerCycle, 0, 20);
    healthPerNight = clampDouble(healthPerNight, 0.0, 5.0, 0.05);
    maxHealthMultiplier = clampDouble(maxHealthMultiplier, 1.0, 20.0, 4.0);
    damagePerNight = clampDouble(damagePerNight, 0.0, 5.0, 0.25);
    maxDamageBonus = clampDouble(maxDamageBonus, 0.0, 30.0, 6.0);
    speedPerNight = clampDouble(speedPerNight, 0.0, 1.0, 0.012);
    maxSpeedBonus = clampDouble(maxSpeedBonus, 0.0, 2.0, 0.10);
    spawnMinRadius = clamp(spawnMinRadius, 1, 64);
    if (spawnMaxRadius < spawnMinRadius) {
      spawnMaxRadius = spawnMinRadius;
    } else {
      spawnMaxRadius = clamp(spawnMaxRadius, 1, 96);
    }
    bonusDropBaseChance = clampDouble(bonusDropBaseChance, 0.0, 1.0, 0.08);
    bonusDropChancePerNight = clampDouble(bonusDropChancePerNight, 0.0, 1.0, 0.04);
    bonusDropMaxChance = clampDouble(bonusDropMaxChance, 0.0, 1.0, 0.50);
    lanternRadius = clamp(lanternRadius, 1, 32);
    lanternTicksPerCharge = clamp(lanternTicksPerCharge, 20, 12000);
    essenceCharge = clamp(essenceCharge, 1, 15);
  }

  private static int clamp(int value, int min, int max) {
    return Math.max(min, Math.min(max, value));
  }

  private static double clampDouble(double value, double min, double max, double fallback) {
    if (!Double.isFinite(value)) {
      return fallback;
    }
    return Math.max(min, Math.min(max, value));
  }

  private static void save(Path path, DuskwardConfig config) {
    try {
      if (path.getParent() != null) {
        Files.createDirectories(path.getParent());
      }
      try (Writer writer = Files.newBufferedWriter(path)) {
        GSON.toJson(config, writer);
      }
    } catch (IOException e) {
      Duskward.LOGGER.warn("Could not write {}", path, e);
    }
  }
}
