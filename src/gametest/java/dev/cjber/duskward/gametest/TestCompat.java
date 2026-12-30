package dev.cjber.duskward.gametest;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.block.DawnLanternBlock;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.world.level.chunk.status.ChunkStatus;
//?}
//? if >=1.21.11 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntitySpawnReason;
*///?}

final class TestCompat {
  private TestCompat() {}

  // The streak and teleport tests need a player registered with the server player list.
  @SuppressWarnings("removal")
  static ServerPlayer serverPlayer(GameTestHelper helper) {
    //? if <=1.20.1 {
    /*// Forge's registry sync needs a channel during PlayerList.placeNewPlayer.
    // Match the vanilla test player, including its fixed creative and spectator flags.
    ServerLevel level = helper.getLevel();
    var profile = new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-mock-player");
    var player = new ServerPlayer(level.getServer(), level, profile) {
      @Override
      public boolean isSpectator() {
        return false;
      }

      @Override
      public boolean isCreative() {
        return true;
      }
    };
    var connection = new net.minecraft.network.Connection(
        net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
    var channel = new io.netty.channel.embedded.EmbeddedChannel(connection);
    try {
      level.getServer().getPlayerList().placeNewPlayer(connection, player);
      return player;
    } finally {
      channel.finishAndReleaseAll();
    }
    *///?} elif >=26.3 {
    /*// The built-in mock reports creative even in survival. Mob.setTarget rejects it.
    ServerLevel level = helper.getLevel();
    var profile = new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-mock-player");
    var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false);
    var player = new ServerPlayer(level.getServer(), level, profile, cookie.clientInformation());
    var connection = new net.minecraft.network.Connection(
        net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
    var channel = new io.netty.channel.embedded.EmbeddedChannel(connection);
    try {
      level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
      return player;
    } finally {
      channel.finishAndReleaseAll();
    }
    *///?} else {
    return helper.makeMockServerPlayerInLevel();
    //?}
  }

  static Player survivalPlayer(GameTestHelper helper) {
    //? if >=1.21 {
    return helper.makeMockPlayer(GameType.SURVIVAL);
    //?} else {
    /*return helper.makeMockPlayer();
    *///?}
  }

  static boolean knowsRecipe(ServerPlayer player, ResourceLocation id) {
    //? if >=1.21.11 {
    /*return player.getRecipeBook().contains(ResourceKey.create(Registries.RECIPE, id));
    *///?} else {
    return player.getRecipeBook().contains(id);
    //?}
  }

  static ItemStack recipeResult(ServerLevel level, ResourceLocation id) {
    var recipes = level.getServer().getRecipeManager();
    //? if >=1.21.11 {
    /*var recipe = recipes.byKey(ResourceKey.create(Registries.RECIPE, id)).orElseThrow().value();
    return recipe.display().getFirst().result().resolveForFirstStack(
        net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(level));
    *///?} elif >=1.21 {
    return recipes.byKey(id).orElseThrow().value().getResultItem(level.registryAccess());
    //?} else {
    /*return recipes.byKey(id).orElseThrow().getResultItem(level.registryAccess());
    *///?}
  }

  //? if >=1.21 {
  static net.minecraft.advancements.AdvancementHolder advancement(GameTestHelper helper, String path) {
    return helper.getLevel().getServer().getAdvancements().get(Duskward.id(path));
  }
  //?} else {
  /*static net.minecraft.advancements.Advancement advancement(GameTestHelper helper, String path) {
    return helper.getLevel().getServer().getAdvancements().getAdvancement(Duskward.id(path));
  }
  *///?}

  static boolean hasLoot(ServerLevel level, Mob mob) {
    //? if >=1.21.11 {
    /*return mob.getLootTable().map(level.getServer().reloadableRegistries()::getLootTable)
            .orElse(LootTable.EMPTY) != LootTable.EMPTY;
    *///?} elif >=1.21 {
    return level.getServer().reloadableRegistries().getLootTable(mob.getLootTable()) != LootTable.EMPTY;
    //?} else {
    /*return level.getServer().getLootData().getLootTable(mob.getLootTable()) != LootTable.EMPTY;
    *///?}
  }

  static int statusResult(
      ServerLevel level,
      ServerPlayer player,
      ServerLevel commandLevel,
      String command,
      List<Component> messages) {
    var source =
        player
            .createCommandSourceStack()
            .withLevel(commandLevel)
            .withSource(
                new net.minecraft.commands.CommandSource() {
                  @Override
                  public void sendSystemMessage(Component component) {
                    messages.add(component);
                  }

                  @Override
                  public boolean acceptsSuccess() {
                    return true;
                  }

                  @Override
                  public boolean acceptsFailure() {
                    return true;
                  }

                  @Override
                  public boolean shouldInformAdmins() {
                    return false;
                  }
                });
    var commands = level.getServer().getCommands();
    //? if >=1.21 {
    int[] result = {0};
    commands.performPrefixedCommand(
        source.withCallback((success, value) -> result[0] = success ? value : 0), command);
    return result[0];
    //?} else {
    /*return commands.performPrefixedCommand(source, command);
    *///?}
  }

