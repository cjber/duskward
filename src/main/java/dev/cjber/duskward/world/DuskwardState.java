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

  public static DuskwardState get(MinecraftServer server) {
    return server
        .overworld()
        .getDataStorage()
        .computeIfAbsent(DuskwardState::load, DuskwardState::new, DATA_NAME);
  }

  public static DuskwardState load(CompoundTag tag) {
    DuskwardState state = new DuskwardState();
    ListTag nightList = tag.getList("Nights", Tag.TAG_COMPOUND);
    for (int i = 0; i < nightList.size(); i++) {
      CompoundTag entry = nightList.getCompound(i);
      UUID id = parseUuid(entry.getString("Id"));
      if (id != null) {
        state.nights.put(id, Math.max(0, entry.getInt("Nights")));
      }
    }
    ListTag bestList = tag.getList("Best", Tag.TAG_COMPOUND);
    for (int i = 0; i < bestList.size(); i++) {
      CompoundTag entry = bestList.getCompound(i);
      UUID id = parseUuid(entry.getString("Id"));
      if (id != null) {
        state.best.put(id, Math.max(0, entry.getInt("Nights")));
      }
    }
    ListTag returnList = tag.getList("Returns", Tag.TAG_COMPOUND);
    for (int i = 0; i < returnList.size(); i++) {
      CompoundTag entry = returnList.getCompound(i);
      UUID id = parseUuid(entry.getString("Id"));
      ResourceLocation dimensionId = ResourceLocation.tryParse(entry.getString("Dimension"));
      if (id != null && dimensionId != null) {
        state.returnPoints.put(
            id,
            new ReturnPoint(
                ResourceKey.create(Registries.DIMENSION, dimensionId),
                entry.getDouble("X"),
                entry.getDouble("Y"),
                entry.getDouble("Z")));
      }
    }
    ListTag participantList = tag.getList("Participants", Tag.TAG_STRING);
    for (int i = 0; i < participantList.size(); i++) {
      UUID id = parseUuid(participantList.getString(i));
      if (id != null) {
        state.nightParticipants.add(id);
      }
    }
    if (tag.contains("Arrival", Tag.TAG_COMPOUND)) {
      CompoundTag arrival = tag.getCompound("Arrival");
      state.arrivalSurface =
          new BlockPos(arrival.getInt("X"), arrival.getInt("Y"), arrival.getInt("Z"));
    }
    state.huntDay = tag.getLong("HuntDay");
    state.huntTicks = Math.max(0, tag.getInt("HuntTicks"));
    return state;
  }

  @Override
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
