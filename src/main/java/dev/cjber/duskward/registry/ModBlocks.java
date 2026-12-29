package dev.cjber.duskward.registry;

//? if >=26.1 {
/*import static net.minecraft.world.level.block.sounds.BlockSoundSets.GRASS;
import static net.minecraft.world.level.block.sounds.BlockSoundSets.LANTERN;
import static net.minecraft.world.level.block.sounds.BlockSoundSets.STONE;
*///?} else {
import static net.minecraft.world.level.block.SoundType.GRASS;
import static net.minecraft.world.level.block.SoundType.LANTERN;
import static net.minecraft.world.level.block.SoundType.STONE;
//?}

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.block.DawnLanternBlock;
import dev.cjber.duskward.block.DuskbloomBlock;
import dev.cjber.duskward.block.DuskwardPortalBlock;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
  public static Block DUSKSLATE;
  public static StairBlock DUSKSLATE_STAIRS;
  public static SlabBlock DUSKSLATE_SLAB;
  public static WallBlock DUSKSLATE_WALL;
  public static Block GLOAM_TURF;
  public static DuskbloomBlock DUSKBLOOM;
  public static DuskwardPortalBlock DUSKWARD_PORTAL;

  public static DawnLanternBlock DAWN_LANTERN;

  private ModBlocks() {}

  public static void register(BiConsumer<ResourceLocation, Block> registry) {
    DUSKSLATE = new Block(duskslateProperties("duskslate"));
    registry.accept(Duskward.id("duskslate"), DUSKSLATE);
    DUSKSLATE_STAIRS =
        new StairBlock(DUSKSLATE.defaultBlockState(), duskslateProperties("duskslate_stairs")) {};
    registry.accept(Duskward.id("duskslate_stairs"), DUSKSLATE_STAIRS);
    DUSKSLATE_SLAB = new SlabBlock(duskslateProperties("duskslate_slab"));
    registry.accept(Duskward.id("duskslate_slab"), DUSKSLATE_SLAB);
    DUSKSLATE_WALL = new WallBlock(duskslateProperties("duskslate_wall"));
    registry.accept(Duskward.id("duskslate_wall"), DUSKSLATE_WALL);
    GLOAM_TURF =
        new Block(
            properties("gloam_turf")
                .mapColor(MapColor.COLOR_CYAN)
                .sound(GRASS)
                .strength(0.6F));
    registry.accept(Duskward.id("gloam_turf"), GLOAM_TURF);
    DUSKBLOOM =
        new DuskbloomBlock(
            properties("duskbloom")
                .mapColor(MapColor.COLOR_PURPLE)
                .noCollission()
                .instabreak()
                .sound(GRASS)
                .lightLevel(state -> 7)
                //? if >=26.1 {
                /*.pushReaction(PushReaction.POPPED));
                *///?} else {
                .pushReaction(PushReaction.DESTROY));
                //?}
    registry.accept(Duskward.id("duskbloom"), DUSKBLOOM);
    DUSKWARD_PORTAL =
        new DuskwardPortalBlock(
            properties("duskward_portal")
                .mapColor(MapColor.COLOR_PURPLE)
                .noCollission()
                .noLootTable()
                .strength(-1.0F, 3600000.0F)
                .lightLevel(state -> 11)
                //? if >=26.1 {
                /*.pushReaction(PushReaction.IMMOVEABLE));
                *///?} else {
                .pushReaction(PushReaction.BLOCK));
                //?}
    registry.accept(Duskward.id("duskward_portal"), DUSKWARD_PORTAL);
    DAWN_LANTERN =
        new DawnLanternBlock(
            properties("dawn_lantern")
                .mapColor(MapColor.COLOR_PURPLE)
                .sound(LANTERN)
                .requiresCorrectToolForDrops()
                .strength(3.5F)
                .lightLevel(state -> state.getValue(DawnLanternBlock.CHARGE) > 0 ? 14 : 0)
                .noOcclusion());
    registry.accept(Duskward.id("dawn_lantern"), DAWN_LANTERN);
  }

  private static BlockBehaviour.Properties properties(String name) {
    BlockBehaviour.Properties properties = BlockBehaviour.Properties.of();
    //? if >=1.21.11 {
    /*properties.setId(net.minecraft.resources.ResourceKey.create(
        net.minecraft.core.registries.Registries.BLOCK, Duskward.id(name)));
    *///?}
    return properties;
  }

  private static BlockBehaviour.Properties duskslateProperties(String name) {
    return properties(name)
        .mapColor(MapColor.COLOR_BLACK)
        .sound(STONE)
        .requiresCorrectToolForDrops()
        .strength(35.0F, 1200.0F);
  }
}
