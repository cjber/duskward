package dev.cjber.duskward.world;

import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class DuskwardStateTest {
  @BeforeAll
  static void initializeRegistries() {
    SharedConstants.tryDetectVersion();
    Bootstrap.bootStrap();
  }

  @Test
  void readsFabric1201WorldData() {
    UUID id = UUID.fromString("63c4c802-a20e-4436-bc9d-aba2022f2069");
    CompoundTag data = new CompoundTag();
    for (String key : List.of("Nights", "Best", "Returns")) {
      CompoundTag entry = new CompoundTag();
      entry.putString("Id", id.toString());
      if (key.equals("Returns")) {
        entry.putString("Dimension", "minecraft:overworld");
        entry.putDouble("X", -14.75);
        entry.putDouble("Y", 64);
        entry.putDouble("Z", 20.5);
      } else {
        entry.putInt("Nights", key.equals("Best") ? 7 : 3);
      }
      ListTag entries = new ListTag();
      entries.add(entry);
      data.put(key, entries);
    }
    ListTag participants = new ListTag();
    participants.add(StringTag.valueOf(id.toString()));
    data.put("Participants", participants);
    CompoundTag arrival = new CompoundTag();
    arrival.putInt("X", 5);
    arrival.putInt("Y", 72);
    arrival.putInt("Z", -1);
    data.put("Arrival", arrival);
    data.putLong("HuntDay", 1L);
    data.putInt("HuntTicks", 80);

    DuskwardState state = DuskwardState.load(data);
    Assertions.assertEquals(3, state.getNights(id));
    Assertions.assertEquals(7, state.getBest(id));
    Assertions.assertTrue(state.isParticipant(id));
    Assertions.assertEquals(37080L, state.encounterTime(37000L));
    Assertions.assertEquals(new BlockPos(5, 72, -1), state.getArrivalSurface());
    DuskwardState.ReturnPoint point = state.getReturnPoint(id);
    Assertions.assertEquals("minecraft:overworld", point.dimension().location().toString());
    Assertions.assertEquals(-14.75, point.x());
    Assertions.assertEquals(64, point.y());
    Assertions.assertEquals(20.5, point.z());
  }

  @Test
  void huntProgressPersistsOnlyForThisNight() {
    DuskwardState state = new DuskwardState();
    state.recordKill(1000, 40);
    state.recordKill(13000, 0);
    Assertions.assertEquals(13000, state.encounterTime(13000));
    state.recordKill(13000, 40);
    state.recordKill(13020, 40);
    DuskwardState saved = DuskwardState.load(state.save(new CompoundTag()));
    Assertions.assertEquals(13100, saved.encounterTime(13020));
    Assertions.assertEquals(23000, saved.encounterTime(22999));
    Assertions.assertEquals(37000, saved.encounterTime(37000));
    Assertions.assertEquals(23000, saved.tickEncounter(22999));
    Assertions.assertEquals(23000, saved.tickEncounter(22900));
    saved.tickEncounter(1000);
    Assertions.assertEquals(22999, saved.tickEncounter(22999));
  }

  @Test
  void killProgressReturnsOnlyTicksSaved() {
    DuskwardState state = new DuskwardState();
    Assertions.assertEquals(0, state.recordKill(1000, 40));
    Assertions.assertEquals(0, state.recordKill(13000, 0));
    Assertions.assertEquals(0, state.recordKill(13000, -40));

    Assertions.assertEquals(10, state.recordKill(22990, 40));
    Assertions.assertEquals(23000, state.encounterTime(22990));
    Assertions.assertEquals(0, state.recordKill(22990, 40));

    Assertions.assertEquals(40, state.recordKill(37000, 40));
    Assertions.assertEquals(37040, state.encounterTime(37000));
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

    DuskwardState reloaded = DuskwardState.load(state.save(new CompoundTag()));
    Assertions.assertEquals(1, reloaded.getNights(player));
    Assertions.assertEquals(3, reloaded.getBest(player));
  }

  @Test
  void removingOneParticipantPersistsAcrossReload() {
    UUID player = UUID.randomUUID();
    UUID other = UUID.randomUUID();
    DuskwardState state = new DuskwardState();
    state.addNight(player);
    state.addNight(player);
    state.startNight(List.of(player, other));
    state.setDirty(false);
    Assertions.assertFalse(state.isDirty());

    state.removeParticipant(player);

    Assertions.assertTrue(state.isDirty());
    DuskwardState reloaded = DuskwardState.load(state.save(new CompoundTag()));
    Assertions.assertFalse(reloaded.isParticipant(player));
    Assertions.assertTrue(reloaded.isParticipant(other));
    Assertions.assertEquals(2, reloaded.getNights(player));
    Assertions.assertEquals(2, reloaded.getBest(player));
  }
}
