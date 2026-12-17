package dev.cjber.duskward.world;

import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DuskwardStateTest {
  @Test
  void bestStreakSurvivesResetAndReload() {
    UUID player = UUID.randomUUID();
    DuskwardState state = new DuskwardState();
    state.addNight(player);
    state.addNight(player);
    state.addNight(player);
    state.resetNights(player);
    state.addNight(player);
    Assertions.assertEquals(1, state.getNights(player));
    Assertions.assertEquals(3, state.getBest(player));

    DuskwardState reloaded = DuskwardState.load(state.save(new net.minecraft.nbt.CompoundTag()));
    Assertions.assertEquals(1, reloaded.getNights(player));
    Assertions.assertEquals(3, reloaded.getBest(player));
  }
}
