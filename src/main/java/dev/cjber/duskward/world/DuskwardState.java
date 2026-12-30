package dev.cjber.duskward.world;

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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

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

  //? if >=1.21.11 {
  /*private static final com.mojang.serialization.Codec<DuskwardState> CODEC =
      CompoundTag.CODEC.xmap(DuskwardState::load, state -> state.save(new CompoundTag()));
  *///?}
  // Vanilla cannot read a type without a data fixer; only the loaders patch that. Command storage holds
  // free-form NBT, so its fixer leaves this state as it is.
  //? if >=26.1 {
  /*private static final net.minecraft.world.level.saveddata.SavedDataType<DuskwardState> TYPE =
      new net.minecraft.world.level.saveddata.SavedDataType<>(
          dev.cjber.duskward.Duskward.id(DATA_NAME),
          DuskwardState::new,
          CODEC,
          net.minecraft.util.datafix.DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
  *///?} else if >=1.21.11 {
  /*private static final net.minecraft.world.level.saveddata.SavedDataType<DuskwardState> TYPE =
      new net.minecraft.world.level.saveddata.SavedDataType<>(
          DATA_NAME,
          DuskwardState::new,
          CODEC,
          net.minecraft.util.datafix.DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
  *///?} else if >=1.21 {
  private static final SavedData.Factory<DuskwardState> TYPE =
      new SavedData.Factory<>(
          DuskwardState::new,
          (tag, registries) -> load(tag),
          net.minecraft.util.datafix.DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
  //?}

  public static DuskwardState get(MinecraftServer server) {
    //? if >=26.1 {
    /*return get(
        server.overworld().getDataStorage(),
        server.getWorldPath(net.minecraft.world.level.storage.LevelResource.DATA));
    *///?} else {
    return get(server.overworld().getDataStorage());
    //?}
  }

  //? if >=26.1 {
  /*static DuskwardState get(
      net.minecraft.world.level.storage.SavedDataStorage storage, java.nio.file.Path legacyDataDir) {
    DuskwardState existing = storage.get(TYPE);
    if (existing != null) {
      return existing;
    }
    java.nio.file.Path legacy = legacyDataDir.resolve(DATA_NAME + ".dat");
    DuskwardState state = java.nio.file.Files.isRegularFile(legacy) ? readLegacy(legacy) : null;
    if (state == null) {
      state = new DuskwardState();
    }
    storage.set(TYPE, state);
    return state;
  }

  private static DuskwardState readLegacy(java.nio.file.Path file) {
    try {
      CompoundTag root =
          net.minecraft.nbt.NbtIo.readCompressed(
              file, net.minecraft.nbt.NbtAccounter.unlimitedHeap());
      if (root.get("data") instanceof CompoundTag data) {
        return load(data);
      }
      dev.cjber.duskward.Duskward.LOGGER.error(
          "Legacy Duskward state {} is missing a compound 'data' tag", file);
    } catch (Exception e) {
      dev.cjber.duskward.Duskward.LOGGER.error(
          "Failed to read legacy Duskward state from {}", file, e);
    }
    return null;
  }
  *///?} else {
  static DuskwardState get(net.minecraft.world.level.storage.DimensionDataStorage storage) {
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
