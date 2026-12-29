package dev.cjber.duskward.world;

//? if >=26.1 {
/*import dev.cjber.duskward.Duskward;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.dimension.DimensionType;
*///?}
import dev.cjber.duskward.logic.Escalation;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
//? if >=1.21 {
import net.minecraft.util.datafix.DataFixTypes;
//?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
//? if >=26.1 {
/*import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;
*///?} else {
import net.minecraft.world.level.storage.DimensionDataStorage;
//?}

/** Persistent per-player night streaks, return points and the arrival platform location. */
public final class DuskwardState extends SavedData {
  private static final String DATA_NAME = "duskward_state";

  private final Map<UUID, Integer> nights = new HashMap<>();
  private final Map<UUID, Integer> best = new HashMap<>();
  private final Map<UUID, ReturnPoint> returnPoints = new HashMap<>();
  private final Set<UUID> nightParticipants = new HashSet<>();
  private BlockPos arrivalSurface;
  private long huntDay;
  private int huntTicks;

  //? if >=26.1 {
  /*private boolean inMemoryOnly;

  @Override
  public void setDirty(boolean dirty) {
    super.setDirty(dirty && !inMemoryOnly);
  }

  *///?}
  /** Only the encounter advances. The sky and other dimensions keep vanilla time. */
  public long encounterTime(long time) {
    if (huntDay != Math.floorDiv(time, 24000L) || !Escalation.isNightTime(time)) {
      return time;
    }
    return time + Math.min(huntTicks, Escalation.NIGHT_END - Math.floorMod(time, 24000L));
  }

  public long tickEncounter(long time) {
    // Keep the early finish latched until real daylight, even across a server restart.
    if (huntTicks != 0
        && (!Escalation.isNightTime(time) || huntDay != Math.floorDiv(time, 24000L))) {
      huntTicks = 0;
      setDirty();
    }
    long adjusted = encounterTime(time);
    int duration = (int) (Escalation.NIGHT_END - Escalation.NIGHT_START);
    if (huntTicks > 0
        && huntTicks < duration
        && Escalation.isNightTime(time)
        && !Escalation.isNightTime(adjusted)) {
      huntTicks = duration;
      setDirty();
    }
    return adjusted;
  }

  public int recordKill(long time, int ticks) {
    if (ticks <= 0 || !Escalation.isNightTime(encounterTime(time))) {
      return 0;
    }
    long before = encounterTime(time);
    long day = Math.floorDiv(time, 24000L);
    huntTicks = (day == huntDay ? huntTicks : 0) + ticks;
    huntDay = day;
    setDirty();
    return (int) (encounterTime(time) - before);
  }

  public record ReturnPoint(ResourceKey<Level> dimension, double x, double y, double z) {}

  //? if >=1.21 {
  // Vanilla requires a non-null type. Command storage leaves custom NBT untouched.
  private static final DataFixTypes FIX_TYPE = DataFixTypes.SAVED_DATA_COMMAND_STORAGE;
  //?}
  //? if >=1.21.11 {
  /*private static final com.mojang.serialization.Codec<DuskwardState> CODEC =
      CompoundTag.CODEC.xmap(DuskwardState::load, state -> state.save(new CompoundTag()));
  *///?}
  //? if >=26.1 {
  /*private static final net.minecraft.world.level.saveddata.SavedDataType<DuskwardState> TYPE =
      new net.minecraft.world.level.saveddata.SavedDataType<>(
          Duskward.id(DATA_NAME), DuskwardState::new, CODEC, FIX_TYPE);
  *///?} else if >=1.21.11 {
  /*private static final net.minecraft.world.level.saveddata.SavedDataType<DuskwardState> TYPE =
      new net.minecraft.world.level.saveddata.SavedDataType<>(
          DATA_NAME, DuskwardState::new, CODEC, FIX_TYPE);
  *///?} else if >=1.21 {
  private static final SavedData.Factory<DuskwardState> TYPE =
      new SavedData.Factory<>(DuskwardState::new, (tag, registries) -> load(tag), FIX_TYPE);
  //?}

  public static DuskwardState get(MinecraftServer server) {
    var storage = server.overworld().getDataStorage();
    //? if >=26.1 {
    /*return get(storage, server.getWorldPath(LevelResource.ROOT));
    *///?} else {
    return get(storage);
    //?}
  }

