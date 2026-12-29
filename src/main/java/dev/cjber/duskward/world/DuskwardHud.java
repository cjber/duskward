package dev.cjber.duskward.world;

import dev.cjber.duskward.logic.Escalation;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;

/** Keeps the per-player night boss bar in sync with the Duskward's current night. */
public final class DuskwardHud {
  private static final Map<UUID, ServerBossEvent> BARS = new HashMap<>();

  private DuskwardHud() {}

  public static void update(
      ServerPlayer player, int night, boolean nightTime, long dayTime, boolean enabled) {
    UUID id = player.getUUID();
    ServerBossEvent bar = BARS.get(id);
    if (!enabled || !nightTime) {
      if (bar != null) {
        BARS.remove(id);
        bar.removeAllPlayers();
      }
      return;
    }
    if (bar == null) {
      bar =
          new ServerBossEvent(
              //? if >=26.1 {
              /*UUID.randomUUID(),
              *///?}
              Component.translatable("boss.duskward.night", night),
              BossEvent.BossBarColor.PURPLE,
              BossEvent.BossBarOverlay.PROGRESS);
      BARS.put(id, bar);
    }
    bar.setName(Component.translatable("boss.duskward.night", night));
    bar.setProgress(Escalation.nightRemainingFraction(dayTime));
    if (!bar.getPlayers().contains(player) && player.connection != null) {
      bar.addPlayer(player);
    }
  }

  public static void remove(ServerPlayer player) {
    ServerBossEvent bar = BARS.remove(player.getUUID());
    if (bar != null) {
      bar.removePlayer(player);
    }
  }

  public static boolean hasBar(UUID playerId) {
    return BARS.containsKey(playerId);
  }

  public static void clearAll() {
    for (ServerBossEvent bar : BARS.values()) {
      bar.removeAllPlayers();
    }
    BARS.clear();
  }
}
