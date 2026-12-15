package dev.cjber.nightward.registry;

import dev.cjber.nightward.Nightward;
import dev.cjber.nightward.block.NightwardPortalBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
  public static final Block DUSKSLATE =
      register(
          "duskslate",
          new Block(
              BlockBehaviour.Properties.of()
                  .mapColor(MapColor.COLOR_BLACK)
                  .sound(SoundType.STONE)
                  .requiresCorrectToolForDrops()
                  .strength(35.0F, 1200.0F)));
  public static final NightwardPortalBlock NIGHTWARD_PORTAL =
      register(
          "nightward_portal",
          new NightwardPortalBlock(
              BlockBehaviour.Properties.of()
                  .mapColor(MapColor.COLOR_PURPLE)
                  .noCollission()
                  .noLootTable()
                  .randomTicks()
                  .strength(-1.0F, 3600000.0F)
                  .lightLevel(state -> 11)
                  .pushReaction(PushReaction.BLOCK)));

  private ModBlocks() {}

  private static <T extends Block> T register(String name, T block) {
    return Registry.register(
        BuiltInRegistries.BLOCK, new ResourceLocation(Nightward.MOD_ID, name), block);
  }

  public static void init() {}
}
