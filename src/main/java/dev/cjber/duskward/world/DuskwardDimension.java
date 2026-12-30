package dev.cjber.duskward.world;

import dev.cjber.duskward.Duskward;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Registry keys and dimension checks for the Duskward dimension. */
public final class DuskwardDimension {
  public static final ResourceKey<Level> LEVEL_KEY =
      ResourceKey.create(Registries.DIMENSION, Duskward.id("duskward"));

  private DuskwardDimension() {}

  public static boolean isDuskward(Level level) {
    return level.dimension().equals(LEVEL_KEY);
  }
}
