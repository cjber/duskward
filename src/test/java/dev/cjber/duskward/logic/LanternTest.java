package dev.cjber.duskward.logic;

import dev.cjber.duskward.config.DuskwardConfig;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class LanternTest {
  @Test
  void refuelStopsAtTheMaximumAndNeverGoesNegative() {
    Assertions.assertEquals(8, Lantern.refuel(0, 8));
    Assertions.assertEquals(Lantern.MAX_CHARGE, Lantern.refuel(10, 8));
    Assertions.assertEquals(0, Lantern.refuel(2, -9));
  }

  @Test
  void chargeOnlyDrainsAtNightOnTheSharedTick() {
    Assertions.assertEquals(5, Lantern.drain(5, false, 640, 640));
    Assertions.assertEquals(5, Lantern.drain(5, true, 639, 640));
    Assertions.assertEquals(4, Lantern.drain(5, true, 640, 640));
    Assertions.assertEquals(0, Lantern.drain(0, true, 640, 640));
  }

  @Test
  void burnsFallOnSharedMultiplesOfThePeriod() {
    Assertions.assertEquals(640, Lantern.ticksUntilBurn(0, 640));
    Assertions.assertEquals(1, Lantern.ticksUntilBurn(639, 640));
    Assertions.assertEquals(640, Lantern.ticksUntilBurn(1280, 640));
  }

  @Test
  void chargedLanternWardsDarknessWhenEnabled() {
    DuskwardConfig config = new DuskwardConfig();
    Assertions.assertTrue(Lantern.wardsDarkness(true, config));
    Assertions.assertFalse(Lantern.wardsDarkness(false, config));
    config.lanternWardsDarkness = false;
    Assertions.assertFalse(Lantern.wardsDarkness(true, config));
  }
}
