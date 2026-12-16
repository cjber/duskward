package dev.cjber.nightward.registry;

import dev.cjber.nightward.Nightward;
import dev.cjber.nightward.item.NightEmberItem;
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
  public static final Item NIGHT_EMBER =
      register("night_ember", new NightEmberItem(new Item.Properties().stacksTo(1).durability(64)));

  private ModItems() {}

  private static <T extends Item> T register(String name, T item) {
    return Registry.register(
        BuiltInRegistries.ITEM, new ResourceLocation(Nightward.MOD_ID, name), item);
  }

  public static void init() {
    ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS)
        .register(entries -> entries.accept(DUSKSLATE));
    ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
        .register(entries -> entries.accept(NIGHT_EMBER));
  }
}
