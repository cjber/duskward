package dev.cjber.duskward.registry;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.world.feature.SpireFeature;
import dev.cjber.duskward.world.feature.WaystoneFeature;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.Feature;
//? if >=26.1 {
/*import com.mojang.serialization.MapCodec;
*///?} else {
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
//?}

/** The world features the Duskward biome places, found in data/duskward/worldgen. */
public final class ModFeatures {
  private ModFeatures() {}

  //? if >=26.1 {
  /*public static final Feature WAYSTONE = new WaystoneFeature();

  public static void register(BiConsumer<ResourceLocation, MapCodec<? extends Feature>> registry) {
    registry.accept(Duskward.id("waystone"), WAYSTONE.codec());
    registry.accept(Duskward.id("spire"), new SpireFeature().codec());
  }
  *///?} else {
  public static Feature<NoneFeatureConfiguration> WAYSTONE;

  public static void register(BiConsumer<ResourceLocation, Feature<?>> registry) {
    WAYSTONE = new WaystoneFeature(NoneFeatureConfiguration.CODEC);
    registry.accept(Duskward.id("waystone"), WAYSTONE);
    registry.accept(Duskward.id("spire"), new SpireFeature(NoneFeatureConfiguration.CODEC));
  }
  //?}
}