  //? if >=26.1 {
  /*static DuskwardState get(SavedDataStorage storage, Path world) {
    DuskwardState state = storage.get(TYPE);
    if (state != null) {
      return state;
    }

    // SavedDataStorage also returns null after a read error. Never replace that file.
    Path data = DimensionType.getStorageFolder(Level.OVERWORLD, world).resolve("data");
    Path current = TYPE.id().withSuffix(".dat").resolveAgainst(data);
    if (!Files.notExists(current, LinkOption.NOFOLLOW_LINKS)) {
      return unreadable(storage, current, null);
    }

    Path legacy = world.resolve("data").resolve(DATA_NAME + ".dat");
    if (Files.notExists(legacy, LinkOption.NOFOLLOW_LINKS)) {
      return storage.computeIfAbsent(TYPE);
    }
    try {
      CompoundTag root = NbtIo.readCompressed(legacy, NbtAccounter.unlimitedHeap());
      if (!(root.get("data") instanceof CompoundTag saved)) {
        throw new IOException("Missing Duskward data compound");
      }
      state = load(saved);
    } catch (IOException | RuntimeException e) {
      return unreadable(storage, legacy, e);
    }
    storage.set(TYPE, state);
    return state;
  }

  private static DuskwardState unreadable(SavedDataStorage storage, Path file, Exception cause) {
    Duskward.LOGGER.warn(
        "Could not read Duskward progress from {}. Progress will not be saved until you repair the file and restart.",
        file, cause);
    DuskwardState state = new DuskwardState();
    state.inMemoryOnly = true;
    storage.set(TYPE, state);
    return state;
  }
  *///?} else {
  static DuskwardState get(DimensionDataStorage storage) {
    //? if >=1.21.11 {
    /*return storage.computeIfAbsent(TYPE);
    *///?} else if >=1.21 {
    return storage.computeIfAbsent(TYPE, DATA_NAME);
    //?} else {
    /*return storage.computeIfAbsent(DuskwardState::load, DuskwardState::new, DATA_NAME);
    *///?}
  }
  //?}

  private static Iterable<Tag> list(CompoundTag tag, String key) {
    return tag.get(key) instanceof ListTag entries ? entries : java.util.List.of();
  }

  private static String text(Tag tag) {
    //? if >=1.21.11 {
    /*return tag instanceof StringTag string ? string.value() : "";
    *///?} else {
    return tag instanceof StringTag string ? string.getAsString() : "";
    //?}
  }

  private static Number number(CompoundTag tag, String key) {
    if (!(tag.get(key) instanceof NumericTag value)) {
      return 0;
    }
    //? if >=1.21.11 {
    /*return value.box();
    *///?} else {
    return value.getAsNumber();
    //?}
  }

  private static void readStreaks(CompoundTag tag, String key, Map<UUID, Integer> target) {
    for (Tag value : list(tag, key)) {
      if (value instanceof CompoundTag entry) {
        UUID id = parseUuid(text(entry.get("Id")));
        if (id != null) {
          target.put(id, Math.max(0, number(entry, "Nights").intValue()));
        }
      }
    }
  }

  public static DuskwardState load(CompoundTag tag) {
    DuskwardState state = new DuskwardState();
    readStreaks(tag, "Nights", state.nights);
    readStreaks(tag, "Best", state.best);
    for (Tag value : list(tag, "Returns")) {
      if (!(value instanceof CompoundTag entry)) {
        continue;
      }
      UUID id = parseUuid(text(entry.get("Id")));
      ResourceLocation dimensionId = ResourceLocation.tryParse(text(entry.get("Dimension")));
      if (id != null && dimensionId != null) {
        state.returnPoints.put(
            id,
            new ReturnPoint(
                ResourceKey.create(Registries.DIMENSION, dimensionId),
                number(entry, "X").doubleValue(),
                number(entry, "Y").doubleValue(),
                number(entry, "Z").doubleValue()));
      }
    }
    for (Tag value : list(tag, "Participants")) {
      UUID id = parseUuid(text(value));
      if (id != null) {
        state.nightParticipants.add(id);
      }
    }
    if (tag.get("Arrival") instanceof CompoundTag arrival) {
      state.arrivalSurface = new BlockPos(
          number(arrival, "X").intValue(), number(arrival, "Y").intValue(), number(arrival, "Z").intValue());
    }
    state.huntDay = number(tag, "HuntDay").longValue();
    state.huntTicks = Math.max(0, number(tag, "HuntTicks").intValue());
    return state;
  }

