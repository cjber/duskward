package dev.cjber.duskward.world;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
//? if >=1.21 {
import net.minecraft.core.RegistryAccess;
//?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
//? if >=26.1 {
/*import net.minecraft.nbt.NbtIo;
*///?}
import net.minecraft.nbt.StringTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.Level;
//? if >=26.1 {
/*import net.minecraft.world.level.storage.SavedDataStorage;
*///?} else {
import net.minecraft.world.level.storage.DimensionDataStorage;
//?}
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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

  private static final UUID PLAYER = UUID.fromString("63c4c802-a20e-4436-bc9d-aba2022f2069");

  /** Opens the world's saved data as the server does, runs the edit and saves. */
  private static void play(Path world, Consumer<DuskwardState> edit) throws IOException {
    //? if >=26.1 {
    /*try (var storage = new SavedDataStorage(
        world.resolve("dimensions/minecraft/overworld/data"), DataFixers.getDataFixer(), RegistryAccess.EMPTY)) {
      edit.accept(DuskwardState.get(storage, world.resolve("data")));
    }
    *///?} else if >=1.21.11 {
    /*Path data = Files.createDirectories(world.resolve("data"));
    try (var storage = new DimensionDataStorage(data, DataFixers.getDataFixer(), RegistryAccess.EMPTY)) {
      edit.accept(DuskwardState.get(storage));
    }
    *///?} else {
    Path data = Files.createDirectories(world.resolve("data"));
    //? if >=1.21 {
    var storage = new DimensionDataStorage(data.toFile(), DataFixers.getDataFixer(), RegistryAccess.EMPTY);
    //?} else {
    /*var storage = new DimensionDataStorage(data.toFile(), DataFixers.getDataFixer());
    *///?}
    edit.accept(DuskwardState.get(storage));
    storage.save();
    //?}
  }

  private static void fill(DuskwardState state) {
    for (int night = 0; night < 7; night++) {
      state.addNight(PLAYER);
    }
    state.resetNights(PLAYER);
    state.addNight(PLAYER);
    state.setReturnPoint(PLAYER, Level.OVERWORLD, -14.75, 64, 20.5);
    state.setArrivalSurface(new BlockPos(5, 72, -1));
  }

  private static void assertFilled(DuskwardState state) {
    Assertions.assertEquals(1, state.getNights(PLAYER));
    Assertions.assertEquals(7, state.getBest(PLAYER));
    Assertions.assertEquals(
        new DuskwardState.ReturnPoint(Level.OVERWORLD, -14.75, 64, 20.5), state.getReturnPoint(PLAYER));
    Assertions.assertEquals(new BlockPos(5, 72, -1), state.getArrivalSurface());
  }

  @Test
  void stateSurvivesRestart(@TempDir Path world) throws IOException {
    play(world, DuskwardStateTest::fill);
    play(world, DuskwardStateTest::assertFilled);
  }

  //? if >=26.1 {
  /*@Test
  void upgradedWorldKeepsItsState(@TempDir Path world) throws IOException {
    DuskwardState old = new DuskwardState();
    fill(old);
    CompoundTag file = new CompoundTag();
    file.putInt("DataVersion", 3465);
    file.put("data", old.save(new CompoundTag()));
    Files.createDirectories(world.resolve("data"));
    NbtIo.writeCompressed(file, world.resolve("data/duskward_state.dat"));

    play(world, DuskwardStateTest::assertFilled);
    // The old file stays behind. Later sessions must read the new one.
    play(world, state -> state.addNight(PLAYER));
    play(world, state -> Assertions.assertEquals(2, state.getNights(PLAYER)));
  }

  @Test
  void unreadableOldStateStartsFresh(@TempDir Path world) throws IOException {
    Files.createDirectories(world.resolve("data"));
    Files.writeString(world.resolve("data/duskward_state.dat"), "not NBT");
    play(world, state -> Assertions.assertEquals(0, state.getBest(PLAYER)));
  }
  *///?}
}
