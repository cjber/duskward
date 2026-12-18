package dev.cjber.duskward.registry;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.item.NightEmberItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ModItems {
  public static final Item DUSKSLATE =
      register("duskslate", new BlockItem(ModBlocks.DUSKSLATE, new Item.Properties()));
  public static final Item DUSKSLATE_STAIRS =
      register(
          "duskslate_stairs", new BlockItem(ModBlocks.DUSKSLATE_STAIRS, new Item.Properties()));
  public static final Item DUSKSLATE_SLAB =
      register("duskslate_slab", new BlockItem(ModBlocks.DUSKSLATE_SLAB, new Item.Properties()));
  public static final Item DUSKSLATE_WALL =
      register("duskslate_wall", new BlockItem(ModBlocks.DUSKSLATE_WALL, new Item.Properties()));
  public static final Item NIGHT_EMBER =
      register("night_ember", new NightEmberItem(new Item.Properties().stacksTo(1).durability(64)));

  public static final Item DAWN_LANTERN =
      register("dawn_lantern", new BlockItem(ModBlocks.DAWN_LANTERN, new Item.Properties()));
  public static final Item DUSK_ESSENCE = register("dusk_essence", new Item(new Item.Properties()));

  public static final Item GLOAM_TURF =
      register("gloam_turf", new BlockItem(ModBlocks.GLOAM_TURF, new Item.Properties()));
  public static final Item DUSKBLOOM =
      register("duskbloom", new BlockItem(ModBlocks.DUSKBLOOM, new Item.Properties()));

  private ModItems() {}

  private static <T extends Item> T register(String name, T item) {
    return Registry.register(
        BuiltInRegistries.ITEM, new ResourceLocation(Duskward.MOD_ID, name), item);
  }

  public static void init() {
    ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS)
        .register(entries -> {
          entries.accept(DUSKSLATE);
          entries.accept(DUSKSLATE_STAIRS);
          entries.accept(DUSKSLATE_SLAB);
          entries.accept(DUSKSLATE_WALL);
          entries.accept(DAWN_LANTERN);
        });
    ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS)
        .register(entries -> {
          entries.accept(GLOAM_TURF);
          entries.accept(DUSKBLOOM);
        });
    ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
        .register(entries -> entries.accept(DUSK_ESSENCE));
    ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
        .register(entries -> entries.accept(NIGHT_EMBER));
  }
}
