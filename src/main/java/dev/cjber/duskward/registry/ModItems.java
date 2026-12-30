package dev.cjber.duskward.registry;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.item.DawnLanternItem;
import dev.cjber.duskward.item.NightEmberItem;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

public final class ModItems {
  public static Item DUSKSLATE;
  public static Item DUSKSLATE_STAIRS;
  public static Item DUSKSLATE_SLAB;
  public static Item DUSKSLATE_WALL;
  public static Item NIGHT_EMBER;
  public static Item DAWN_LANTERN;
  public static Item DUSK_ESSENCE;
  public static Item GLOAM_TURF;
  public static Item DUSKBLOOM;

  private ModItems() {}

  public static void register(BiConsumer<ResourceLocation, Item> registry) {
    DUSKSLATE = new BlockItem(ModBlocks.DUSKSLATE, blockProperties("duskslate"));
    registry.accept(Duskward.id("duskslate"), DUSKSLATE);
    DUSKSLATE_STAIRS = new BlockItem(ModBlocks.DUSKSLATE_STAIRS, blockProperties("duskslate_stairs"));
    registry.accept(Duskward.id("duskslate_stairs"), DUSKSLATE_STAIRS);
    DUSKSLATE_SLAB = new BlockItem(ModBlocks.DUSKSLATE_SLAB, blockProperties("duskslate_slab"));
    registry.accept(Duskward.id("duskslate_slab"), DUSKSLATE_SLAB);
    DUSKSLATE_WALL = new BlockItem(ModBlocks.DUSKSLATE_WALL, blockProperties("duskslate_wall"));
    registry.accept(Duskward.id("duskslate_wall"), DUSKSLATE_WALL);
    NIGHT_EMBER = new NightEmberItem(properties("night_ember").stacksTo(1).durability(64));
    registry.accept(Duskward.id("night_ember"), NIGHT_EMBER);
    DAWN_LANTERN = new DawnLanternItem(ModBlocks.DAWN_LANTERN, blockProperties("dawn_lantern"));
    registry.accept(Duskward.id("dawn_lantern"), DAWN_LANTERN);
    DUSK_ESSENCE = new Item(properties("dusk_essence"));
    registry.accept(Duskward.id("dusk_essence"), DUSK_ESSENCE);
    GLOAM_TURF = new BlockItem(ModBlocks.GLOAM_TURF, blockProperties("gloam_turf"));
    registry.accept(Duskward.id("gloam_turf"), GLOAM_TURF);
    DUSKBLOOM = new BlockItem(ModBlocks.DUSKBLOOM, blockProperties("duskbloom"));
    registry.accept(Duskward.id("duskbloom"), DUSKBLOOM);
  }

  private static Item.Properties properties(String name) {
    Item.Properties properties = new Item.Properties();
    //? if >=1.21.11 {
    /*properties.setId(ResourceKey.create(Registries.ITEM, Duskward.id(name)));
    *///?}
    return properties;
  }

  private static Item.Properties blockProperties(String name) {
    Item.Properties properties = properties(name);
    //? if >=1.21.11 {
    /*properties.useBlockDescriptionPrefix();
    *///?}
    return properties;
  }

  public static void tabs(BiConsumer<ResourceKey<CreativeModeTab>, List<Item>> entries) {
    entries.accept(tab("building_blocks"),
        List.of(DUSKSLATE, DUSKSLATE_STAIRS, DUSKSLATE_SLAB, DUSKSLATE_WALL, DAWN_LANTERN));
    entries.accept(tab("natural_blocks"), List.of(GLOAM_TURF, DUSKBLOOM));
    entries.accept(tab("ingredients"), List.of(DUSK_ESSENCE));
    entries.accept(tab("tools_and_utilities"), List.of(NIGHT_EMBER));
  }

  private static ResourceKey<CreativeModeTab> tab(String name) {
    return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Duskward.id("minecraft", name));
  }
}
