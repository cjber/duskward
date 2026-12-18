package dev.cjber.duskward.registry;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.block.DawnLanternBlock;
import dev.cjber.duskward.block.DuskbloomBlock;
import dev.cjber.duskward.block.DuskwardPortalBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
  public static final Block DUSKSLATE = register("duskslate", new Block(duskslateProperties()));
  public static final StairBlock DUSKSLATE_STAIRS =
      register(
          "duskslate_stairs", new StairBlock(DUSKSLATE.defaultBlockState(), duskslateProperties()));
  public static final SlabBlock DUSKSLATE_SLAB =
      register("duskslate_slab", new SlabBlock(duskslateProperties()));
  public static final WallBlock DUSKSLATE_WALL =
      register("duskslate_wall", new WallBlock(duskslateProperties()));
  public static final Block GLOAM_TURF =
      register(
          "gloam_turf",
          new Block(
              BlockBehaviour.Properties.of()
                  .mapColor(MapColor.COLOR_CYAN)
                  .sound(SoundType.GRASS)
                  .strength(0.6F)));
  public static final DuskbloomBlock DUSKBLOOM =
      register(
          "duskbloom",
          new DuskbloomBlock(
              BlockBehaviour.Properties.of()
                  .mapColor(MapColor.COLOR_PURPLE)
                  .noCollission()
                  .instabreak()
                  .sound(SoundType.GRASS)
                  .lightLevel(state -> 7)
                  .pushReaction(PushReaction.DESTROY)));
  public static final DuskwardPortalBlock DUSKWARD_PORTAL =
      register(
          "duskward_portal",
          new DuskwardPortalBlock(
              BlockBehaviour.Properties.of()
                  .mapColor(MapColor.COLOR_PURPLE)
                  .noCollission()
                  .noLootTable()
                  .strength(-1.0F, 3600000.0F)
                  .lightLevel(state -> 11)
                  .pushReaction(PushReaction.BLOCK)));

  public static final DawnLanternBlock DAWN_LANTERN =
      register(
          "dawn_lantern",
          new DawnLanternBlock(
              BlockBehaviour.Properties.of()
                  .mapColor(MapColor.COLOR_PURPLE)
                  .sound(SoundType.LANTERN)
                  .requiresCorrectToolForDrops()
                  .strength(3.5F)
                  .lightLevel(state -> state.getValue(DawnLanternBlock.CHARGE) > 0 ? 14 : 0)
                  .noOcclusion()));

  private ModBlocks() {}

  private static BlockBehaviour.Properties duskslateProperties() {
    return BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_BLACK)
        .sound(SoundType.STONE)
        .requiresCorrectToolForDrops()
        .strength(35.0F, 1200.0F);
  }

  private static <T extends Block> T register(String name, T block) {
    return Registry.register(
        BuiltInRegistries.BLOCK, new ResourceLocation(Duskward.MOD_ID, name), block);
  }

  public static void init() {}
}
