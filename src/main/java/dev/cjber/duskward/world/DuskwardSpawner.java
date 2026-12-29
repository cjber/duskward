package dev.cjber.duskward.world;

import dev.cjber.duskward.block.DawnLanternBlock;
import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.logic.Escalation;
import dev.cjber.duskward.logic.Escalation.MobGroup;
import dev.cjber.duskward.logic.Escalation.MobKind;
import dev.cjber.duskward.registry.ModEntities;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
//? if >=26.1 {
/*import net.minecraft.world.entity.EntityTypes;
*///?}
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

/** Spawns and clears the Duskward's escalating hostile mobs. */
public final class DuskwardSpawner {
  public static final String MOB_TAG = "duskward_mob";
  public static final String IDLE_WRAITH_TAG = "duskward_idle_wraith";
  private static final String NIGHT_TAG_PREFIX = "duskward_night_";

  private DuskwardSpawner() {}

  static java.util.Set<String> tags(Mob mob) {
    //? if >=26.1 {
    /*return mob.entityTags();
    *///?} else {
    return mob.getTags();
    //?}
  }

  public static String nightTag(int night) {
    return NIGHT_TAG_PREFIX + Math.max(1, night);
  }

  public static int storedNight(Mob mob) {
    for (String tag : tags(mob)) {
      if (tag.startsWith(NIGHT_TAG_PREFIX)) {
        try {
          return Math.max(1, Integer.parseInt(tag.substring(NIGHT_TAG_PREFIX.length())));
        } catch (NumberFormatException ignored) {
          return 1;
        }
      }
    }
    return 1;
  }

  public static void dropBonusLoot(ServerLevel level, Mob mob) {
    ItemEntity drop =
        new ItemEntity(
            level, mob.getX(), mob.getY() + 0.5, mob.getZ(), new ItemStack(Items.AMETHYST_SHARD));
    drop.setDefaultPickUpDelay();
    level.addFreshEntity(drop);
  }

  public static int spawnCycleForPlayer(
      ServerLevel level,
      ServerPlayer player,
      int night,
      DuskwardConfig config,
      RandomSource random) {
    if (level.getDifficulty() == Difficulty.PEACEFUL) {
      return 0;
    }
    int cap = Escalation.mobCap(night, config);
    int nearby = countNearby(level, player, config.spawnCapRadius);
    int allowed = Math.min(Escalation.spawnsPerCycle(night, config), Math.max(0, cap - nearby));
    int spawned = 0;
    for (int i = 0; i < allowed; i++) {
      List<MobKind> kinds =
          Escalation.spawnPool(
              night,
              countNearby(level, player, config.spawnCapRadius, MobGroup.RANGED),
              countNearby(level, player, config.spawnCapRadius, MobGroup.WRAITH),
              config);
      MobKind kind = kinds.get(random.nextInt(kinds.size()));
      BlockPos pos = findSpawnPos(level, player, config, random, entityType(kind));
      if (pos == null) {
        continue;
      }
      if (spawnMobAt(level, kind, pos, night, config, random) != null) {
        spawned++;
      }
    }
    return spawned;
  }

  public static Mob spawnMobAt(
      ServerLevel level,
      MobKind kind,
      BlockPos pos,
      int night,
      DuskwardConfig config,
      RandomSource random) {
    EntityType<? extends Mob> type = entityType(kind);
    //? if >=1.21.11 {
    /*Mob mob = type.spawn(level, pos, net.minecraft.world.entity.EntitySpawnReason.EVENT);
    *///?} else {
    Mob mob = type.spawn(level, pos, net.minecraft.world.entity.MobSpawnType.EVENT);
    //?}
    if (mob == null) {
      return null;
    }
    for (net.minecraft.world.entity.Entity passenger : mob.getSelfAndPassengers().toList()) {
      if (passenger instanceof Mob part) {
        part.addTag(MOB_TAG);
        part.addTag(nightTag(night));
        applyEscalation(part, night, config, random);
      }
    }
    return mob;
  }

