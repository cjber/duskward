package dev.cjber.duskward.logic;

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
  void chargeOnlyDrainsAtNight() {
    Assertions.assertEquals(5, Lantern.drain(5, false));
    Assertions.assertEquals(4, Lantern.drain(5, true));
    Assertions.assertEquals(0, Lantern.drain(0, true));
  }
}
