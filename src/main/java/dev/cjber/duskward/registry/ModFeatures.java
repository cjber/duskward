package dev.cjber.duskward.registry;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.world.feature.SpireFeature;
import dev.cjber.duskward.world.feature.WaystoneFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** The world features the Duskward biome places, found in data/duskward/worldgen. */
public final class ModFeatures {
  public static final Feature<NoneFeatureConfiguration> WAYSTONE =
      register("waystone", new WaystoneFeature(NoneFeatureConfiguration.CODEC));
  public static final Feature<NoneFeatureConfiguration> SPIRE =
      register("spire", new SpireFeature(NoneFeatureConfiguration.CODEC));

  private ModFeatures() {}

  private static <T extends Feature<?>> T register(String name, T feature) {
    return Registry.register(
        BuiltInRegistries.FEATURE, new ResourceLocation(Duskward.MOD_ID, name), feature);
  }

  public static void init() {}
}