  //? if <=1.20.1 {
  /*@Override
  *///?} else if <1.21.11 {
  @Override
  public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
    return save(tag);
  }

  //?}
  public CompoundTag save(CompoundTag tag) {
    ListTag nightList = new ListTag();
    for (Map.Entry<UUID, Integer> entry : nights.entrySet()) {
      if (entry.getValue() <= 0) {
        continue;
      }
      CompoundTag item = new CompoundTag();
      item.putString("Id", entry.getKey().toString());
      item.putInt("Nights", entry.getValue());
      nightList.add(item);
    }
    tag.put("Nights", nightList);

    ListTag bestList = new ListTag();
    for (Map.Entry<UUID, Integer> entry : best.entrySet()) {
      CompoundTag item = new CompoundTag();
      item.putString("Id", entry.getKey().toString());
      item.putInt("Nights", entry.getValue());
      bestList.add(item);
    }
    tag.put("Best", bestList);

    ListTag returnList = new ListTag();
    for (Map.Entry<UUID, ReturnPoint> entry : returnPoints.entrySet()) {
      ReturnPoint point = entry.getValue();
      CompoundTag item = new CompoundTag();
      item.putString("Id", entry.getKey().toString());
      item.putString("Dimension", point.dimension().location().toString());
      item.putDouble("X", point.x());
      item.putDouble("Y", point.y());
      item.putDouble("Z", point.z());
      returnList.add(item);
    }
    tag.put("Returns", returnList);

    ListTag participantList = new ListTag();
    for (UUID id : nightParticipants) {
      participantList.add(StringTag.valueOf(id.toString()));
    }
    tag.put("Participants", participantList);

    if (arrivalSurface != null) {
      CompoundTag arrival = new CompoundTag();
      arrival.putInt("X", arrivalSurface.getX());
      arrival.putInt("Y", arrivalSurface.getY());
      arrival.putInt("Z", arrivalSurface.getZ());
      tag.put("Arrival", arrival);
    }
    tag.putLong("HuntDay", huntDay);
    tag.putInt("HuntTicks", huntTicks);
    return tag;
  }

  public int getNights(UUID playerId) {
    return nights.getOrDefault(playerId, 0);
  }

  public int addNight(UUID playerId) {
    int total = getNights(playerId) + 1;
    nights.put(playerId, total);
    if (total > getBest(playerId)) {
      best.put(playerId, total);
    }
    setDirty();
    return total;
  }

  /** The longest streak this player has ever reached; it survives resets. */
  public int getBest(UUID playerId) {
    return best.getOrDefault(playerId, 0);
  }

  public int resetNights(UUID playerId) {
    Integer old = nights.remove(playerId);
    if (old != null && old > 0) {
      setDirty();
      return old;
    }
    return 0;
  }

  public void startNight(Collection<UUID> players) {
    nightParticipants.clear();
    nightParticipants.addAll(players);
    setDirty();
  }

  public boolean isParticipant(UUID playerId) {
    return nightParticipants.contains(playerId);
  }

  public void removeParticipant(UUID playerId) {
    if (nightParticipants.remove(playerId)) {
      setDirty();
    }
  }

  public void clearParticipants() {
    if (!nightParticipants.isEmpty()) {
      nightParticipants.clear();
      setDirty();
    }
  }

  public void setReturnPoint(
      UUID entityId, ResourceKey<Level> dimension, double x, double y, double z) {
    returnPoints.put(entityId, new ReturnPoint(dimension, x, y, z));
    setDirty();
  }

  public ReturnPoint getReturnPoint(UUID entityId) {
    return returnPoints.get(entityId);
  }

  public BlockPos getArrivalSurface() {
    return arrivalSurface;
  }

  public void setArrivalSurface(BlockPos arrivalSurface) {
    this.arrivalSurface = arrivalSurface;
    setDirty();
  }

  private static UUID parseUuid(String value) {
    try {
      return UUID.fromString(value);
    } catch (IllegalArgumentException e) {
      return null;
    }
  }
}
