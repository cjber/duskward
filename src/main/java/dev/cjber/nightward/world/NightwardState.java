package dev.cjber.nightward.world;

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
public final class NightwardState extends SavedData {
  private static final String DATA_NAME = "nightward_state";

  private final Map<UUID, Integer> nights = new HashMap<>();
  private final Map<UUID, ReturnPoint> returnPoints = new HashMap<>();
  private final Set<UUID> nightParticipants = new HashSet<>();
  private BlockPos arrivalSurface;

  public record ReturnPoint(ResourceKey<Level> dimension, double x, double y, double z) {}

  public static NightwardState get(MinecraftServer server) {
    return server
        .overworld()
        .getDataStorage()
        .computeIfAbsent(NightwardState::load, NightwardState::new, DATA_NAME);
  }

  public static NightwardState load(CompoundTag tag) {
    NightwardState state = new NightwardState();
    ListTag nightList = tag.getList("Nights", Tag.TAG_COMPOUND);
    for (int i = 0; i < nightList.size(); i++) {
      CompoundTag entry = nightList.getCompound(i);
      UUID id = parseUuid(entry.getString("Id"));
      if (id != null) {
        state.nights.put(id, Math.max(0, entry.getInt("Nights")));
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
    return tag;
  }

  public int getNights(UUID playerId) {
    return nights.getOrDefault(playerId, 0);
  }

  public int addNight(UUID playerId) {
    int total = getNights(playerId) + 1;
    nights.put(playerId, total);
    setDirty();
    return total;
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