  static void setDayTime(ServerLevel level, long ticks) {
    //? if >=26.3 {
    /*level.clockManager().setTotalTicks(
        level.registryAccess().getOrThrow(net.minecraft.world.clock.WorldClocks.OVERWORLD), ticks);
    *///?} else {
    level.setDayTime(ticks);
    //?}
    //? if >=1.21.11 {
    /*// Tests change the clock more than once per tick. Refresh every dimension sharing it.
    for (ServerLevel dimension : level.getServer().getAllLevels()) {
      dimension.environmentAttributes().invalidateTickCache();
    }
    *///?}
  }

  //? if >=1.21.11 {
  /*static BedRule bedRule(ServerLevel level, BlockPos pos) {
    return level.environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, pos);
  }

  static boolean canStartRaid(ServerLevel level, BlockPos pos) {
    return level.environmentAttributes().getValue(EnvironmentAttributes.CAN_START_RAID, pos);
  }
  *///?}

  static int minHeight(ServerLevel level) {
    //? if >=1.21.11 {
    /*return level.getMinY();
    *///?} else {
    return level.getMinBuildHeight();
    //?}
  }

  static ChunkPos chunkAt(BlockPos pos) {
    return new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
  }

  static boolean forceChunk(ServerLevel level, ChunkPos chunk, boolean force) {
    //? if >=26.3 {
    /*return level.setChunkForced(chunk.x(), chunk.z(), force);
    *///?} else {
    return level.setChunkForced(chunk.x, chunk.z, force);
    //?}
  }

  static <T extends Mob> T create(EntityType<T> type, ServerLevel level) {
    //? if >=1.21.11 {
    /*return type.create(level, EntitySpawnReason.EVENT);
    *///?} else {
    return type.create(level);
    //?}
  }

  static void moveTo(Entity entity, Vec3 pos) {
    moveTo(entity, pos.x, pos.y, pos.z, entity.getYRot(), entity.getXRot());
  }

  static void moveTo(Entity entity, double x, double y, double z, float yaw, float pitch) {
    //? if >=1.21.11 {
    /*entity.snapTo(x, y, z, yaw, pitch);
    *///?} else {
    entity.moveTo(x, y, z, yaw, pitch);
    //?}
  }

  static Set<String> tags(Entity entity) {
    //? if >=26.3 {
    /*return entity.entityTags();
    *///?} else {
    return entity.getTags();
    //?}
  }

  static void attack(ServerLevel level, Mob attacker, Entity target) {
    //? if >=1.21.11 {
    /*attacker.doHurtTarget(level, target);
    *///?} else {
    attacker.doHurtTarget(target);
    //?}
  }

  static void hurt(ServerLevel level, Mob mob, DamageSource source, float amount) {
    //? if >=1.21.11 {
    /*mob.hurtServer(level, source, amount);
    *///?} else {
    mob.hurt(source, amount);
    //?}
  }

  static List<Component> tooltip(ItemStack stack, Player player) {
    //? if >=1.21 {
    return stack.getTooltipLines(Item.TooltipContext.of(player.level()), player, TooltipFlag.Default.NORMAL);
    //?} else {
    /*return stack.getTooltipLines(player, TooltipFlag.Default.NORMAL);
    *///?}
  }

  static void setCharge(ItemStack stack, int charge) {
    //? if >=1.21 {
    stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(DawnLanternBlock.CHARGE, charge));
    //?} else {
    /*stack.getOrCreateTagElement(net.minecraft.world.item.BlockItem.BLOCK_STATE_TAG)
        .putInt(DawnLanternBlock.CHARGE.getName(), charge);
    *///?}
  }

  static boolean sameStack(ItemStack first, ItemStack second) {
    //? if >=1.21 {
    return ItemStack.isSameItemSameComponents(first, second);
    //?} else {
    /*return ItemStack.isSameItemSameTags(first, second);
    *///?}
  }

  //? if >=1.21 {
  static WorldGenRegion worldGenRegion(ServerLevel level, ProtoChunk chunk) {
    var step = ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FEATURES);
    var cache = StaticCache2D.<GenerationChunkHolder>create(
        0, 0, 0, (x, z) -> new TestChunkHolder(chunk));
    return new WorldGenRegion(level, cache, step, chunk);
  }

  // The waystone fits in one chunk. No chunk scheduler or save queue runs in this fixture.
  private static final class TestChunkHolder extends GenerationChunkHolder {
    private final ProtoChunk chunk;

    TestChunkHolder(ProtoChunk chunk) {
      super(chunk.getPos());
      this.chunk = chunk;
    }

    @Override
    public ProtoChunk getChunkIfPresentUnchecked(ChunkStatus status) {
      return chunk;
    }

    @Override
    public int getTicketLevel() {
      return 0;
    }

    @Override
    public int getQueueLevel() {
      return 0;
    }
  //?}
    //? if >=1.21.11 {
    /*@Override
    protected void addSaveDependency(java.util.concurrent.CompletableFuture<?> dependency) {}
    *///?}
  //? if >=1.21 {
  }
  //?}
}