  public static int spawnIdleWraiths(
      ServerLevel level,
      ServerPlayer player,
      int night,
      DuskwardConfig config,
      RandomSource random,
      int count) {
    if (level.getDifficulty() == Difficulty.PEACEFUL) {
      return 0;
    }
    int spawned = 0;
    for (int i = 0; i < count; i++) {
      double angle = random.nextDouble() * Math.PI * 2.0;
      int x = (int) Math.floor(player.getX() + Math.cos(angle) * config.spawnMaxRadius);
      int z = (int) Math.floor(player.getZ() + Math.sin(angle) * config.spawnMaxRadius);
      BlockPos pos = new BlockPos(x, player.blockPosition().getY(), z);
      if (!level.isLoaded(pos)) {
        continue;
      }
      Mob wraith = spawnMobAt(level, MobKind.DUSKWRAITH, pos, night, config, random);
      if (wraith == null) {
        continue;
      }
      wraith.addTag(IDLE_WRAITH_TAG);
      wraith.setTarget(player);
      spawned++;
    }
    if (spawned > 0) {
      DuskwardMessages.overlay(player, DuskwardMessages.idleWraith());
      DuskwardMessages.sound(player, SoundEvents.VEX_CHARGE, SoundSource.HOSTILE, 1.0F, 1.0F);
    }
    return spawned;
  }

  public static void applyEscalation(
      Mob mob, int night, DuskwardConfig config, RandomSource random) {
    AttributeInstance maxHealth = mob.getAttribute(Attributes.MAX_HEALTH);
    if (maxHealth != null) {
      double scaled = maxHealth.getBaseValue() * Escalation.healthMultiplier(night, config);
      maxHealth.setBaseValue(scaled);
      mob.setHealth((float) scaled);
    }
    AttributeInstance attack = mob.getAttribute(Attributes.ATTACK_DAMAGE);
    if (attack != null) {
      attack.setBaseValue(attack.getBaseValue() + Escalation.damageBonus(night, config));
    }
    AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
    if (speed != null) {
      speed.setBaseValue(speed.getBaseValue() + Escalation.speedBonus(night, config));
    }
    int tier = Escalation.gearTier(night);
    if (tier > 0 && random.nextFloat() < Escalation.equipmentChance(night)) {
      equip(mob, tier);
    }
  }

