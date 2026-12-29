package dev.cjber.duskward.world;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.datafix.DataFixers;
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
  private static final UUID PLAYER = UUID.fromString("63c4c802-a20e-4436-bc9d-aba2022f2069");

  @BeforeAll
  static void initializeRegistries() {
    SharedConstants.tryDetectVersion();
    Bootstrap.bootStrap();
  }

  // Written by Duskward 1.2.0 with Minecraft 1.20.1 SavedData.save(File).
  private static Path installSave(Path world) throws IOException {
    Path file = Files.createDirectories(world.resolve("data")).resolve("duskward_state.dat");
    try (var input = DuskwardStateTest.class.getResourceAsStream("/1.20.1/duskward_state.dat")) {
      Files.copy(input, file);
    }
    return file;
  }

  @Test
  void readsFabric1201WorldData(@TempDir Path world) throws IOException {
    Path legacy = installSave(world);
    //? if >=26.1 {
    /*byte[] backup = Files.readAllBytes(legacy);
    try (var storage = openStorage(world)) {
      DuskwardState state = DuskwardState.get(storage, world);
      assertProgress(state);
      Assertions.assertSame(state, DuskwardState.get(storage, world));
    }
    Assertions.assertTrue(Files.exists(world.resolve(CURRENT)));
    try (var storage = openStorage(world)) {
      DuskwardState state = DuskwardState.get(storage, world);
      assertProgress(state);
      state.addNight(PLAYER);
    }
    try (var storage = openStorage(world)) {
      Assertions.assertEquals(4, DuskwardState.get(storage, world).getNights(PLAYER));
    }
    Assertions.assertArrayEquals(backup, Files.readAllBytes(legacy));
    *///?} else if >=1.21.11 {
    /*try (var storage = new DimensionDataStorage(
        legacy.getParent(), DataFixers.getDataFixer(), net.minecraft.core.RegistryAccess.EMPTY)) {
      assertProgress(DuskwardState.get(storage));
    }
    *///?} else if >=1.21 {
    var storage = new DimensionDataStorage(
        legacy.getParent().toFile(), DataFixers.getDataFixer(), net.minecraft.core.RegistryAccess.EMPTY);
    assertProgress(DuskwardState.get(storage));
    //?} else {
    /*var storage = new DimensionDataStorage(legacy.getParent().toFile(), DataFixers.getDataFixer());
    assertProgress(DuskwardState.get(storage));
    *///?}
  }

  private static void assertProgress(DuskwardState state) {
    Assertions.assertEquals(3, state.getNights(PLAYER));
    Assertions.assertEquals(7, state.getBest(PLAYER));
    Assertions.assertTrue(state.isParticipant(PLAYER));
    Assertions.assertEquals(37080L, state.encounterTime(37000L));
    Assertions.assertEquals(new BlockPos(5, 72, -1), state.getArrivalSurface());
    DuskwardState.ReturnPoint point = state.getReturnPoint(PLAYER);
    Assertions.assertEquals("minecraft:overworld", point.dimension().location().toString());
    Assertions.assertEquals(-14.75, point.x());
    Assertions.assertEquals(64, point.y());
    Assertions.assertEquals(20.5, point.z());
  }

  //? if >=26.1 {
  /*private static final String DATA = "dimensions/minecraft/overworld/data";
  private static final String CURRENT = DATA + "/duskward/duskward_state.dat";

  private static SavedDataStorage openStorage(Path world) throws IOException {
    return new SavedDataStorage(
        Files.createDirectories(world.resolve(DATA)), DataFixers.getDataFixer(),
        net.minecraft.core.RegistryAccess.EMPTY);
  }

  @Test
  void unreadableCurrentSaveIsNeverReplaced(@TempDir Path world) throws IOException {
    installSave(world);
    Path current = world.resolve(CURRENT);
    Files.createDirectories(current.getParent());
    Files.writeString(current, "damaged");
    assertProgressStaysInMemory(world);
    Assertions.assertEquals("damaged", Files.readString(current));
  }

  @Test
  void unreadableBackupRemainsAvailableForRecovery(@TempDir Path world) throws IOException {
    Path legacy = installSave(world);
    Files.writeString(legacy, "damaged");
    assertProgressStaysInMemory(world);
    Assertions.assertEquals("damaged", Files.readString(legacy));
    Assertions.assertFalse(Files.exists(world.resolve(CURRENT)));
  }

  private static void assertProgressStaysInMemory(Path world) throws IOException {
    try (var storage = openStorage(world)) {
      DuskwardState state = DuskwardState.get(storage, world);
      Assertions.assertEquals(1, state.addNight(PLAYER));
      Assertions.assertEquals(1, DuskwardState.get(storage, world).getNights(PLAYER));
    }
  }
  *///?}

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
