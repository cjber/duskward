package dev.cjber.duskward.logic;

import dev.cjber.duskward.config.DuskwardConfig;

/** Pure rules for the Dawn Lantern: how its charge rises and falls and what area it protects. */
public final class Lantern {
  private Lantern() {}

  public static final int MAX_CHARGE = 15;

  /** How far above and below a lantern its ward reaches, in blocks. */
  public static final int WARD_HEIGHT = 6;

  public static int refuel(int charge, int added) {
    return Math.max(0, Math.min(MAX_CHARGE, charge + added));
  }

  /** The charge after one drain step: it only falls at night, and never below zero. */
  public static int drain(int charge, boolean night, long gameTime, int period) {
    return night && charge > 0 && gameTime % period == 0 ? charge - 1 : charge;
  }

  /**
   * The wait before a lantern next burns. Every lantern burns on the same multiples of the period,
   * so mining one and placing it again does not put the burn off.
   */
  public static int ticksUntilBurn(long gameTime, int period) {
    return period - (int) Math.floorMod(gameTime, (long) period);
  }

  /** Whether an active ward stops a new Duskwraith hit from applying Darkness. */
  public static boolean wardsDarkness(boolean nearChargedLantern, DuskwardConfig config) {
    return nearChargedLantern && config.lanternWardsDarkness;
  }
}