  private static void equip(Mob mob, int tier) {
    mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(swordFor(tier)));
    mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(armorFor(tier, EquipmentSlot.HEAD)));
    mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(armorFor(tier, EquipmentSlot.CHEST)));
    mob.setItemSlot(EquipmentSlot.FEET, new ItemStack(armorFor(tier, EquipmentSlot.FEET)));
  }

  private static Item swordFor(int tier) {
    if (tier >= 3) {
      return Items.DIAMOND_SWORD;
    }
    if (tier == 2) {
      return Items.IRON_SWORD;
    }
    return Items.STONE_SWORD;
  }

  private static Item armorFor(int tier, EquipmentSlot slot) {
    if (tier >= 3) {
      return switch (slot) {
        case HEAD -> Items.DIAMOND_HELMET;
        case CHEST -> Items.DIAMOND_CHESTPLATE;
        default -> Items.DIAMOND_BOOTS;
      };
    }
    if (tier == 2) {
      return switch (slot) {
        case HEAD -> Items.IRON_HELMET;
        case CHEST -> Items.IRON_CHESTPLATE;
        default -> Items.IRON_BOOTS;
      };
    }
    return switch (slot) {
      case HEAD -> Items.LEATHER_HELMET;
      case CHEST -> Items.LEATHER_CHESTPLATE;
      default -> Items.LEATHER_BOOTS;
    };
  }

  private static EntityType<? extends Mob> entityType(MobKind kind) {
    return switch (kind) {
      //? if >=26.1 {
      /*case ZOMBIE -> EntityTypes.ZOMBIE;
      case SKELETON -> EntityTypes.SKELETON;
      case SPIDER -> EntityTypes.SPIDER;
      case CREEPER -> EntityTypes.CREEPER;
      case HUSK -> EntityTypes.HUSK;
      case WITCH -> EntityTypes.WITCH;
      case DUSKWRAITH -> ModEntities.DUSKWRAITH;
      case GLOAMHOUND -> ModEntities.GLOAMHOUND;
      case ENDERMAN -> EntityTypes.ENDERMAN;
      case PHANTOM -> EntityTypes.PHANTOM;
      case BLAZE -> EntityTypes.BLAZE;
      case PILLAGER -> EntityTypes.PILLAGER;
      case WITHER_SKELETON -> EntityTypes.WITHER_SKELETON;
      case EVOKER -> EntityTypes.EVOKER;
      *///?} else {
      case ZOMBIE -> EntityType.ZOMBIE;
      case SKELETON -> EntityType.SKELETON;
      case SPIDER -> EntityType.SPIDER;
      case CREEPER -> EntityType.CREEPER;
      case HUSK -> EntityType.HUSK;
      case WITCH -> EntityType.WITCH;
      case DUSKWRAITH -> ModEntities.DUSKWRAITH;
      case GLOAMHOUND -> ModEntities.GLOAMHOUND;
      case ENDERMAN -> EntityType.ENDERMAN;
      case PHANTOM -> EntityType.PHANTOM;
      case BLAZE -> EntityType.BLAZE;
      case PILLAGER -> EntityType.PILLAGER;
      case WITHER_SKELETON -> EntityType.WITHER_SKELETON;
      case EVOKER -> EntityType.EVOKER;
      //?}
    };
  }

  /** Counts wave mobs. Duskwraiths sent for a hider must not crowd out a nearby hunter's prey. */
  public static int countNearby(ServerLevel level, ServerPlayer player, double radius) {
    return countNearby(level, player, radius, mob -> !tags(mob).contains(IDLE_WRAITH_TAG));
  }

  private static int countNearby(
      ServerLevel level, ServerPlayer player, double radius, MobGroup group) {
    return countNearby(
        level,
        player,
        radius,
        mob -> !tags(mob).contains(IDLE_WRAITH_TAG) && groupOf(mob.getType()) == group);
  }

  /** Counts every Duskwraith, from waves and sent for a hider alike. */
  public static int countNearbyWraiths(ServerLevel level, ServerPlayer player, double radius) {
    return countNearby(
        level, player, radius, mob -> mob.getType() == entityType(MobKind.DUSKWRAITH));
  }

  private static int countNearby(
      ServerLevel level, ServerPlayer player, double radius, Predicate<Mob> filter) {
    AABB box = player.getBoundingBox().inflate(radius);
    return level
        .getEntitiesOfClass(
            Mob.class, box, mob -> tags(mob).contains(MOB_TAG) && filter.test(mob))
        .size();
  }

  private static MobGroup groupOf(EntityType<?> type) {
    for (MobKind kind : MobKind.values()) {
      if (entityType(kind) == type) {
        return kind.group();
      }
    }
    return MobGroup.MELEE;
  }

  private static BlockPos findSpawnPos(
      ServerLevel level,
      ServerPlayer player,
      DuskwardConfig config,
      RandomSource random,
      EntityType<? extends Mob> type) {
    boolean outside =
        player.blockPosition().getY()
            >= level.getHeight(
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, player.getBlockX(), player.getBlockZ());
    for (int attempt = 0; attempt < 8; attempt++) {
      double angle = random.nextDouble() * Math.PI * 2.0;
      double distance =
          config.spawnMinRadius
              + random.nextDouble() * (config.spawnMaxRadius - config.spawnMinRadius);
      int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
      int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
      BlockPos column = new BlockPos(x, player.blockPosition().getY(), z);
      if (!level.isLoaded(column)) {
        continue;
      }
      // Surface waves stay above ground. In caves, prefer the nearest floor within the cap.
      int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
      if (outside && Math.abs(surface - column.getY()) > config.spawnCapRadius) {
        continue;
      }
      BlockPos start = outside ? column.atY(surface) : column;
      int reach = outside ? 0 : config.spawnCapRadius;
      for (BlockPos pos : BlockPos.withinManhattan(start, 0, reach, 0)) {
        if (level.isOutsideBuildHeight(pos.getY() - 1)
            || level.isOutsideBuildHeight(pos.getY() + 1)
            || !level.getBlockState(pos).isAir()
            || !level.getBlockState(pos.above()).isAir()) {
          continue;
        }
        BlockPos floor = pos.below();
        if (level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) {
          //? if <=1.20.1 {
          /*AABB bounds = type.getAABB(x + 0.5, pos.getY(), z + 0.5);
          *///?} else {
          AABB bounds = type.getSpawnAABB(x + 0.5, pos.getY(), z + 0.5);
          //?}
          if (level.isLoaded(BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ))
              && level.isLoaded(BlockPos.containing(bounds.minX, bounds.minY, bounds.maxZ))
              && level.isLoaded(BlockPos.containing(bounds.maxX, bounds.minY, bounds.minZ))
              && level.isLoaded(BlockPos.containing(bounds.maxX, bounds.minY, bounds.maxZ))
              && level.noCollision(bounds)
              && !level.containsAnyLiquid(bounds)
              && !DawnLanternBlock.isWarded(level, pos, config.lanternRadius)) {
            return pos.immutable();
          }
          break;
        }
      }
    }
    return null;
  }

  public static int clearAll(ServerLevel level) {
    List<net.minecraft.world.entity.Entity> entities = new java.util.ArrayList<>();
    level.getAllEntities().forEach(entities::add);
    int removed = 0;
    for (net.minecraft.world.entity.Entity entity : entities) {
      if (entity instanceof Mob mob && tags(mob).contains(MOB_TAG)) {
        mob.discard();
        removed++;
      }
    }
    return removed;
  }
}
