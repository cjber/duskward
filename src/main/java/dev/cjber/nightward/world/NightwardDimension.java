package dev.cjber.nightward.world;

import dev.cjber.nightward.Nightward;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

/** Registry keys and dimension checks for the Nightward dimension. */
public final class NightwardDimension {
  public static final ResourceKey<Level> LEVEL_KEY =
      ResourceKey.create(Registries.DIMENSION, new ResourceLocation(Nightward.MOD_ID, "nightward"));
  public static final ResourceKey<DimensionType> TYPE_KEY =
      ResourceKey.create(
          Registries.DIMENSION_TYPE, new ResourceLocation(Nightward.MOD_ID, "nightward"));

  private NightwardDimension() {}

  public static boolean isNightward(Level level) {
    return level.dimension().equals(LEVEL_KEY);
  }
}
