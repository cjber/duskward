package dev.cjber.duskward.world;

import dev.cjber.duskward.Duskward;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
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
    if (player.getServer() == null) {
      return;
    }
    Advancement advancement =
        player
            .getServer()
            .getAdvancements()
            .getAdvancement(new ResourceLocation(Duskward.MOD_ID, path));
    if (advancement != null) {
      player.getAdvancements().award(advancement, "done");
    }
  }
}
