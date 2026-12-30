package dev.cjber.duskward.world;

import dev.cjber.duskward.Duskward;
import net.minecraft.server.level.ServerPlayer;

/** Grants the mod's advancements from server-side milestones. */
public final class DuskwardAdvancements {
  public static final String ROOT = "root";
  public static final String LIGHT_THE_WAY = "light_the_way";
  public static final String DUSKSLATE = "duskslate";
  public static final String FIRST_DAWN = "first_dawn";
  public static final String ONE_WEEK = "one_week";
  public static final String TWO_WEEKS = "two_weeks";

  private DuskwardAdvancements() {}

  public static void award(ServerPlayer player, String path) {
    var server = player.level().getServer();
    if (server == null) {
      return;
    }
    //? if <=1.20.1 {
    /*var advancement = server.getAdvancements().getAdvancement(Duskward.id(path));
    *///?} else {
    var advancement = server.getAdvancements().get(Duskward.id(path));
    //?}
    if (advancement != null) {
      player.getAdvancements().award(advancement, "done");
    }
  }
}
