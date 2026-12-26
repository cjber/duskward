package dev.cjber.duskward.gametest;

import com.mojang.authlib.GameProfile;
import dev.cjber.duskward.block.DawnLanternBlock;
import dev.cjber.duskward.block.DuskwardPortalBlock;
import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.entity.DuskwraithEntity;
import dev.cjber.duskward.logic.Escalation;
import dev.cjber.duskward.logic.Escalation.MobKind;
import dev.cjber.duskward.logic.Lantern;
import dev.cjber.duskward.registry.ModBlocks;
import dev.cjber.duskward.registry.ModEntities;
import dev.cjber.duskward.registry.ModFeatures;
import dev.cjber.duskward.registry.ModItems;
import dev.cjber.duskward.world.DuskwardAdvancements;
import dev.cjber.duskward.world.DuskwardDimension;
import dev.cjber.duskward.world.DuskwardHud;
import dev.cjber.duskward.world.DuskwardPortalHelper;
import dev.cjber.duskward.world.DuskwardSpawner;
import dev.cjber.duskward.world.DuskwardState;
import dev.cjber.duskward.world.DuskwardTracker;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.dimension.v1.FabricDimensions;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class DuskwardGameTests implements FabricGameTest {
  private static ServerLevel requireDuskward(GameTestHelper helper) {
    ServerLevel duskward = helper.getLevel().getServer().getLevel(DuskwardDimension.LEVEL_KEY);
    if (duskward == null) {
      helper.fail("Duskward dimension is missing");
    }
    return duskward;
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_recipes")
  public void ingredientsTeachRecipes(GameTestHelper helper) {
    learnRecipes(helper, Items.AMETHYST_SHARD, "duskslate", "night_ember");
    learnRecipes(
        helper,
        ModItems.DUSKSLATE,
        "duskslate_stairs",
        "duskslate_slab",
        "duskslate_wall",
        "duskslate_stairs_from_duskslate_stonecutting",
        "duskslate_slab_from_duskslate_stonecutting",
        "duskslate_wall_from_duskslate_stonecutting");
    learnRecipes(helper, ModItems.DUSK_ESSENCE, "dawn_lantern");
    helper.succeed();
  }

  private static void learnRecipes(GameTestHelper helper, Item ingredient, String... paths) {
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    try {
      for (String path : paths) {
        if (player.getRecipeBook().contains(new ResourceLocation("duskward", path))) {
          helper.fail("Already knew " + path + " before receiving " + ingredient);
        }
      }
      player.getInventory().add(new ItemStack(ingredient));
      player.inventoryMenu.broadcastChanges();
      for (String path : paths) {
        if (!player.getRecipeBook().contains(new ResourceLocation("duskward", path))) {
          helper.fail("Did not learn " + path + " from " + ingredient);
        }
      }
    } finally {
      helper.getLevel().getServer().getPlayerList().remove(player);
    }
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_dimension")
  public void dimensionExists(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    if (!duskward.dimensionType().hasSkyLight()) {
      helper.fail("Duskward has no sky light");
    }
    if (duskward.dimensionType().hasFixedTime()) {
      helper.fail("Duskward has fixed time and cannot cycle day and night");
    }
    if (!duskward.dimensionType().natural()) {
      helper.fail("Duskward is not natural");
    }
    if (!duskward.dimensionType().bedWorks()) {
      helper.fail("Duskward beds should work");
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_portal")
  public void portalFrameLights(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    for (int dx = 1; dx <= 4; dx++) {
      for (int dy = 1; dy <= 5; dy++) {
        helper.setBlock(dx, dy, 2, Blocks.AIR);
      }
    }
    for (int dx = 1; dx <= 4; dx++) {
      helper.setBlock(dx, 1, 2, ModBlocks.DUSKSLATE);
      helper.setBlock(dx, 5, 2, ModBlocks.DUSKSLATE);
    }
    for (int dy = 2; dy <= 4; dy++) {
      helper.setBlock(1, dy, 2, ModBlocks.DUSKSLATE);
      helper.setBlock(4, dy, 2, ModBlocks.DUSKSLATE);
    }
    BlockPos frame = helper.absolutePos(new BlockPos(1, 2, 2));
    if (!DuskwardPortalHelper.tryLight(level, frame)) {
      helper.fail("Valid frame did not light");
    }
    for (int dx = 2; dx <= 3; dx++) {
      for (int dy = 2; dy <= 4; dy++) {
        BlockPos pos = helper.absolutePos(new BlockPos(dx, dy, 2));
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModBlocks.DUSKWARD_PORTAL)) {
          helper.fail("Portal block missing at " + pos);
        }
      }
    }
    // Break a corner and make sure a separate broken frame does not light.
    for (int dx = 6; dx <= 9; dx++) {
      for (int dy = 1; dy <= 5; dy++) {
        helper.setBlock(dx, dy, 2, Blocks.AIR);
      }
    }
    for (int dx = 6; dx <= 9; dx++) {
      helper.setBlock(dx, 1, 2, ModBlocks.DUSKSLATE);
      if (dx != 9) {
        helper.setBlock(dx, 5, 2, ModBlocks.DUSKSLATE);
      }
    }
    for (int dy = 2; dy <= 4; dy++) {
      helper.setBlock(6, dy, 2, ModBlocks.DUSKSLATE);
      helper.setBlock(9, dy, 2, ModBlocks.DUSKSLATE);
    }
    BlockPos broken = helper.absolutePos(new BlockPos(6, 2, 2));
    if (DuskwardPortalHelper.tryLight(level, broken)) {
      helper.fail("Broken frame lit");
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_portal")
  public void portalGoesOutWhenFrameBreaks(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    for (Direction.Axis axis : new Direction.Axis[] {Direction.Axis.X, Direction.Axis.Z}) {
      clearPortalTestArea(helper);
      BlockPos origin = axis == Direction.Axis.X ? new BlockPos(2, 2, 5) : new BlockPos(6, 2, 5);
      BlockPos other = axis == Direction.Axis.X ? new BlockPos(2, 2, 7) : new BlockPos(1, 2, 5);
      buildPortalFrame(helper, origin, axis);
      buildPortalFrame(helper, other, axis);
      if (!lightPortal(helper, origin, axis) || !lightPortal(helper, other, axis)) {
        helper.fail("Valid frame did not light for " + axis);
      }
      assertPortalState(helper, origin, axis, true, "Portal missing after lighting");
      assertPortalState(helper, other, axis, true, "Second portal missing after lighting");

      BlockPos pane = portalPos(helper, origin, axis, 0, 0);
      BlockPos front = pane.relative(axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST);
      level.setBlockAndUpdate(front, Blocks.STONE.defaultBlockState());
      assertPortalState(helper, origin, axis, true, "Block in front put out the portal");
      level.setBlockAndUpdate(front, Blocks.AIR.defaultBlockState());
      assertPortalState(helper, origin, axis, true, "Removing front block put out the portal");

      BlockPos side = portalPos(helper, origin, axis, -1, 1);
      level.setBlockAndUpdate(side, Blocks.AIR.defaultBlockState());
      assertPortalState(helper, origin, axis, false, "Portal stayed lit after frame broke");
      assertPortalState(helper, other, axis, true, "Nearby portal went out with another frame");

      level.setBlockAndUpdate(side, ModBlocks.DUSKSLATE.defaultBlockState());
      if (!lightPortal(helper, origin, axis)) {
        helper.fail("Repaired frame did not relight for " + axis);
      }
      assertPortalState(helper, origin, axis, true, "Portal missing after relighting");
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_portal")
  public void portalFillsFrameHoldingTallSeagrass(GameTestHelper helper) {
    BlockPos origin = new BlockPos(2, 2, 5);
    clearPortalTestArea(helper);
    buildPortalFrame(helper, origin, Direction.Axis.X);
    DoublePlantBlock.placeAt(
        helper.getLevel(),
        Blocks.TALL_SEAGRASS.defaultBlockState(),
        portalPos(helper, origin, Direction.Axis.X, 0, 0),
        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    if (!lightPortal(helper, origin, Direction.Axis.X)) {
      helper.fail("Frame holding tall seagrass did not light");
    }
    assertPortalState(helper, origin, Direction.Axis.X, true, "Seagrass left a gap in the portal");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_portal")
  public void frameRefusalTellsPlayerWhatItNeeds(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    List<Component> actionBar = new ArrayList<>();
    ServerPlayer player = actionBarPlayer(level, actionBar);
    BlockPos origin = new BlockPos(2, 2, 5);
    Direction.Axis axis = Direction.Axis.X;
    try {
      for (int[] opening : new int[][] {{1, 3}, {2, 2}, {5, 5}}) {
        clearPortalTestArea(helper);
        buildFrame(helper, origin, axis, opening[0], opening[1], false);
        String label = opening[0] + "x" + opening[1] + " opening";
        assertFrameRefused(
            helper, player, actionBar, portalPos(helper, origin, axis, -1, 0), label);
        assertNoPortalLit(helper, origin, axis, label);
      }
      clearPortalTestArea(helper);
      buildFrame(helper, origin, axis, 2, 3, true);
      assertFrameRefused(
          helper,
          player,
          actionBar,
          portalPos(helper, origin, axis, -1, 0),
          "frame missing a corner");
      assertNoPortalLit(helper, origin, axis, "frame missing a corner");

      clearPortalTestArea(helper);
      buildFrame(helper, origin, axis, 2, 3, false);
      BlockPos litClick = portalPos(helper, origin, axis, -1, 0);
      ItemStack ember = new ItemStack(ModItems.NIGHT_EMBER);
      actionBar.clear();
      InteractionResult lit = useEmber(player, ember, litClick);
      if (lit != InteractionResult.CONSUME) {
        helper.fail("Valid frame use returned " + lit);
      }
      if (!actionBar.isEmpty()) {
        helper.fail("Lighting a valid frame sent " + actionBar);
      }
      if (ember.getDamageValue() != 1) {
        helper.fail("Lighting a valid frame left damage at " + ember.getDamageValue());
      }
      assertPortalState(helper, origin, axis, true, "Valid frame did not light");
      actionBar.clear();
      InteractionResult again = useEmber(player, ember, litClick);
      if (again != InteractionResult.PASS) {
        helper.fail("Using the Ember on a lit frame returned " + again);
      }
      if (!actionBar.isEmpty()) {
        helper.fail("Using the Ember on a lit frame sent " + actionBar);
      }
      if (ember.getDamageValue() != 1) {
        helper.fail("Using the Ember on a lit frame changed damage to " + ember.getDamageValue());
      }

      // A second frame sharing the lit frame's side still lights.
      BlockPos neighbour = origin.offset(3, 0, 0);
      buildFrame(helper, neighbour, axis, 2, 3, false);
      InteractionResult shared = useEmber(player, ember, portalPos(helper, neighbour, axis, -1, 0));
      if (shared != InteractionResult.CONSUME || !actionBar.isEmpty()) {
        helper.fail("Frame beside a lit portal returned " + shared + " and sent " + actionBar);
      }
      assertPortalState(helper, neighbour, axis, true, "Frame beside a lit portal did not light");
      assertPortalState(helper, origin, axis, true, "Lighting a neighbour put out the portal");

      // A broken frame right in front of a lit portal still gets the hint.
      BlockPos front = origin.offset(0, 0, 1);
      buildFrame(helper, front, axis, 2, 3, true);
      assertFrameRefused(
          helper,
          player,
          actionBar,
          portalPos(helper, front, axis, -1, 0),
          "broken frame in front of a lit portal");

      clearPortalTestArea(helper);
      BlockPos stone = portalPos(helper, origin, axis, 0, 0);
      level.setBlockAndUpdate(stone, Blocks.STONE.defaultBlockState());
      ItemStack stoneEmber = new ItemStack(ModItems.NIGHT_EMBER);
      actionBar.clear();
      InteractionResult stoneUse = useEmber(player, stoneEmber, stone);
      if (stoneUse != InteractionResult.PASS) {
        helper.fail("Using the Ember on stone returned " + stoneUse);
      }
      if (!actionBar.isEmpty()) {
        helper.fail("Using the Ember on stone sent " + actionBar);
      }
      if (stoneEmber.getDamageValue() != 0) {
        helper.fail("Using the Ember on stone damaged it by " + stoneEmber.getDamageValue());
      }
    } finally {
      clearPortalTestArea(helper);
    }
    helper.succeed();
  }

  private static InteractionResult useEmber(
      ServerPlayer player, ItemStack ember, BlockPos clicked) {
    player.setItemInHand(InteractionHand.MAIN_HAND, ember);
    return ember.useOn(
        new UseOnContext(
            player,
            InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(clicked), Direction.UP, clicked, false)));
  }

  private static void assertFrameRefused(
      GameTestHelper helper,
      ServerPlayer player,
      List<Component> actionBar,
      BlockPos clicked,
      String label) {
    ItemStack ember = new ItemStack(ModItems.NIGHT_EMBER);
    actionBar.clear();
    InteractionResult result = useEmber(player, ember, clicked);
    if (result != InteractionResult.PASS) {
      helper.fail(label + " returned " + result);
    }
    if (actionBar.size() != 1
        || !(actionBar.get(0).getContents() instanceof TranslatableContents contents)
        || !contents.getKey().equals("message.duskward.frame")
        || !List.of(contents.getArgs()).equals(List.of(2, 4, 3, 5))) {
      helper.fail(label + " sent " + actionBar + " instead of the frame message");
    }
    if (ember.getDamageValue() != 0) {
      helper.fail(label + " damaged the Night Ember by " + ember.getDamageValue());
    }
  }

  private static void assertNoPortalLit(
      GameTestHelper helper, BlockPos origin, Direction.Axis axis, String label) {
    ServerLevel level = helper.getLevel();
    for (int dx = -1; dx <= 5; dx++) {
      for (int dy = -1; dy <= 5; dy++) {
        BlockPos pos = portalPos(helper, origin, axis, dx, dy);
        if (level.getBlockState(pos).is(ModBlocks.DUSKWARD_PORTAL)) {
          helper.fail(label + " lit a portal at " + pos);
        }
      }
    }
  }

  private static void clearPortalTestArea(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    for (int x = 0; x <= 7; x++) {
      for (int y = 0; y <= 7; y++) {
        for (int z = 3; z <= 7; z++) {
          level.setBlockAndUpdate(
              helper.absolutePos(new BlockPos(x, y, z)), Blocks.AIR.defaultBlockState());
        }
      }
    }
  }

  private static BlockPos portalPos(
      GameTestHelper helper, BlockPos origin, Direction.Axis axis, int dx, int dy) {
    int x = origin.getX() + (axis == Direction.Axis.X ? dx : 0);
    int z = origin.getZ() + (axis == Direction.Axis.Z ? dx : 0);
    return helper.absolutePos(new BlockPos(x, origin.getY() + dy, z));
  }

  private static void buildPortalFrame(
      GameTestHelper helper, BlockPos origin, Direction.Axis axis) {
    buildFrame(helper, origin, axis, 2, 3, false);
  }

  private static void buildFrame(
      GameTestHelper helper,
      BlockPos origin,
      Direction.Axis axis,
      int width,
      int height,
      boolean missingCorner) {
    ServerLevel level = helper.getLevel();
    for (int dx = -1; dx <= width; dx++) {
      for (int dy = -1; dy <= height; dy++) {
        boolean border = dx < 0 || dx >= width || dy < 0 || dy >= height;
        boolean missing = missingCorner && dx == width && dy == height;
        BlockState state = Blocks.AIR.defaultBlockState();
        if (border && !missing) {
          state = ModBlocks.DUSKSLATE.defaultBlockState();
        }
        level.setBlockAndUpdate(portalPos(helper, origin, axis, dx, dy), state);
      }
    }
  }

  private static boolean lightPortal(GameTestHelper helper, BlockPos origin, Direction.Axis axis) {
    return DuskwardPortalHelper.tryLight(helper.getLevel(), portalPos(helper, origin, axis, -1, 0));
  }

  private static void assertPortalState(
      GameTestHelper helper, BlockPos origin, Direction.Axis axis, boolean lit, String message) {
    ServerLevel level = helper.getLevel();
    for (int dx = 0; dx <= 1; dx++) {
      for (int dy = 0; dy <= 2; dy++) {
        BlockPos pos = portalPos(helper, origin, axis, dx, dy);
        BlockState state = level.getBlockState(pos);
        boolean isLit = state.is(ModBlocks.DUSKWARD_PORTAL);
        if (isLit && state.getValue(DuskwardPortalBlock.AXIS) != axis) {
          helper.fail("Portal has the wrong axis at " + pos);
        }
        if (isLit != lit) {
          helper.fail(message + " at " + pos);
        }
      }
    }
  }

  @GameTest(
      template = FabricGameTest.EMPTY_STRUCTURE,
      batch = "duskward_portal",
      timeoutTicks = 2000)
  public void arrivalPortalGoesOutAndRestores(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    BlockPos surface = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    if (surface == null) {
      helper.fail("Arrival platform was not built");
    }
    // The pane and the floor are in different chunks, and drops are hidden until theirs has loaded.
    BlockPos pane = surface.offset(1, 1, -2);
    BlockPos floor = surface.offset(2, 0, 2);
    for (BlockPos pos : List.of(pane, floor)) {
      duskward.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
    }
    helper
        .startSequence()
        .thenWaitUntil(() ->
            helper.assertTrue(
                duskward.isPositionEntityTicking(pane) && duskward.isPositionEntityTicking(floor),
                "Arrival platform is not ticking"))
        .thenExecute(() -> {
          try {
            checkArrivalRestores(helper, duskward, surface);
          } finally {
            for (BlockPos pos : List.of(pane, floor)) {
              duskward.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, false);
            }
          }
        })
        .thenSucceed();
  }

  private static void checkArrivalRestores(
      GameTestHelper helper, ServerLevel duskward, BlockPos surface) {
    try {
      BlockPos side = surface.offset(-1, 2, -2);
      // The test world is kept between runs, so a failed run can leave this block missing.
      duskward.setBlockAndUpdate(side, ModBlocks.DUSKSLATE.defaultBlockState());
      duskward.setBlockAndUpdate(side, Blocks.AIR.defaultBlockState());
      for (int dx = 0; dx <= 1; dx++) {
        for (int dy = 1; dy <= 3; dy++) {
          BlockPos pos = surface.offset(dx, dy, -2);
          if (duskward.getBlockState(pos).is(ModBlocks.DUSKWARD_PORTAL)) {
            helper.fail("Arrival portal stayed lit at " + pos);
          }
        }
      }
      // Blocks left in the dark pane and on the floor: a door breaks as its lower half is replaced.
      BlockState door = Blocks.OAK_DOOR.defaultBlockState();
      duskward.setBlock(surface.offset(1, 1, -2), door, Block.UPDATE_KNOWN_SHAPE);
      duskward.setBlock(
          surface.offset(1, 2, -2),
          door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER),
          Block.UPDATE_KNOWN_SHAPE);
      duskward.setBlockAndUpdate(surface.offset(2, 0, 2), Blocks.GOLD_BLOCK.defaultBlockState());
      AABB platform = new AABB(surface).inflate(6);
      duskward.getEntitiesOfClass(ItemEntity.class, platform).forEach(Entity::discard);
      BlockPos restored = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
      if (!surface.equals(restored)) {
        helper.fail("Arrival moved when its portal was restored");
      }
      assertArrivalFrame(helper, duskward, surface);
      List<Item> drops =
          duskward.getEntitiesOfClass(ItemEntity.class, platform).stream()
              .map(drop -> drop.getItem().getItem())
              .toList();
      if (drops.size() != 2
          || !drops.contains(Items.OAK_DOOR)
          || !drops.contains(Items.GOLD_BLOCK)) {
        helper.fail("Restoring the arrival portal should drop a door and a gold block: " + drops);
      }
    } finally {
      duskward
          .getEntitiesOfClass(ItemEntity.class, new AABB(surface).inflate(6))
          .forEach(Entity::discard);
      DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    }
  }

  private static void assertArrivalFrame(
      GameTestHelper helper, ServerLevel level, BlockPos surface) {
    for (int dx = -1; dx <= 2; dx++) {
      for (int dy = 0; dy <= 4; dy++) {
        BlockPos pos = surface.offset(dx, dy, -2);
        BlockState state = level.getBlockState(pos);
        boolean border = dx < 0 || dx > 1 || dy < 1 || dy > 3;
        boolean intact =
            border
                ? state.is(ModBlocks.DUSKSLATE)
                : state.is(ModBlocks.DUSKWARD_PORTAL)
                    && state.getValue(DuskwardPortalBlock.AXIS) == Direction.Axis.X;
        if (!intact) {
          helper.fail("Arrival portal or frame missing at " + pos);
        }
      }
    }
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_arrival")
  public void arrivalPlatformIsBuilt(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    DuskwardState state = DuskwardState.get(helper.getLevel().getServer());
    BlockPos originalArrival = state.getArrivalSurface();
    try {
      state.setArrivalSurface(null);
      BlockPos expected =
          DuskwardPortalHelper.findArrivalColumn(duskward, duskward.getChunkSource().randomState());
      BlockPos surface = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
      if (surface == null) {
        helper.fail("Arrival platform was not built");
      }
      if (surface.getX() != expected.getX() || surface.getZ() != expected.getZ()) {
        helper.fail("Fresh arrival landed at " + surface + " instead of " + expected);
      }
      if (!duskward.getBlockState(surface).is(Blocks.OBSIDIAN)) {
        helper.fail("Arrival platform does not have an obsidian surface");
      }
      if (!duskward.getBlockState(surface.offset(0, 1, -2)).is(ModBlocks.DUSKWARD_PORTAL)) {
        helper.fail("Arrival portal is missing");
      }
      if (!duskward.getBlockState(surface.offset(0, 1, 0)).isAir()
          || !duskward.getBlockState(surface.offset(0, 2, 0)).isAir()) {
        helper.fail("Arrival standing space is blocked");
      }
      BlockPos again = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
      if (!surface.equals(again)) {
        helper.fail("Arrival platform moved on second check");
      }
      BlockPos saved = surface.offset(64, 64, 64);
      state.setArrivalSurface(saved);
      BlockPos kept = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
      if (!saved.equals(kept)) {
        helper.fail("Saved arrival moved from " + saved + " to " + kept);
      }
    } finally {
      state.setArrivalSurface(originalArrival);
      if (originalArrival != null) {
        for (BlockPos pos :
            BlockPos.betweenClosed(
                originalArrival.offset(-3, 1, -3), originalArrival.offset(3, 7, 3))) {
          duskward.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
        DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
      }
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_arrival")
  public void arrivalColumnFindsDryLand(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    NoiseBasedChunkGenerator generator =
        (NoiseBasedChunkGenerator) duskward.getChunkSource().getGenerator();
    RandomState randomState = reportedSeedState(duskward);
    if (isDryAt(generator, duskward, randomState, 0, 0)) {
      helper.fail("0,0 is not open sea for the reported seed");
    }
    BlockPos column = DuskwardPortalHelper.findArrivalColumn(duskward, randomState);
    if (column.equals(BlockPos.ZERO)) {
      helper.fail("Arrival column fell back to the sea at 0,0");
    }
    int x = column.getX();
    int z = column.getZ();
    if (!isDryAt(generator, duskward, randomState, x, z)) {
      helper.fail("Arrival column is wet at " + column);
    }
    for (int dx = -3; dx <= 3; dx += 6) {
      for (int dz = -3; dz <= 3; dz += 6) {
        if (!isDryAt(generator, duskward, randomState, x + dx, z + dz)) {
          helper.fail("Arrival platform corner is wet at " + (x + dx) + "," + (z + dz));
        }
      }
    }
    int[][] ring = {
      {16, 0}, {11, 11}, {0, 16}, {-11, 11}, {-16, 0}, {-11, -11}, {0, -16}, {11, -11},
      {28, 0}, {20, 20}, {0, 28}, {-20, 20}, {-28, 0}, {-20, -20}, {0, -28}, {20, -20}
    };
    int dry = 0;
    for (int[] sample : ring) {
      if (isDryAt(generator, duskward, randomState, x + sample[0], z + sample[1])) {
        dry++;
      }
    }
    if (dry < 8) {
      helper.fail("Arrival column has only " + dry + " of 16 dry wave-distance samples");
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_arrival")
  public void arrivalColumnStaysInsideWorldBorder(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    RandomState randomState = reportedSeedState(duskward);
    BlockPos normal = DuskwardPortalHelper.findArrivalColumn(duskward, randomState);
    var border = duskward.getWorldBorder();
    double centerX = border.getCenterX();
    double centerZ = border.getCenterZ();
    double size = border.getSize();
    try {
      border.setCenter(0.0, 0.0);
      double far = Math.max(Math.abs(normal.getX()), Math.abs(normal.getZ()));
      double half = Math.max(4.0, far - 1.0);
      border.setSize(half * 2.0);
      if (border.isWithinBounds(normal.getX() - 3, normal.getZ() - 3)
          && border.isWithinBounds(normal.getX() + 3, normal.getZ() + 3)) {
        helper.fail("Test border did not exclude the normal arrival column " + normal);
      }
      BlockPos bounded = DuskwardPortalHelper.findArrivalColumn(duskward, randomState);
      if (!border.isWithinBounds(bounded.getX() - 3, bounded.getZ() - 3)
          || !border.isWithinBounds(bounded.getX() + 3, bounded.getZ() + 3)) {
        helper.fail("Arrival column " + bounded + " does not fit inside the world border");
      }
      border.setCenter(600.0, 0.0);
      border.setSize(1000.0);
      BlockPos offCentre = DuskwardPortalHelper.findArrivalColumn(duskward, randomState);
      if (!border.isWithinBounds(offCentre.getX() - 3, offCentre.getZ() - 3)
          || !border.isWithinBounds(offCentre.getX() + 3, offCentre.getZ() + 3)) {
        helper.fail("Arrival column " + offCentre + " does not fit inside an off-centre border");
      }
    } finally {
      border.setCenter(centerX, centerZ);
      border.setSize(size);
    }
    helper.succeed();
  }

  private static RandomState reportedSeedState(ServerLevel duskward) {
    NoiseBasedChunkGenerator generator =
        (NoiseBasedChunkGenerator) duskward.getChunkSource().getGenerator();
    return RandomState.create(
        generator.generatorSettings().value(),
        duskward.registryAccess().lookupOrThrow(Registries.NOISE),
        2173160255171980908L);
  }

  private static boolean isDryAt(
      NoiseBasedChunkGenerator generator,
      ServerLevel level,
      RandomState randomState,
      int x,
      int z) {
    return generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, randomState)
        >= generator.getSeaLevel();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_sleep")
  public void sleepInDuskwardKeepsSpawnButNotNight(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    ServerLevel overworld = helper.getLevel();
    long originalTime = overworld.getDayTime();
    BlockPos bedFoot = new BlockPos(104, 300, 104);
    BlockPos bedHead = bedFoot.east();
    BlockPos stand = bedFoot.south();
    ChunkPos chunk = new ChunkPos(bedFoot);
    boolean forced = forceTickingChunk(duskward, chunk);
    List<Component> actionBar = new ArrayList<>();
    Zombie zombie = null;
    try {
      for (BlockPos pos :
          BlockPos.betweenClosed(bedFoot.offset(-1, -1, -1), bedFoot.offset(2, 2, 2))) {
        duskward.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
      }
      for (int dx = -1; dx <= 2; dx++) {
        for (int dz = -1; dz <= 2; dz++) {
          duskward.setBlockAndUpdate(bedFoot.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
        }
      }
      BlockState bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.EAST);
      duskward.setBlockAndUpdate(bedFoot, bed.setValue(BedBlock.PART, BedPart.FOOT));
      duskward.setBlockAndUpdate(bedHead, bed.setValue(BedBlock.PART, BedPart.HEAD));
      ServerPlayer player = actionBarPlayer(duskward, actionBar);
      player.moveTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 0.0F, 0.0F);
      if (player.isCreative()) {
        helper.fail("Sleeper is still in creative mode");
      }
      overworld.setDayTime(14000);
      duskward.updateSkyBrightness();
      zombie = EntityType.ZOMBIE.create(duskward);
      if (zombie == null) {
        helper.fail("Could not create a Zombie");
      }
      zombie.setNoAi(true);
      zombie.moveTo(bedFoot.getX() + 0.5, bedFoot.getY(), bedFoot.getZ() - 0.5, 0.0F, 0.0F);
      duskward.addFreshEntity(zombie);
      if (!zombie.isPreventingPlayerRest(player)) {
        helper.fail("Zombie beside the bed does not prevent rest");
      }
      assertSleepBlocked(helper, duskward, overworld, player, bedFoot, actionBar, 14000, false);
      assertSleepBlocked(helper, duskward, overworld, player, bedFoot, actionBar, 1000, true);
    } finally {
      if (zombie != null) {
        zombie.discard();
      }
      for (BlockPos pos :
          BlockPos.betweenClosed(bedFoot.offset(-1, -1, -1), bedFoot.offset(2, 2, 2))) {
        duskward.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
      }
      overworld.setDayTime(originalTime);
      duskward.updateSkyBrightness();
      if (forced) {
        duskward.setChunkForced(chunk.x, chunk.z, false);
      }
    }
    helper.succeed();
  }

  private static void assertSleepBlocked(
      GameTestHelper helper,
      ServerLevel duskward,
      ServerLevel overworld,
      ServerPlayer player,
      BlockPos bedFoot,
      List<Component> actionBar,
      long time,
      boolean expectDay) {
    overworld.setDayTime(time);
    duskward.updateSkyBrightness();
    if (duskward.isDay() != expectDay) {
      helper.fail("Duskward isDay was " + duskward.isDay() + " at time " + time);
    }
    player.setRespawnPosition(duskward.dimension(), null, 0.0F, false, false);
    actionBar.clear();
    var result = player.startSleepInBed(bedFoot);
    if (result.left().orElse(null) != Player.BedSleepingProblem.OTHER_PROBLEM) {
      helper.fail("Sleeping in the Duskward at time " + time + " returned " + result);
    }
    if (player.isSleeping()) {
      helper.fail("Player slept in the Duskward at time " + time);
    }
    if (!duskward.dimension().equals(player.getRespawnDimension())
        || !bedFoot.equals(player.getRespawnPosition())) {
      helper.fail("Sleeping in the Duskward at time " + time + " did not set the respawn point");
    }
    if (actionBar.size() != 1
        || !(actionBar.get(0).getContents() instanceof TranslatableContents contents)
        || !contents.getKey().equals("message.duskward.no_sleep")) {
      helper.fail(
          "Sleeping in the Duskward at time " + time + " did not send the no-sleep message");
    }
  }

  private static ServerPlayer actionBarPlayer(ServerLevel level, List<Component> actionBar) {
    var worldData = level.getServer().getWorldData();
    GameType originalWorldMode = worldData.getGameType();
    // The player constructor searches spawn chunks unless the world type is adventure.
    worldData.setGameType(GameType.ADVENTURE);
    ServerPlayer player;
    try {
      player =
          new ServerPlayer(
              level.getServer(), level, new GameProfile(UUID.randomUUID(), "action_bar"));
    } finally {
      worldData.setGameType(originalWorldMode);
    }
    player.connection =
        new ServerGamePacketListenerImpl(
            level.getServer(), new Connection(PacketFlow.SERVERBOUND), player) {
          @Override
          public void send(Packet<?> packet) {
            recordActionBar(packet, actionBar);
          }

          @Override
          public void send(Packet<?> packet, PacketSendListener listener) {
            recordActionBar(packet, actionBar);
          }
        };
    player.setGameMode(GameType.SURVIVAL);
    return player;
  }

  private static void recordActionBar(Packet<?> packet, List<Component> messages) {
    if (packet instanceof ClientboundSystemChatPacket chat && chat.overlay()) {
      messages.add(chat.content());
    }
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_simultaneous_arrival")
  public void simultaneousArrivalPlacesPlayersApart(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    ServerLevel overworld = helper.getLevel();
    helper.setBlock(2, 1, 2, Blocks.STONE);
    helper.setBlock(3, 1, 2, Blocks.STONE);
    ServerPlayer first = helper.makeMockServerPlayerInLevel();
    ServerPlayer second = helper.makeMockServerPlayerInLevel();
    BlockPos firstStand = helper.absolutePos(new BlockPos(2, 2, 2));
    BlockPos secondStand = helper.absolutePos(new BlockPos(3, 2, 2));
    first.moveTo(firstStand.getX() + 0.5, firstStand.getY(), firstStand.getZ() + 0.5);
    second.moveTo(secondStand.getX() + 0.5, secondStand.getY(), secondStand.getZ() + 0.5);
    BlockPos surface = DuskwardPortalHelper.ensureArrival(overworld.getServer());
    if (surface == null) {
      helper.fail("Arrival platform was not built");
    }
    DuskwardConfig config = new DuskwardConfig();
    DuskwardPortalHelper.sendThroughPortal(first, overworld, config);
    DuskwardPortalHelper.sendThroughPortal(second, overworld, config);
    if (first.level() != duskward || second.level() != duskward) {
      helper.fail("Both mock players did not enter the Duskward on the same tick");
    }
    if (first.position().equals(second.position())
        || first.getBoundingBox().intersects(second.getBoundingBox())) {
      helper.fail(
          "Arriving players overlapped at " + first.position() + " and " + second.position());
    }
    assertOnArrivalPlatform(helper, duskward, surface, first);
    assertOnArrivalPlatform(helper, duskward, surface, second);
    overworld.getServer().getPlayerList().remove(first);
    overworld.getServer().getPlayerList().remove(second);
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_return_landing")
  public void returnLandingFindsSupportedFloor(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    ServerLevel overworld = helper.getLevel();
    helper.setBlock(2, 1, 2, Blocks.STONE);
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    BlockPos stand = helper.absolutePos(new BlockPos(2, 2, 2));
    player.moveTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5);
    DuskwardConfig config = new DuskwardConfig();
    DuskwardPortalHelper.sendThroughPortal(player, overworld, config);
    if (player.level() != duskward) {
      helper.fail("Mock player could not enter the Duskward");
    }
    DuskwardState state = DuskwardState.get(overworld.getServer());
    state.addNight(player.getUUID());
    state.startNight(List.of(player.getUUID()));
    var returnPoint = state.getReturnPoint(player.getUUID());
    // Clear the return search volume and all possible supports.
    for (int x = 0; x <= 4; x++) {
      for (int y = 0; y <= 3; y++) {
        for (int z = 0; z <= 4; z++) {
          helper.setBlock(x, y, z, Blocks.AIR);
        }
      }
    }
    player.setPortalCooldown(0);
    DuskwardPortalHelper.sendThroughPortal(player, duskward, config);
    if (player.level() != duskward
        || !returnPoint.equals(state.getReturnPoint(player.getUUID()))
        || player.getPortalCooldown() != config.portalCooldownTicks
        || state.getNights(player.getUUID()) != 1
        || !state.isParticipant(player.getUUID())) {
      helper.fail("Refused return changed the player or night state");
    }
    helper.setBlock(1, 1, 2, Blocks.STONE_SLAB);
    DuskwardPortalHelper.sendThroughPortal(player, duskward, config);
    BlockPos slab = helper.absolutePos(new BlockPos(1, 1, 2));
    if (player.level() != overworld
        || !player.blockPosition().equals(slab)
        || player.getY() != slab.getY() + 0.5
        || state.getNights(player.getUUID()) != 0) {
      helper.fail("Return did not land half-height on the slab and reset the streak");
    }
    overworld.getServer().getPlayerList().remove(player);
    helper.succeed();
  }

  private static void assertOnArrivalPlatform(
      GameTestHelper helper, ServerLevel duskward, BlockPos surface, ServerPlayer player) {
    BlockPos feet = player.blockPosition();
    int dx = feet.getX() - surface.getX();
    int dz = feet.getZ() - surface.getZ();
    if (feet.getY() != surface.getY() + 1 || dx < -2 || dx > 2 || dz < -2 || dz > 2) {
      helper.fail("Player did not land on the arrival platform: " + feet);
    }
    BlockPos floor = feet.below();
    BlockState state = duskward.getBlockState(floor);
    if (state.isAir() || state.getCollisionShape(duskward, floor).isEmpty()) {
      helper.fail("Arrival platform has no solid floor under " + feet);
    }
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_spawner")
  public void spawnerScalesAndDawnClears(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    DuskwardConfig config = new DuskwardConfig();
    BlockPos surface = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    BlockPos spawnPos = surface.offset(-1, 1, 0);
    helper.getLevel().setDayTime(14000);
    Mob night1 =
        DuskwardSpawner.spawnMobAt(duskward, MobKind.ZOMBIE, spawnPos, 1, config, duskward.random);
    Mob night6 =
        DuskwardSpawner.spawnMobAt(
            duskward, MobKind.ZOMBIE, surface.offset(-2, 1, 0), 6, config, duskward.random);
    if (night1 == null || night6 == null) {
      helper.fail("Could not spawn test zombies");
    }
    float health1 = night1.getMaxHealth();
    float health6 = night6.getMaxHealth();
    if (health1 < 18.0F || health1 > 22.0F) {
      helper.fail("Night 1 zombie health was " + health1);
    }
    if (health6 < 24.0F || health6 > 27.0F) {
      helper.fail("Night 6 zombie health was " + health6);
    }
    if (night6.getAttributeValue(Attributes.ATTACK_DAMAGE) <= 3.0) {
      helper.fail("Night 6 zombie damage did not scale");
    }
    if (!night1.getTags().contains(DuskwardSpawner.MOB_TAG)
        || !night6.getTags().contains(DuskwardSpawner.MOB_TAG)) {
      helper.fail("Spawned mobs were not tagged");
    }
    Zombie clearTarget = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 3, 1);
    clearTarget.addTag(DuskwardSpawner.MOB_TAG);
    DuskwardSpawner.clearAll(helper.getLevel());
    if (!clearTarget.isRemoved()) {
      helper.fail("clearAll did not discard a tagged mob");
    }
    Mob nightLoad =
        net.minecraft.world.entity.EntityType.ZOMBIE.spawn(
            duskward, spawnPos, net.minecraft.world.entity.MobSpawnType.EVENT);
    if (nightLoad == null) {
      helper.fail("Could not spawn night load zombie");
    }
    net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD
        .invoker()
        .onLoad(nightLoad, duskward);
    if (!nightLoad.getTags().contains(DuskwardSpawner.MOB_TAG)) {
      helper.fail("Hostile loaded at night was not tagged for dawn cleanup");
    }
    helper.getLevel().setDayTime(1000);
    Mob dayMob =
        DuskwardSpawner.spawnMobAt(duskward, MobKind.ZOMBIE, spawnPos, 1, config, duskward.random);
    if (dayMob == null) {
      helper.fail("Could not spawn day zombie");
    }
    net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD
        .invoker()
        .onLoad(dayMob, duskward);
    if (dayMob.isRemoved()) {
      helper.fail("Hostile mob was removed by the entity load callback instead of the day tick");
    }
    net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.START_WORLD_TICK
        .invoker()
        .onStartTick(duskward);
    if (!dayMob.isRemoved()) {
      helper.fail("Hostile mob survived in the Duskward during the day");
    }
    night1.discard();
    night6.discard();
    nightLoad.discard();
    dayMob.discard();
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_cave")
  public void waveSpawnsUnderTheRoof(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    BlockPos center = helper.absolutePos(new BlockPos(3, 2, 3));
    player.moveTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
    for (int x = 0; x <= 6; x++) {
      for (int z = 0; z <= 6; z++) {
        helper.setBlock(x, 1, z, ModBlocks.DUSKSLATE);
        helper.setBlock(x, 5, z, ModBlocks.DUSKSLATE);
      }
    }
    DuskwardConfig config = new DuskwardConfig();
    config.spawnMinRadius = 2;
    config.spawnMaxRadius = 2;
    var worldData = level.getServer().getWorldData();
    Difficulty previousDifficulty = worldData.getDifficulty();
    worldData.setDifficulty(Difficulty.PEACEFUL);
    try {
      int spawned =
          DuskwardSpawner.spawnCycleForPlayer(
              level, player, 1, config, net.minecraft.util.RandomSource.create(41L));
      if (spawned != 0) {
        helper.fail("Peaceful spawned " + spawned + " enemies");
      }
    } finally {
      worldData.setDifficulty(previousDifficulty);
    }
    assertWaveHeight(helper, player, config, center.getY());
    for (int x = 0; x <= 6; x++) {
      for (int z = 0; z <= 6; z++) {
        if (x != 3 || z != 3) {
          helper.setBlock(x, 5, z, Blocks.AIR);
        }
      }
    }
    assertWaveHeight(helper, player, config, center.getY());
    for (int x = 0; x <= 6; x++) {
      for (int z = 0; z <= 6; z++) {
        helper.setBlock(x, 5, z, ModBlocks.DUSKSLATE);
      }
    }
    helper.setBlock(3, 5, 3, Blocks.AIR);
    assertWaveHeight(helper, player, config, center.getY() + 4);
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_wave_limits")
  public void wavesKeepToTheirNearbyLimits(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    BlockPos center = helper.absolutePos(new BlockPos(3, 2, 3));
    player.moveTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
    for (int x = 0; x <= 6; x++) {
      for (int z = 0; z <= 6; z++) {
        helper.setBlock(x, 1, z, ModBlocks.DUSKSLATE);
      }
    }
    DuskwardConfig config = new DuskwardConfig();
    config.spawnMinRadius = 2;
    config.spawnMaxRadius = 2;
    config.spawnCapRadius = 6;
    config.maxNearbyRanged = 1;
    config.maxNearbyWraiths = 3;
    var random = net.minecraft.util.RandomSource.create(41L);
    try {
      DuskwardSpawner.spawnMobAt(level, MobKind.SKELETON, center, 11, config, random);
      for (int i = 0; i < config.maxNearbyWraiths; i++) {
        DuskwardSpawner.spawnMobAt(level, MobKind.DUSKWRAITH, center, 11, config, random);
      }
      int spawned = 0;
      for (int cycle = 0; cycle < 6; cycle++) {
        spawned += DuskwardSpawner.spawnCycleForPlayer(level, player, 11, config, random);
      }
      List<Mob> wave = taggedMobs(level, player);
      long wraiths = wave.stream().filter(DuskwraithEntity.class::isInstance).count();
      // A spider can bring its own skeleton rider, which no wave chose.
      long ranged =
          wave.stream()
              .filter(mob -> !mob.isPassenger() && RANGED_MOBS.contains(mob.getType()))
              .count();
      if (spawned == 0 || wraiths != 3 || ranged != 1) {
        helper.fail(spawned + " spawned, " + wraiths + " Duskwraiths, " + ranged + " ranged mobs");
      }
      wave.forEach(Mob::discard);
      for (int i = 0; i < Escalation.mobCap(1, config); i++) {
        DuskwardSpawner.spawnMobAt(level, MobKind.DUSKWRAITH, center, 1, config, random)
            .addTag(DuskwardSpawner.IDLE_WRAITH_TAG);
      }
      if (DuskwardSpawner.spawnCycleForPlayer(level, player, 1, config, random) == 0) {
        helper.fail("Duskwraiths sent for a hider stopped the wave");
      }
    } finally {
      taggedMobs(level, player).forEach(Mob::discard);
    }
    helper.succeed();
  }

  private static final Set<net.minecraft.world.entity.EntityType<?>> RANGED_MOBS =
      Set.of(
          net.minecraft.world.entity.EntityType.SKELETON,
          net.minecraft.world.entity.EntityType.WITCH,
          net.minecraft.world.entity.EntityType.BLAZE,
          net.minecraft.world.entity.EntityType.PILLAGER,
          net.minecraft.world.entity.EntityType.EVOKER);

  private static List<Mob> taggedMobs(ServerLevel level, ServerPlayer player) {
    return level.getEntitiesOfClass(
        Mob.class,
        player.getBoundingBox().inflate(6),
        mob -> mob.getTags().contains(DuskwardSpawner.MOB_TAG));
  }

  private static void assertWaveHeight(
      GameTestHelper helper, ServerPlayer player, DuskwardConfig config, int expectedY) {
    ServerLevel level = helper.getLevel();
    int spawned =
        DuskwardSpawner.spawnCycleForPlayer(
            level, player, 1, config, net.minecraft.util.RandomSource.create(41L));
    int inside = 0;
    List<Mob> wave = taggedMobs(level, player);
    for (Mob mob : wave) {
      if (!mob.isPassenger() && mob.blockPosition().getY() == expectedY) {
        inside++;
      }
    }
    wave.forEach(Mob::discard);
    if (spawned != 2 || inside != 2) {
      helper.fail("Expected both enemies at " + expectedY + ", found " + inside);
    }
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_streak")
  public void streakTracksNightsAndLeavingResets(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    BlockPos surface = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    Vec3 target = new Vec3(surface.getX() + 0.5, surface.getY() + 1.0, surface.getZ() + 0.5);
    Entity moved =
        FabricDimensions.teleport(player, duskward, new PortalInfo(target, Vec3.ZERO, 0.0F, 0.0F));
    if (moved == null || moved.level() != duskward) {
      helper.fail("Mock player could not enter the Duskward");
    }
    DuskwardState state = DuskwardState.get(helper.getLevel().getServer());
    state.resetNights(player.getUUID());

    ServerLevel overworld = helper.getLevel();
    overworld.setDayTime(1000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    overworld.setDayTime(14000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    if (state.getNights(player.getUUID()) != 0) {
      helper.fail("Streak changed during the night");
    }
    overworld.setDayTime(22700);
    player.setGameMode(GameType.SURVIVAL);
    Mob hostile =
        DuskwardSpawner.spawnMobAt(
            duskward, MobKind.ZOMBIE, surface.above(), 1, new DuskwardConfig(), duskward.random);
    if (hostile == null) {
      helper.fail("Could not spawn a hostile for the hunt");
      return;
    }
    hostile.hurt(duskward.damageSources().playerAttack(player), 2.0F);
    hostile.hurt(duskward.damageSources().fall(), 1000.0F);
    DuskwardTracker.tickDuskwardLevel(duskward);
    if (state.encounterTime(overworld.getDayTime()) != 22900) {
      helper.fail("Expected exactly 200 ticks for the indirect kill");
    }
    overworld.setDayTime(22960);
    DuskwardTracker.tickDuskwardLevel(duskward);
    if (overworld.getDayTime() != 22960 || DuskwardTracker.isEncounterNight(duskward)) {
      helper.fail("The kill should finish only the Duskward encounter");
    }
    overworld.setDayTime(1000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    if (state.getNights(player.getUUID()) != 1) {
      helper.fail("Survived night did not raise streak: " + state.getNights(player.getUUID()));
    }
    var commands = overworld.getServer().getCommands();
    var source = player.createCommandSourceStack();
    if (commands.performPrefixedCommand(source, "duskward") != 1
        || commands.performPrefixedCommand(source, "duskward status") != 1) {
      helper.fail("Both status commands should return one survived night");
    }
    DuskwardTracker.tickServer(helper.getLevel().getServer());
    if (state.getNights(player.getUUID()) != 1) {
      helper.fail("Streak reset while still in the Duskward");
    }
    DuskwardPortalHelper.sendThroughPortal(player, duskward, new DuskwardConfig());
    if (player.level().dimension().equals(DuskwardDimension.LEVEL_KEY)) {
      helper.fail("Player did not leave the Duskward");
    }
    if (state.getNights(player.getUUID()) != 0) {
      helper.fail("Leaving the Duskward did not reset the streak");
    }
    if (state.getBest(player.getUUID()) != 1) {
      helper.fail("Best streak was lost when the streak reset: " + state.getBest(player.getUUID()));
    }
    overworld.setDayTime(1000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    overworld.setDayTime(14000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    Entity reentered =
        FabricDimensions.teleport(player, duskward, new PortalInfo(target, Vec3.ZERO, 0.0F, 0.0F));
    if (reentered == null || reentered.level() != duskward) {
      helper.fail("Mock player could not re-enter the Duskward");
    }
    overworld.setDayTime(1000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    if (state.getNights(player.getUUID()) != 0) {
      helper.fail("A late entrant was credited with surviving the night");
    }
    overworld.getServer().getPlayerList().remove(player);
    helper.succeed();
  }

  @GameTest(
      template = FabricGameTest.EMPTY_STRUCTURE,
      batch = "duskward_spectator",
      timeoutTicks = 2000)
  public void spectatorForfeitsNightWithoutLosingStreak(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    BlockPos floor = new BlockPos(8, 179, 8);
    var chunk = new net.minecraft.world.level.ChunkPos(floor);
    boolean forced = forceTickingChunk(duskward, chunk);
    helper
        .startSequence()
        .thenWaitUntil(() ->
            helper.assertTrue(
                duskward.isPositionEntityTicking(floor), "Wave platform is not ticking"))
        .thenExecute(() -> {
          try {
            checkSpectatorWaves(helper, duskward, floor);
          } finally {
            if (forced) duskward.setChunkForced(chunk.x, chunk.z, false);
          }
        })
        .thenSucceed();
  }

  private static void checkSpectatorWaves(
      GameTestHelper helper, ServerLevel duskward, BlockPos floor) {
    ServerLevel overworld = helper.getLevel();
    DuskwardState state = DuskwardState.get(overworld.getServer());
    DuskwardConfig config = DuskwardConfig.active();
    int originalSpawnMinRadius = config.spawnMinRadius;
    int originalSpawnMaxRadius = config.spawnMaxRadius;
    int waveTicks = Escalation.spawnIntervalTicks(1, config);
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    Iterable<BlockPos> platform =
        BlockPos.betweenClosed(floor.offset(-3, 0, -3), floor.offset(3, 0, 3));
    try {
      config.spawnMinRadius = 2;
      config.spawnMaxRadius = 2;
      platform.forEach(pos -> duskward.setBlock(pos, Blocks.STONE.defaultBlockState(), 3));
      Vec3 target = Vec3.atBottomCenterOf(floor.above());
      Entity moved =
          FabricDimensions.teleport(
              player, duskward, new PortalInfo(target, Vec3.ZERO, 0.0F, 0.0F));
      if (moved == null || moved.level() != duskward) {
        helper.fail("Mock player could not enter the Duskward");
      }
      state.resetNights(player.getUUID());
      state.removeParticipant(player.getUUID());
      overworld.setDayTime(1000);
      DuskwardTracker.tickDuskwardLevel(duskward);
      setMode(helper, player, GameType.SPECTATOR);
      overworld.setDayTime(14000);
      tickWave(duskward, waveTicks);
      if (state.isParticipant(player.getUUID()) || DuskwardHud.hasBar(player.getUUID())) {
        helper.fail("Spectator joined the night");
      }
      if (DuskwardSpawner.countNearby(duskward, player, config.spawnCapRadius) != 0) {
        helper.fail("Spectator night spawned nearby enemies");
      }
      overworld.setDayTime(1000);
      DuskwardTracker.tickDuskwardLevel(duskward);
      if (state.isParticipant(player.getUUID()) || state.getNights(player.getUUID()) != 0) {
        helper.fail("Spectator earned credit for the night");
      }
      setMode(helper, player, GameType.SURVIVAL);
      overworld.setDayTime(14000);
      tickWave(duskward, waveTicks);
      if (!state.isParticipant(player.getUUID()) || !DuskwardHud.hasBar(player.getUUID())) {
        helper.fail("Survivor did not join the night with a boss bar");
      }
      if (DuskwardSpawner.countNearby(duskward, player, config.spawnCapRadius) <= 0) {
        helper.fail("Survivor night did not spawn nearby enemies");
      }
      overworld.setDayTime(1000);
      DuskwardTracker.tickDuskwardLevel(duskward);
      if (state.isParticipant(player.getUUID()) || state.getNights(player.getUUID()) != 1) {
        helper.fail("Surviving a full night did not earn one night");
      }
      overworld.setDayTime(14000);
      DuskwardTracker.tickDuskwardLevel(duskward);
      if (!state.isParticipant(player.getUUID())) {
        helper.fail("Survivor did not join the following night");
      }
      setMode(helper, player, GameType.SPECTATOR);
      DuskwardTracker.tickServer(overworld.getServer());
      if (state.isParticipant(player.getUUID())
          || DuskwardHud.hasBar(player.getUUID())
          || state.getNights(player.getUUID()) != 1) {
        helper.fail("Switching to Spectator kept the night or lost the streak");
      }
      setMode(helper, player, GameType.SURVIVAL);
      overworld.setDayTime(1000);
      DuskwardTracker.tickDuskwardLevel(duskward);
      if (state.getNights(player.getUUID()) != 1 || state.getBest(player.getUUID()) != 1) {
        helper.fail("Spectator night changed the streak: " + state.getNights(player.getUUID()));
      }
    } finally {
      config.spawnMinRadius = originalSpawnMinRadius;
      config.spawnMaxRadius = originalSpawnMaxRadius;
      player.setGameMode(GameType.SPECTATOR);
      DuskwardTracker.tickServer(overworld.getServer());
      DuskwardSpawner.clearAll(duskward);
      platform.forEach(pos -> duskward.setBlock(pos, Blocks.AIR.defaultBlockState(), 3));
      state.resetNights(player.getUUID());
      overworld.getServer().getPlayerList().remove(player);
    }
  }

  private static void tickWave(ServerLevel duskward, int ticks) {
    for (int i = 0; i < ticks; i++) {
      DuskwardTracker.tickDuskwardLevel(duskward);
    }
  }

  private static void setMode(GameTestHelper helper, ServerPlayer player, GameType mode) {
    player.setGameMode(mode);
    // The mock player overrides isSpectator() to always return false.
    if (player.gameMode.getGameModeForPlayer() != mode) {
      helper.fail("Mock player did not switch to " + mode);
    }
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_disconnect")
  public void disconnectRemovesParticipantAndKeepsCompletedNights(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    ServerLevel overworld = helper.getLevel();
    DuskwardState state = DuskwardState.get(overworld.getServer());

    ServerPlayer disconnected = helper.makeMockServerPlayerInLevel();
    ServerPlayer guest = helper.makeMockServerPlayerInLevel();
    for (ServerPlayer player : List.of(disconnected, guest)) {
      DuskwardPortalHelper.sendThroughPortal(player, overworld, new DuskwardConfig());
      if (player.level() != duskward) {
        helper.fail("Mock player could not enter the Duskward");
      }
    }
    state.addNight(disconnected.getUUID());
    state.startNight(List.of(disconnected.getUUID(), guest.getUUID()));
    disconnected.disconnect();
    overworld.getServer().getPlayerList().remove(disconnected);
    if (state.isParticipant(disconnected.getUUID())) {
      helper.fail("Disconnected player stayed eligible for night credit");
    }
    if (!state.isParticipant(guest.getUUID())) {
      helper.fail("Disconnect removed another participant");
    }
    if (state.getNights(disconnected.getUUID()) != 1
        || state.getBest(disconnected.getUUID()) != 1) {
      helper.fail("Disconnect lost completed nights");
    }

    overworld.getServer().getPlayerList().remove(guest);
    if (!state.isParticipant(guest.getUUID())) {
      helper.fail("Player list removal without disconnect dropped a LAN guest");
    }
    state.clearParticipants();
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_blocks")
  public void duskslateBuildingSetCraftsAndRegisters(GameTestHelper helper) {
    Map<String, Item> expectedItems =
        Map.of(
            "duskslate", ModItems.DUSKSLATE,
            "duskslate_stairs", ModItems.DUSKSLATE_STAIRS,
            "duskslate_slab", ModItems.DUSKSLATE_SLAB,
            "duskslate_wall", ModItems.DUSKSLATE_WALL);
    for (Map.Entry<String, Item> entry : expectedItems.entrySet()) {
      ResourceLocation id = new ResourceLocation("duskward", entry.getKey());
      if (!BuiltInRegistries.BLOCK.containsKey(id)
          || !BuiltInRegistries.ITEM.containsKey(id)
          || BuiltInRegistries.ITEM.get(id) != entry.getValue()) {
        helper.fail("Missing registered block or item for " + id);
      }
    }
    RecipeManager recipes = helper.getLevel().getRecipeManager();
    Map<String, Item> expectedRecipes =
        Map.of(
            "duskslate_stairs", ModItems.DUSKSLATE_STAIRS,
            "duskslate_slab", ModItems.DUSKSLATE_SLAB,
            "duskslate_wall", ModItems.DUSKSLATE_WALL,
            "duskslate_stairs_from_duskslate_stonecutting", ModItems.DUSKSLATE_STAIRS,
            "duskslate_slab_from_duskslate_stonecutting", ModItems.DUSKSLATE_SLAB,
            "duskslate_wall_from_duskslate_stonecutting", ModItems.DUSKSLATE_WALL);
    for (Map.Entry<String, Item> entry : expectedRecipes.entrySet()) {
      ResourceLocation id = new ResourceLocation("duskward", entry.getKey());
      Recipe<?> recipe =
          recipes.byKey(id).orElseThrow(() -> new AssertionError("Missing recipe " + id));
      ItemStack result = recipe.getResultItem(helper.getLevel().registryAccess());
      if (!result.is(entry.getValue()) || result.getCount() < 1) {
        helper.fail("Recipe " + id + " has wrong result " + result);
      }
    }
    if (!ModBlocks.DUSKSLATE_SLAB.defaultBlockState().is(BlockTags.SLABS)
        || !ModBlocks.DUSKSLATE_STAIRS.defaultBlockState().is(BlockTags.STAIRS)
        || !ModItems.DUSKSLATE_SLAB.getDefaultInstance().is(ItemTags.SLABS)
        || !ModItems.DUSKSLATE_STAIRS.getDefaultInstance().is(ItemTags.STAIRS)
        || !ModItems.DUSKSLATE_WALL.getDefaultInstance().is(ItemTags.WALLS)) {
      helper.fail("Duskslate building blocks or items are missing their vanilla tags");
    }
    ServerLevel level = helper.getLevel();
    BlockPos left = helper.absolutePos(new BlockPos(1, 2, 2));
    BlockPos middle = helper.absolutePos(new BlockPos(2, 2, 2));
    BlockPos right = helper.absolutePos(new BlockPos(3, 2, 2));
    level.setBlockAndUpdate(right, ModBlocks.DUSKSLATE_WALL.defaultBlockState());
    level.setBlockAndUpdate(middle, ModBlocks.DUSKSLATE_WALL.defaultBlockState());
    level.setBlockAndUpdate(left, Blocks.COBBLESTONE_WALL.defaultBlockState());
    if (level.getBlockState(middle).getValue(WallBlock.WEST_WALL) == WallSide.NONE
        || level.getBlockState(right).getValue(WallBlock.WEST_WALL) == WallSide.NONE) {
      helper.fail("Duskslate walls did not connect to adjacent walls");
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_late_mobs")
  public void lateMobsSpawnAndBonusLootDrops(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    DuskwardConfig config = new DuskwardConfig();
    BlockPos surface = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    MobKind[] lateKinds = {MobKind.PHANTOM, MobKind.PILLAGER, MobKind.EVOKER};
    for (int i = 0; i < lateKinds.length; i++) {
      Mob mob =
          DuskwardSpawner.spawnMobAt(
              duskward, lateKinds[i], surface.offset(-1 + i, 1, 1), 11, config, duskward.random);
      if (mob == null) {
        helper.fail("Could not spawn late-night mob " + lateKinds[i]);
      }
      if (!mob.getTags().contains(DuskwardSpawner.MOB_TAG)
          || !mob.getTags().contains(DuskwardSpawner.nightTag(11))
          || DuskwardSpawner.storedNight(mob) != 11) {
        helper.fail("Spawned " + lateKinds[i] + " is missing its mob or night tag");
      }
      mob.discard();
    }
    Mob dropSource =
        DuskwardSpawner.spawnMobAt(
            duskward, MobKind.ZOMBIE, surface.offset(0, 1, 1), 5, config, duskward.random);
    if (dropSource == null) {
      helper.fail("Could not spawn bonus loot test zombie");
    }
    DuskwardSpawner.dropBonusLoot(duskward, dropSource);
    List<ItemEntity> drops =
        duskward.getEntitiesOfClass(
            ItemEntity.class,
            dropSource.getBoundingBox().inflate(1.5),
            item -> item.getItem().is(Items.AMETHYST_SHARD));
    if (drops.isEmpty()) {
      helper.fail("Bonus loot did not drop an amethyst shard");
    }
    for (ItemEntity drop : drops) {
      drop.discard();
    }
    dropSource.discard();
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_bossbar")
  public void nightBossBarTracksNightAndClears(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    ServerLevel overworld = helper.getLevel();
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    BlockPos surface = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    Vec3 target = new Vec3(surface.getX() + 0.5, surface.getY() + 1.0, surface.getZ() + 0.5);
    Entity moved =
        FabricDimensions.teleport(player, duskward, new PortalInfo(target, Vec3.ZERO, 0.0F, 0.0F));
    if (moved == null || moved.level() != duskward) {
      helper.fail("Mock player could not enter the Duskward");
    }
    overworld.setDayTime(1000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    if (DuskwardHud.hasBar(player.getUUID())) {
      helper.fail("Boss bar appeared during the day");
    }
    overworld.setDayTime(14000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    if (!DuskwardHud.hasBar(player.getUUID())) {
      helper.fail("Boss bar did not appear at night");
    }
    overworld.setDayTime(1000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    if (DuskwardHud.hasBar(player.getUUID())) {
      helper.fail("Boss bar stayed after dawn");
    }
    overworld.setDayTime(14000);
    DuskwardTracker.tickDuskwardLevel(duskward);
    DuskwardPortalHelper.sendThroughPortal(player, duskward, new DuskwardConfig());
    DuskwardTracker.tickServer(helper.getLevel().getServer());
    if (DuskwardHud.hasBar(player.getUUID())) {
      helper.fail("Boss bar stayed after leaving the Duskward");
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_advancements")
  public void advancementsLoadAndAwardWithStreaks(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    ServerLevel overworld = helper.getLevel();
    String[] paths = {
      DuskwardAdvancements.ROOT,
      DuskwardAdvancements.LIGHT_THE_WAY,
      DuskwardAdvancements.DUSKSLATE,
      DuskwardAdvancements.FIRST_DAWN,
      DuskwardAdvancements.ONE_WEEK,
      DuskwardAdvancements.TWO_WEEKS,
      "keep_the_dark_out"
    };
    for (String path : paths) {
      if (helper
              .getLevel()
              .getServer()
              .getAdvancements()
              .getAdvancement(new ResourceLocation("duskward", path))
          == null) {
        helper.fail("Missing advancement duskward:" + path);
      }
    }
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    DuskwardState state = DuskwardState.get(helper.getLevel().getServer());
    state.resetNights(player.getUUID());
    state.removeParticipant(player.getUUID());
    DuskwardPortalHelper.sendThroughPortal(player, overworld, new DuskwardConfig());
    assertDone(helper, player, DuskwardAdvancements.ROOT);
    DuskwardAdvancements.award(player, DuskwardAdvancements.LIGHT_THE_WAY);
    assertDone(helper, player, DuskwardAdvancements.LIGHT_THE_WAY);
    state.startNight(List.of(player.getUUID()));
    overworld.setDayTime(1000);
    DuskwardTracker.handleDawn(duskward, state);
    if (state.getNights(player.getUUID()) != 1) {
      helper.fail("Dawn did not credit the first night");
    }
    assertDone(helper, player, DuskwardAdvancements.FIRST_DAWN);
    for (int i = 1; i < 6; i++) {
      state.addNight(player.getUUID());
    }
    state.startNight(List.of(player.getUUID()));
    DuskwardTracker.handleDawn(duskward, state);
    if (state.getNights(player.getUUID()) != 7) {
      helper.fail("Dawn did not credit the seventh night: " + state.getNights(player.getUUID()));
    }
    assertDone(helper, player, DuskwardAdvancements.ONE_WEEK);
    for (int i = 7; i < 13; i++) {
      state.addNight(player.getUUID());
    }
    state.startNight(List.of(player.getUUID()));
    DuskwardTracker.handleDawn(duskward, state);
    if (state.getNights(player.getUUID()) != 14) {
      helper.fail("Dawn did not credit the fourteenth night");
    }
    assertDone(helper, player, DuskwardAdvancements.TWO_WEEKS);
    overworld.getServer().getPlayerList().remove(player);
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_death")
  public void deathOnDawnTickDoesNotAwardAnotherNight(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    ServerLevel overworld = helper.getLevel();
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    DuskwardState state = DuskwardState.get(overworld.getServer());
    try {
      DuskwardPortalHelper.sendThroughPortal(player, overworld, new DuskwardConfig());
      if (player.level() != duskward) helper.fail("Player did not enter Duskward");
      state.resetNights(player.getUUID());
      state.addNight(player.getUUID());
      int best = state.getBest(player.getUUID());
      state.startNight(List.of(player.getUUID()));
      player.setHealth(0);
      // The world tick processes dawn before the server tick clears the lost streak.
      DuskwardTracker.handleDawn(duskward, state);
      if (state.getNights(player.getUUID()) != 1 || state.getBest(player.getUUID()) != best) {
        helper.fail("Dawn credited a dead player");
      }
      DuskwardTracker.tickServer(overworld.getServer());
      if (state.getNights(player.getUUID()) != 0 || state.getBest(player.getUUID()) != best) {
        helper.fail("Death should reset only the current streak");
      }
    } finally {
      overworld.getServer().getPlayerList().remove(player);
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_lantern")
  public void minedDawnLanternKeepsItsCharge(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    Player player = helper.makeMockPlayer();
    int[] charges = {Lantern.MAX_CHARGE, 7, 0};
    for (int i = 0; i < charges.length; i++) {
      int charge = charges[i];
      // Each case has its own positions, so no tick left by another case can stand in for its own.
      BlockPos from = helper.absolutePos(new BlockPos(1, 2, 1 + 2 * i));
      BlockPos floor = helper.absolutePos(new BlockPos(5, 1, 1 + 2 * i));
      BlockPos to = floor.above();
      level.setBlock(floor, Blocks.STONE.defaultBlockState(), 3);
      BlockState placed =
          ModBlocks.DAWN_LANTERN.defaultBlockState().setValue(DawnLanternBlock.CHARGE, charge);
      level.setBlock(from, placed, 3);
      List<ItemStack> drops =
          Block.getDrops(placed, level, from, null, player, new ItemStack(Items.DIAMOND_PICKAXE));
      level.setBlock(from, Blocks.AIR.defaultBlockState(), 3);
      if (drops.size() != 1 || drops.get(0).getCount() != 1) {
        helper.fail("Mining a lantern should drop exactly one, got " + drops);
      }
      ItemStack lantern = drops.get(0);
      Component expectedCharge =
          Component.translatable("tooltip.duskward.lantern_charge", charge, Lantern.MAX_CHARGE);
      if (!lantern.getTooltipLines(player, TooltipFlag.Default.NORMAL).contains(expectedCharge)) {
        helper.fail("The mined lantern tooltip should show " + charge + " charges");
      }
      ItemStack numeric = new ItemStack(ModItems.DAWN_LANTERN);
      numeric
          .getOrCreateTagElement(BlockItem.BLOCK_STATE_TAG)
          .putInt(DawnLanternBlock.CHARGE.getName(), charge);
      if (!numeric.getTooltipLines(player, TooltipFlag.Default.NORMAL).contains(expectedCharge)) {
        helper.fail("Numeric block state should show " + charge + " charges too");
      }
      if (charge == 0
          && !ItemStack.isSameItemSameTags(lantern, new ItemStack(ModItems.DAWN_LANTERN))) {
        helper.fail("A spent lantern should stack with a new one, got " + lantern.getTag());
      }
      placeOn(player, lantern, floor);
      BlockState moved = level.getBlockState(to);
      if (!moved.is(ModBlocks.DAWN_LANTERN) || moved.getValue(DawnLanternBlock.CHARGE) != charge) {
        helper.fail("A lantern with charge " + charge + " was placed again as " + moved);
      }
      if (charge > 0 && !level.getBlockTicks().hasScheduledTick(to, ModBlocks.DAWN_LANTERN)) {
        helper.fail("A moved lantern does not burn its charge");
      }
    }
    helper.succeed();
  }

  @GameTest(
      template = FabricGameTest.EMPTY_STRUCTURE,
      batch = "duskward_lantern_burn",
      timeoutTicks = 1400)
  public void movingADawnLanternDoesNotDelayItsBurn(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    int period = DuskwardConfig.active().lanternTicksPerCharge;
    BlockPos first = helper.absolutePos(new BlockPos(1, 2, 1));
    BlockPos floor = helper.absolutePos(new BlockPos(5, 1, 5));
    level.setBlock(floor, Blocks.STONE.defaultBlockState(), 3);
    BlockState placed =
        ModBlocks.DAWN_LANTERN.defaultBlockState().setValue(DawnLanternBlock.CHARGE, 5);
    level.setBlock(first, placed, 3);
    long now = level.getGameTime();
    long burn = now - now % period + period;
    if (burn - now < 40) {
      burn += period;
    }
    int untilBurn = (int) (burn - now);
    long dayTime = level.getDayTime();
    level.setDayTime(6000);
    Player player = helper.makeMockPlayer();
    helper.runAfterDelay(
        untilBurn - 20,
        () -> {
          ItemStack lantern =
              Block.getDrops(
                      level.getBlockState(first),
                      level,
                      first,
                      null,
                      player,
                      new ItemStack(Items.DIAMOND_PICKAXE))
                  .get(0);
          level.setBlock(first, Blocks.AIR.defaultBlockState(), 3);
          placeOn(player, lantern, floor);
          level.setDayTime(15000);
        });
    helper.runAfterDelay(
        untilBurn + 5,
        () -> {
          BlockState moved = level.getBlockState(floor.above());
          level.setDayTime(dayTime);
          if (!moved.is(ModBlocks.DAWN_LANTERN) || moved.getValue(DawnLanternBlock.CHARGE) != 4) {
            helper.fail("A lantern moved just before it was due to burn kept its charge: " + moved);
          }
          helper.succeed();
        });
  }

  private static void placeOn(Player player, ItemStack stack, BlockPos floor) {
    player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    stack.useOn(
        new UseOnContext(
            player,
            InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(floor), Direction.UP, floor, false)));
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_lantern")
  public void dawnLanternChargesDrainsAndWards(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos lantern = helper.absolutePos(new BlockPos(2, 2, 2));
    BlockPos near = lantern.offset(10, 0, -10);
    BlockPos far = lantern.offset(20, 0, 0);
    level.setBlock(lantern, ModBlocks.DAWN_LANTERN.defaultBlockState(), 3);
    if (DawnLanternBlock.isWarded(level, near, 12)) {
      helper.fail("An uncharged lantern warded its surroundings");
    }
    Player player = helper.makeMockPlayer();
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.DUSK_ESSENCE, 3));
    BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(lantern), Direction.UP, lantern, false);
    for (int use = 0; use < 2; use++) {
      level.getBlockState(lantern).use(level, player, InteractionHand.MAIN_HAND, hit);
    }
    int charge = level.getBlockState(lantern).getValue(DawnLanternBlock.CHARGE);
    if (charge != Lantern.MAX_CHARGE) {
      helper.fail("Two essence should fill the lantern, charge is " + charge);
    }
    if (player.getItemInHand(InteractionHand.MAIN_HAND).getCount() != 1) {
      helper.fail("Essence was spent on a full lantern or not at all");
    }
    if (!DawnLanternBlock.isWarded(level, near, 12) || DawnLanternBlock.isWarded(level, far, 12)) {
      helper.fail("The ward does not match the lantern radius");
    }
    if (level.getBlockState(lantern).getLightEmission() == 0) {
      helper.fail("A charged lantern gives no light");
    }
    long time = level.getDayTime();
    level.setDayTime(6000);
    level.getBlockState(lantern).tick(level, lantern, level.random);
    if (level.getBlockState(lantern).getValue(DawnLanternBlock.CHARGE) != Lantern.MAX_CHARGE) {
      helper.fail("The lantern drained in daylight");
    }
    level.setDayTime(time);
    level.setBlock(lantern, ModBlocks.DAWN_LANTERN.defaultBlockState(), 3);
    if (DawnLanternBlock.isWarded(level, near, 12)) {
      helper.fail("A spent lantern still wards");
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_waystone")
  public void waystoneBuildsFloorAndLightsLantern(GameTestHelper helper) {
    ServerLevel server = helper.getLevel();
    // A live ServerLevel would call onPlace and mask missing worldgen ticks.
    ProtoChunk chunk =
        new ProtoChunk(
            new ChunkPos(0, 0),
            UpgradeData.EMPTY,
            server,
            server.registryAccess().registryOrThrow(Registries.BIOME),
            null);
    chunk.setStatus(ChunkStatus.CARVERS);
    WorldGenRegion level = new WorldGenRegion(server, List.of(chunk), ChunkStatus.FEATURES, 0);
    BlockPos origin = new BlockPos(8, 64, 8);
    for (int dx = -2; dx <= 2; dx++) {
      for (int dz = -2; dz <= 2; dz++) {
        BlockPos floor = origin.offset(dx, -1, dz);
        level.setBlock(floor.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(floor, ModBlocks.GLOAM_TURF.defaultBlockState(), 3);
      }
    }
    BlockPos corner = origin.offset(-2, -1, -2);
    level.setBlock(corner, Blocks.AIR.defaultBlockState(), 3);
    level.setBlock(corner.below(), Blocks.AIR.defaultBlockState(), 3);
    level.setBlock(corner.below(2), Blocks.STONE.defaultBlockState(), 3);
    if (!ModFeatures.WAYSTONE.place(
        NoneFeatureConfiguration.INSTANCE,
        level,
        server.getChunkSource().getGenerator(),
        server.random,
        origin)) {
      helper.fail("Waystone did not place on a supported site");
    }
    for (int dx = -2; dx <= 2; dx++) {
      for (int dz = -2; dz <= 2; dz++) {
        BlockPos floor = origin.offset(dx, -1, dz);
        if (!level.getBlockState(floor).is(ModBlocks.DUSKSLATE)) {
          helper.fail("Waystone floor is incomplete at " + floor);
        }
      }
    }
    if (!level.getBlockState(corner.below(2)).is(Blocks.STONE)
        || !level.getBlockState(corner.below()).is(ModBlocks.DUSKSLATE)) {
      helper.fail("Waystone corner is not supported");
    }
    BlockPos lantern = origin.above();
    BlockState state = level.getBlockState(lantern);
    if (!state.is(ModBlocks.DAWN_LANTERN) || state.getValue(DawnLanternBlock.CHARGE) <= 0) {
      helper.fail("Waystone has no charged Dawn Lantern above its center");
    }
    if (!chunk.getBlockTicks().hasScheduledTick(lantern, ModBlocks.DAWN_LANTERN)) {
      helper.fail("Waystone lantern is missing its scheduled tick");
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_wraith")
  public void duskwraithSpawnsBlindsAndDropsEssence(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    DuskwardConfig config = new DuskwardConfig();
    BlockPos surface = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    if (!Escalation.unlockedMobs(4).contains(MobKind.DUSKWRAITH)
        || Escalation.unlockedMobs(3).contains(MobKind.DUSKWRAITH)) {
      helper.fail("The Duskwraith should unlock on night 4");
    }
    Mob wraith =
        DuskwardSpawner.spawnMobAt(
            duskward, MobKind.DUSKWRAITH, surface.offset(0, 1, 1), 4, config, duskward.random);
    if (!(wraith instanceof DuskwraithEntity)
        || !wraith.getTags().contains(DuskwardSpawner.MOB_TAG)) {
      helper.fail("Could not spawn a tagged Duskwraith");
    }
    Villager victim = EntityType.VILLAGER.create(duskward);
    victim.moveTo(Vec3.atBottomCenterOf(surface.offset(1, 1, 1)));
    duskward.addFreshEntity(victim);
    wraith.doHurtTarget(victim);
    if (!victim.hasEffect(MobEffects.DARKNESS)) {
      helper.fail("A Duskwraith hit did not apply Darkness");
    }
    ResourceLocation table = wraith.getLootTable();
    if (duskward.getServer().getLootData().getLootTable(table) == LootTable.EMPTY) {
      helper.fail("The Duskwraith has no loot table");
    }
    if (!ModEntities.DUSKWRAITH.getDescriptionId().equals("entity.duskward.duskwraith")) {
      helper.fail("Unexpected entity key " + ModEntities.DUSKWRAITH.getDescriptionId());
    }
    ResourceLocation recipe = new ResourceLocation("duskward", "dawn_lantern");
    ItemStack result =
        duskward
            .getRecipeManager()
            .byKey(recipe)
            .orElseThrow(() -> new AssertionError("Missing recipe " + recipe))
            .getResultItem(duskward.registryAccess());
    if (!result.is(ModItems.DAWN_LANTERN)) {
      helper.fail("The Dawn Lantern recipe makes " + result);
    }
    victim.discard();
    wraith.discard();
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_wraith_ward")
  public void chargedDawnLanternWardsNewDarkness(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    DuskwardConfig config = new DuskwardConfig();
    BlockPos surface = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    Mob wraith =
        DuskwardSpawner.spawnMobAt(
            duskward, MobKind.DUSKWRAITH, surface.offset(0, 1, 1), 4, config, duskward.random);
    if (!(wraith instanceof DuskwraithEntity)) {
      helper.fail("Could not spawn a Duskwraith for the ward test");
      return;
    }
    BlockPos victimPos = surface.offset(1, 1, 1);
    BlockPos lanternPos = victimPos.offset(3, 0, 0);
    duskward.setBlock(
        lanternPos,
        ModBlocks.DAWN_LANTERN.defaultBlockState().setValue(DawnLanternBlock.CHARGE, 1),
        3);
    assertHitDarkness(
        helper,
        duskward,
        wraith,
        victimPos,
        false,
        "A charged Dawn Lantern did not ward off new Darkness");

    Villager alreadyBlind = EntityType.VILLAGER.create(duskward);
    alreadyBlind.moveTo(Vec3.atBottomCenterOf(victimPos));
    duskward.addFreshEntity(alreadyBlind);
    alreadyBlind.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60));
    wraith.doHurtTarget(alreadyBlind);
    MobEffectInstance existing = alreadyBlind.getEffect(MobEffects.DARKNESS);
    if (existing == null || existing.getDuration() != 60) {
      helper.fail("A warded hit changed Darkness the player already had");
    }
    alreadyBlind.discard();

    duskward.setBlock(
        lanternPos,
        ModBlocks.DAWN_LANTERN.defaultBlockState().setValue(DawnLanternBlock.CHARGE, 0),
        3);
    assertHitDarkness(
        helper, duskward, wraith, victimPos, true, "An uncharged Dawn Lantern warded off Darkness");

    duskward.setBlock(lanternPos, Blocks.AIR.defaultBlockState(), 3);
    BlockPos farLantern = victimPos.offset(13, 0, 0);
    duskward.setBlock(
        farLantern,
        ModBlocks.DAWN_LANTERN.defaultBlockState().setValue(DawnLanternBlock.CHARGE, 1),
        3);
    assertHitDarkness(
        helper,
        duskward,
        wraith,
        victimPos,
        true,
        "A charged Dawn Lantern outside the ward radius stopped Darkness");

    BlockPos edgeLantern = victimPos.offset(12, 0, 0);
    duskward.setBlock(farLantern, Blocks.AIR.defaultBlockState(), 3);
    duskward.setBlock(
        edgeLantern,
        ModBlocks.DAWN_LANTERN.defaultBlockState().setValue(DawnLanternBlock.CHARGE, 1),
        3);
    assertHitDarkness(
        helper,
        duskward,
        wraith,
        victimPos,
        false,
        "A charged Dawn Lantern at the edge of its radius did not stop Darkness");

    duskward.setBlock(edgeLantern, Blocks.AIR.defaultBlockState(), 3);
    wraith.discard();
    helper.succeed();
  }

  @GameTest(
      template = FabricGameTest.EMPTY_STRUCTURE,
      batch = "duskward_wraith_walls",
      timeoutTicks = 2000)
  public void duskwraithPassesThroughWalls(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    ServerLevel overworld = helper.getLevel();
    BlockPos cell = new BlockPos(88, 300, 88);
    ChunkPos chunk = new ChunkPos(cell);
    long originalTime = overworld.getDayTime();
    forceTickingChunk(duskward, chunk);
    overworld.setDayTime(14000);
    fillWraithCell(duskward, cell, Blocks.STONE.defaultBlockState());
    Villager victim = EntityType.VILLAGER.create(duskward);
    victim.moveTo(Vec3.atBottomCenterOf(cell));
    victim.setNoAi(true);
    duskward.addFreshEntity(victim);
    Mob wraith = spawnWraith(duskward, cell.offset(6, 0, 0));
    wraith.setTarget(victim);
    helper
        .startSequence()
        .thenWaitUntil(() ->
            helper.assertTrue(
                duskward.isPositionEntityTicking(cell), "Duskwraith chunk is not ticking"))
        .thenWaitUntil(() ->
            helper.assertTrue(
                victim.getHealth() < victim.getMaxHealth(),
                "Duskwraith did not reach the villager through the walls"))
        .thenExecute(() -> {
          victim.discard();
          wraith.discard();
          fillWraithCell(duskward, cell, Blocks.AIR.defaultBlockState());
          overworld.setDayTime(originalTime);
          duskward.setChunkForced(chunk.x, chunk.z, false);
        })
        .thenSucceed();
  }

  @GameTest(
      template = FabricGameTest.EMPTY_STRUCTURE,
      batch = "duskward_wraith_prey",
      timeoutTicks = 2000)
  public void duskwraithKeepsToItsPrey(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    ServerLevel overworld = helper.getLevel();
    BlockPos cell = new BlockPos(88, 300, 88);
    ChunkPos chunk = new ChunkPos(cell);
    DuskwardConfig config = DuskwardConfig.active();
    int originalIdle = config.idleWraithTicks;
    int originalInterval = config.baseSpawnIntervalTicks;
    long originalTime = overworld.getDayTime();
    config.idleWraithTicks = 0;
    config.baseSpawnIntervalTicks = 24000;
    forceTickingChunk(duskward, chunk);
    overworld.setDayTime(14000);
    fillWraithCell(duskward, cell, Blocks.STONE.defaultBlockState());
    ServerPlayer hider = helper.makeMockServerPlayerInLevel();
    ServerPlayer hunter = helper.makeMockServerPlayerInLevel();
    List<Mob> wraiths = new ArrayList<>();
    helper
        .startSequence()
        .thenWaitUntil(() ->
            helper.assertTrue(
                duskward.isPositionEntityTicking(cell), "Duskwraith chunk is not ticking"))
        .thenExecute(() -> {
          placeSurvivor(hider, duskward, cell);
          wraiths.add(spawnWraith(duskward, cell.offset(6, 0, 0)));
        })
        .thenWaitUntil(() ->
            helper.assertTrue(
                wraiths.get(0).getTarget() == hider, "Duskwraith did not sense the sealed player"))
        .thenExecute(() -> {
          placeSurvivor(hunter, duskward, cell.offset(6, 0, 4));
          Mob sent = spawnWraith(duskward, cell.offset(6, 0, 2));
          sent.setTarget(hider);
          wraiths.add(sent);
        })
        .thenExecuteAfter(
            60,
            () -> {
              for (Mob wraith : wraiths) {
                helper.assertTrue(
                    wraith.getTarget() == hider, "Duskwraith left its prey for a nearer player");
              }
              hunter.setGameMode(GameType.SPECTATOR);
              FabricDimensions.teleport(
                  hider, overworld, new PortalInfo(Vec3.atCenterOf(cell), Vec3.ZERO, 0.0F, 0.0F));
            })
        .thenExecuteAfter(
            5,
            () -> {
              for (Mob wraith : wraiths) {
                helper.assertTrue(
                    wraith.getTarget() == null, "Duskwraith still hunts a player who left");
                wraith.discard();
              }
              fillWraithCell(duskward, cell, Blocks.AIR.defaultBlockState());
              config.idleWraithTicks = originalIdle;
              config.baseSpawnIntervalTicks = originalInterval;
              overworld.setDayTime(originalTime);
              duskward.setChunkForced(chunk.x, chunk.z, false);
              overworld.getServer().getPlayerList().remove(hider);
              overworld.getServer().getPlayerList().remove(hunter);
            })
        .thenSucceed();
  }

  private static Mob spawnWraith(ServerLevel level, BlockPos pos) {
    return DuskwardSpawner.spawnMobAt(
        level, MobKind.DUSKWRAITH, pos, 1, new DuskwardConfig(), level.random);
  }

  /** Puts a survival player at the position who cannot be killed before the test ends. */
  private static void placeSurvivor(ServerPlayer player, ServerLevel level, BlockPos pos) {
    FabricDimensions.teleport(
        player, level, new PortalInfo(Vec3.atBottomCenterOf(pos), Vec3.ZERO, 0.0F, 0.0F));
    player.setGameMode(GameType.SURVIVAL);
    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 24000, 4));
  }

  /** Ticks outrun world generation here, so the neighbours a ticking chunk needs load up front. */
  private static boolean forceTickingChunk(ServerLevel level, ChunkPos chunk) {
    ChunkPos.rangeClosed(chunk, 2).forEach(pos -> level.getChunk(pos.x, pos.z));
    return level.setChunkForced(chunk.x, chunk.z, true);
  }

  /** Surrounds a two-block-high space with the given block on every side. */
  private static void fillWraithCell(ServerLevel level, BlockPos cell, BlockState wall) {
    for (BlockPos pos : BlockPos.betweenClosed(cell.offset(-1, -1, -1), cell.offset(1, 2, 1))) {
      boolean interior = pos.equals(cell) || pos.equals(cell.above());
      level.setBlockAndUpdate(pos, interior ? Blocks.AIR.defaultBlockState() : wall);
    }
  }

  @GameTest(
      template = FabricGameTest.EMPTY_STRUCTURE,
      batch = "duskward_idle_wraith",
      timeoutTicks = 2000)
  public void idlePlayerIsFoundByDuskwraith(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    ServerLevel overworld = helper.getLevel();
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    DuskwardConfig config = DuskwardConfig.active();
    int originalIdle = config.idleWraithTicks;
    int originalKill = config.killProgressTicks;
    int originalInterval = config.baseSpawnIntervalTicks;
    int originalRadius = config.spawnMaxRadius;
    long originalTime = overworld.getDayTime();
    BlockPos surface = DuskwardPortalHelper.ensureArrival(overworld.getServer());
    ChunkPos chunk = new ChunkPos(surface);
    forceTickingChunk(duskward, chunk);
    overworld.setDayTime(1000);
    FabricDimensions.teleport(
        player,
        duskward,
        new PortalInfo(Vec3.atBottomCenterOf(surface.above()), Vec3.ZERO, 0.0F, 0.0F));
    helper
        .startSequence()
        .thenWaitUntil(() ->
            helper.assertTrue(
                duskward.isPositionEntityTicking(surface), "Arrival chunk is not ticking"))
        .thenExecute(() -> {
          try {
            player.setGameMode(GameType.SURVIVAL);
            config.idleWraithTicks = 20;
            config.killProgressTicks = 0;
            config.baseSpawnIntervalTicks = 24000;
            // Only the arrival chunk is ticking, and the platform sits on its corner.
            config.spawnMaxRadius = 0;
            DuskwardTracker.tickDuskwardLevel(duskward);
            overworld.setDayTime(14000);
            assertWraithsAfter(helper, duskward, player, 19, 0);
            assertWraithsAfter(helper, duskward, player, 1, 1);
            assertWraithsAfter(helper, duskward, player, 19, 1);
            assertWraithsAfter(helper, duskward, player, 1, 3);
            DuskwardState state = DuskwardState.get(overworld.getServer());
            long before = state.encounterTime(overworld.getDayTime());
            config.killProgressTicks = 200;
            killIdleWraith(helper, duskward, player);
            config.killProgressTicks = 0;
            helper.assertTrue(
                state.encounterTime(overworld.getDayTime()) == before,
                "Killing a Duskwraith sent for an idle player shortened the night");
            assertWraithsAfter(helper, duskward, player, 19, 2);
            assertWraithsAfter(helper, duskward, player, 1, 5);
            Mob hostile =
                DuskwardSpawner.spawnMobAt(
                    duskward, MobKind.ZOMBIE, surface.offset(1, 1, 1), 1, config, duskward.random);
            hostile.hurt(duskward.damageSources().playerAttack(player), 1000.0F);
            assertWraithsAfter(helper, duskward, player, 19, 5);
            assertWraithsAfter(helper, duskward, player, 1, 6);
            config.idleWraithTicks = 0;
            assertWraithsAfter(helper, duskward, player, 40, 6);
          } finally {
            DuskwardSpawner.clearAll(duskward);
            config.idleWraithTicks = originalIdle;
            config.killProgressTicks = originalKill;
            config.baseSpawnIntervalTicks = originalInterval;
            config.spawnMaxRadius = originalRadius;
            overworld.setDayTime(originalTime);
            duskward.setChunkForced(chunk.x, chunk.z, false);
            player.setGameMode(GameType.SPECTATOR);
            DuskwardTracker.tickServer(overworld.getServer());
            overworld.getServer().getPlayerList().remove(player);
          }
        })
        .thenSucceed();
  }

  private static void killIdleWraith(
      GameTestHelper helper, ServerLevel level, ServerPlayer player) {
    List<DuskwraithEntity> wraiths =
        level.getEntitiesOfClass(
            DuskwraithEntity.class,
            player.getBoundingBox().inflate(16.0),
            wraith -> wraith.isAlive() && wraith.getTarget() == player);
    if (wraiths.isEmpty()) {
      helper.fail("No Duskwraith hunting the idle player to kill");
      return;
    }
    DuskwraithEntity wraith = wraiths.get(0);
    if (!wraith.getTags().contains(DuskwardSpawner.IDLE_WRAITH_TAG)) {
      helper.fail("A Duskwraith sent for an idle player is missing its tag");
    }
    wraith.hurt(level.damageSources().playerAttack(player), 1000.0F);
    wraith.discard();
  }

  private static void assertWraithsAfter(
      GameTestHelper helper, ServerLevel level, ServerPlayer player, int ticks, int expected) {
    for (int tick = 0; tick < ticks; tick++) {
      DuskwardTracker.tickDuskwardLevel(level);
    }
    int found =
        level
            .getEntitiesOfClass(
                DuskwraithEntity.class,
                player.getBoundingBox().inflate(16.0),
                wraith -> wraith.isAlive() && wraith.getTarget() == player)
            .size();
    helper.assertTrue(
        found == expected,
        "Expected " + expected + " Duskwraiths hunting the idle player, found " + found);
  }

  private static void assertHitDarkness(
      GameTestHelper helper,
      ServerLevel level,
      Mob attacker,
      BlockPos pos,
      boolean expected,
      String message) {
    Villager victim = EntityType.VILLAGER.create(level);
    victim.moveTo(Vec3.atBottomCenterOf(pos));
    level.addFreshEntity(victim);
    attacker.doHurtTarget(victim);
    boolean blinded = victim.hasEffect(MobEffects.DARKNESS);
    victim.discard();
    if (blinded != expected) {
      helper.fail(message);
    }
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_gloamhound")
  public void gloamhoundSlowsAndDropsLoot(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    DuskwardConfig config = new DuskwardConfig();
    BlockPos surface = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    Mob hound =
        DuskwardSpawner.spawnMobAt(
            duskward, MobKind.GLOAMHOUND, surface.offset(0, 1, 1), 2, config, duskward.random);
    if (!(hound instanceof dev.cjber.duskward.entity.GloamhoundEntity)) {
      helper.fail("Could not spawn a Gloamhound");
    }
    Villager victim = EntityType.VILLAGER.create(duskward);
    victim.moveTo(Vec3.atBottomCenterOf(surface.offset(1, 1, 1)));
    duskward.addFreshEntity(victim);
    hound.doHurtTarget(victim);
    if (!victim.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
      helper.fail("A Gloamhound bite did not slow its target");
    }
    if (duskward.getServer().getLootData().getLootTable(hound.getLootTable()) == LootTable.EMPTY) {
      helper.fail("The Gloamhound has no loot table");
    }
    victim.discard();
    hound.discard();
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_look")
  public void dimensionHasItsOwnSurface(GameTestHelper helper) {
    ServerLevel duskward = requireDuskward(helper);
    BlockPos surface = DuskwardPortalHelper.ensureArrival(helper.getLevel().getServer());
    int turf = 0;
    BlockPos top = surface;
    for (int dx = 16; dx <= 48; dx += 8) {
      BlockPos probe = surface.offset(dx, 0, dx);
      duskward.getChunk(probe);
      top =
          duskward
              .getHeightmapPos(
                  net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, probe)
              .below();
      BlockState state = duskward.getBlockState(top);
      if (state.is(Blocks.GRASS_BLOCK)) {
        helper.fail("The dimension surface is vanilla grass at " + top);
      }
      for (int y = top.getY(); y >= duskward.getMinBuildHeight(); y--) {
        if (duskward.getBlockState(top.atY(y)).is(Blocks.DIRT)) {
          helper.fail("Vanilla dirt in the Gloam at " + top.atY(y));
        }
      }
      if (state.is(ModBlocks.GLOAM_TURF)) {
        turf++;
      }
    }
    if (turf == 0) {
      helper.fail("No Gloam Turf surface found around " + surface);
    }
    String biome =
        duskward.getBiome(top).unwrapKey().map(k -> k.location().toString()).orElse("none");
    if (!biome.equals("duskward:gloam")) {
      helper.fail("Expected the gloam biome, found " + biome);
    }
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "duskward_look")
  public void duskbloomGrowsOnlyOnTurf(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    helper.setBlock(1, 1, 1, ModBlocks.GLOAM_TURF);
    helper.setBlock(3, 1, 1, Blocks.STONE);
    BlockState bloom = ModBlocks.DUSKBLOOM.defaultBlockState();
    if (!bloom.canSurvive(level, helper.absolutePos(new BlockPos(1, 2, 1)))) {
      helper.fail("Duskbloom cannot stand on Gloam Turf");
    }
    if (bloom.canSurvive(level, helper.absolutePos(new BlockPos(3, 2, 1)))) {
      helper.fail("Duskbloom stands on stone");
    }
    helper.setBlock(3, 1, 1, Blocks.DIRT);
    if (bloom.canSurvive(level, helper.absolutePos(new BlockPos(3, 2, 1)))) {
      helper.fail("Duskbloom stands on vanilla dirt");
    }
    helper.succeed();
  }

  private static void assertDone(GameTestHelper helper, ServerPlayer player, String path) {
    Advancement advancement =
        helper
            .getLevel()
            .getServer()
            .getAdvancements()
            .getAdvancement(new ResourceLocation("duskward", path));
    if (advancement == null) {
      helper.fail("Missing advancement duskward:" + path);
    }
    if (!player.getAdvancements().getOrStartProgress(advancement).isDone()) {
      helper.fail("Advancement duskward:" + path + " was not completed");
    }
  }
}
