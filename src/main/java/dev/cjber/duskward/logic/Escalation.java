package dev.cjber.duskward.logic;

import dev.cjber.duskward.config.DuskwardConfig;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure rules for how the Duskward escalates. A player's first night is night 1, and each night
 * survived raises the night number by one.
 */
public final class Escalation {
  private Escalation() {}

  public static final long NIGHT_START = 13000L;
  public static final long NIGHT_END = 23000L;

  public enum MobKind {
    ZOMBIE(1),
    SKELETON(1),
    SPIDER(1),
    CREEPER(2),
    HUSK(3),
    WITCH(4),
    DUSKWRAITH(4),
    ENDERMAN(5),
    PHANTOM(6),
    BLAZE(7),
    PILLAGER(8),
    WITHER_SKELETON(9),
    EVOKER(11);

    private final int unlockNight;

    MobKind(int unlockNight) {
      this.unlockNight = unlockNight;
    }

    public int unlockNight() {
      return unlockNight;
    }
  }

  public static int nightNumber(int nightsSurvived) {
    return Math.max(0, nightsSurvived) + 1;
  }

  public static boolean isNightTime(long dayTime) {
    long time = Math.floorMod(dayTime, 24000L);
    return time >= NIGHT_START && time < NIGHT_END;
  }

  /** Fraction of the night still remaining: 1 at dusk, falling to 0 at dawn. */
  public static float nightRemainingFraction(long dayTime) {
    long time = Math.floorMod(dayTime, 24000L);
    if (time < NIGHT_START || time >= NIGHT_END) {
      return 0.0F;
    }
    return 1.0F - (float) (time - NIGHT_START) / (float) (NIGHT_END - NIGHT_START);
  }

  public static boolean nightJustFell(boolean wasNight, boolean isNight) {
    return !wasNight && isNight;
  }

  public static boolean dawnJustBroke(boolean wasNight, boolean isNight) {
    return wasNight && !isNight;
  }

  public static List<MobKind> unlockedMobs(int night) {
    int clamped = Math.max(1, night);
    List<MobKind> mobs = new ArrayList<>();
    for (MobKind kind : MobKind.values()) {
      if (clamped >= kind.unlockNight()) {
        mobs.add(kind);
      }
    }
    return mobs;
  }

  public static int spawnIntervalTicks(int night, DuskwardConfig config) {
    int steps = Math.max(0, night - 1);
    int interval = config.baseSpawnIntervalTicks - config.spawnIntervalStepTicks * steps;
    return Math.max(config.minSpawnIntervalTicks, interval);
  }

  public static int spawnsPerCycle(int night, DuskwardConfig config) {
    int extra = Math.max(0, night - 1) / 3;
    return Math.min(config.maxSpawnsPerCycle, 1 + extra);
  }

  public static int mobCap(int night, DuskwardConfig config) {
    int cap = config.baseSpawnCap + config.spawnCapPerNight * Math.max(0, night - 1);
    return Math.min(config.maxSpawnCap, cap);
  }

  public static double healthMultiplier(int night, DuskwardConfig config) {
    double multiplier = 1.0 + config.healthPerNight * Math.max(0, night - 1);
    return Math.min(config.maxHealthMultiplier, multiplier);
  }

  public static float damageBonus(int night, DuskwardConfig config) {
    double bonus = config.damagePerNight * Math.max(0, night - 1);
    return (float) Math.min(config.maxDamageBonus, bonus);
  }

  public static double speedBonus(int night, DuskwardConfig config) {
    double bonus = config.speedPerNight * Math.max(0, night - 1);
    return Math.min(config.maxSpeedBonus, bonus);
  }

  /** Gear tier: 0 none, 1 leather and stone, 2 iron, 3 diamond. */
  public static int gearTier(int night) {
    if (night >= 6) {
      return 3;
    }
    if (night >= 4) {
      return 2;
    }
    if (night >= 2) {
      return 1;
    }
    return 0;
  }

  public static float equipmentChance(int night) {
    if (gearTier(night) == 0) {
      return 0.0F;
    }
    return Math.min(0.85F, 0.15F + 0.08F * (night - 2));
  }

  public static float bonusDropChance(int night, DuskwardConfig config) {
    double chance =
        config.bonusDropBaseChance + config.bonusDropChancePerNight * Math.max(0, night - 1);
    return (float) Math.min(config.bonusDropMaxChance, Math.max(0.0, chance));
  }
}
