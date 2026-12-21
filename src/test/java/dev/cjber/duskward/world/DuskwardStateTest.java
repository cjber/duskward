package dev.cjber.duskward.world;

import java.util.List;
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

  @Test
  void disconnectFromRunningWorldForfeitsOnlyThisNight() {
    UUID player = UUID.randomUUID();
    UUID other = UUID.randomUUID();
    DuskwardState state = new DuskwardState();
    state.addNight(player);
    state.startNight(List.of(player, other));

    DuskwardTracker.onDisconnect(state, player, true);

    DuskwardState reloaded = DuskwardState.load(state.save(new net.minecraft.nbt.CompoundTag()));
    Assertions.assertFalse(reloaded.isParticipant(player));
    Assertions.assertTrue(reloaded.isParticipant(other));
    Assertions.assertEquals(1, reloaded.getNights(player));
    Assertions.assertEquals(1, reloaded.getBest(player));

    reloaded.startNight(List.of(player, other));
    Assertions.assertTrue(reloaded.isParticipant(player));
  }

  @Test
  void disconnectDuringWorldStopPreservesParticipantAcrossReload() {
    UUID player = UUID.randomUUID();
    DuskwardState state = new DuskwardState();
    state.startNight(List.of(player));

    DuskwardTracker.onDisconnect(state, player, false);

    DuskwardState reloaded = DuskwardState.load(state.save(new net.minecraft.nbt.CompoundTag()));
    Assertions.assertTrue(reloaded.isParticipant(player));
  }
}
