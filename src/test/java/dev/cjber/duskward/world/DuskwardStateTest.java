package dev.cjber.duskward.world;

import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DuskwardStateTest {
  @Test
  void huntProgressPersistsOnlyForThisNight() {
    DuskwardState state = new DuskwardState();
    state.recordKill(1000, 40);
    state.recordKill(13000, 0);
    Assertions.assertEquals(13000, state.encounterTime(13000));
    state.recordKill(13000, 40);
    state.recordKill(13020, 40);
    DuskwardState saved = DuskwardState.load(state.save(new net.minecraft.nbt.CompoundTag()));
    Assertions.assertEquals(13100, saved.encounterTime(13020));
    Assertions.assertEquals(23000, saved.encounterTime(22999));
    Assertions.assertEquals(37000, saved.encounterTime(37000));
    Assertions.assertEquals(23000, saved.tickEncounter(22999));
    Assertions.assertEquals(23000, saved.tickEncounter(22900));
    saved.tickEncounter(1000);
    Assertions.assertEquals(22999, saved.tickEncounter(22999));
  }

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
