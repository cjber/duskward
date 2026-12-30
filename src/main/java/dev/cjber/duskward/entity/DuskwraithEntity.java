package dev.cjber.duskward.entity;

import dev.cjber.duskward.block.DawnLanternBlock;
import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.logic.Lantern;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A hooded spectre that glides straight through blocks and walls to its target. Waves bring it from
 * the fourth night, and an idle player is found by one on any night. It is quick, and every hit it
 * lands blinds its target with Darkness. Its Dusk Essence is the fuel for a Dawn Lantern.
 */
public final class DuskwraithEntity extends Monster {
  private static final int DARKNESS_TICKS = 100;

  public DuskwraithEntity(EntityType<? extends DuskwraithEntity> type, Level level) {
    super(type, level);
    this.xpReward = 8;
  }

  public static AttributeSupplier.Builder createAttributes() {
    return Monster.createMonsterAttributes()
        .add(Attributes.MAX_HEALTH, 24.0)
        .add(Attributes.MOVEMENT_SPEED, 0.3)
        .add(Attributes.ATTACK_DAMAGE, 4.0)
        .add(Attributes.FOLLOW_RANGE, 40.0);
  }

  @Override
  protected void registerGoals() {
    goalSelector.addGoal(0, new FloatGoal(this));
    goalSelector.addGoal(2, new GlideAttackGoal(this));
    goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
    goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
    goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    targetSelector.addGoal(1, new HurtByTargetGoal(this));
    targetSelector.addGoal(2, new HuntPlayerGoal(this));
  }

  /** A player who left for another dimension keeps the same entity, so the level is checked too. */
  @Override
  public boolean canAttack(LivingEntity target) {
    return target.level() == level() && super.canAttack(target);
  }

  @Override
  public void tick() {
    if (getTarget() != null && !canAttack(getTarget())) {
      setTarget(null);
    }
    boolean phasing =
        getTarget() != null
            || level()
                .getBlockCollisions(this, getBoundingBox().deflate(0.01D))
                .iterator()
                .hasNext();
    noPhysics = phasing;
    setNoGravity(phasing);
    super.tick();
  }

  @Override
  //? if >=1.21.11 {
  /*public boolean doHurtTarget(net.minecraft.server.level.ServerLevel world, Entity target) {
    boolean hit = super.doHurtTarget(world, target);
    *///?} else {
  public boolean doHurtTarget(Entity target) {
    boolean hit = super.doHurtTarget(target);
    //?}
    if (hit && target instanceof LivingEntity living) {
      DuskwardConfig config = DuskwardConfig.active();
      boolean warded =
          config.lanternWardsDarkness
              && living.level() instanceof ServerLevel level
              && DawnLanternBlock.isWarded(level, living.blockPosition(), config.lanternRadius);
      if (!Lantern.wardsDarkness(warded, config)) {
        living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, DARKNESS_TICKS), this);
      }
    }
    return hit;
  }

  @Override
  //? if >=1.21.11 {
  /*public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
  *///?} else {
  public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
    //?}
    return false;
  }

  @Override
  protected SoundEvent getAmbientSound() {
    return SoundEvents.VEX_AMBIENT;
  }

  @Override
  protected SoundEvent getHurtSound(DamageSource source) {
    return SoundEvents.VEX_HURT;
  }

  @Override
  protected SoundEvent getDeathSound() {
    return SoundEvents.VEX_DEATH;
  }

  /** Senses players through walls, and never swaps the prey it already has for a nearer one. */
  private static final class HuntPlayerGoal extends NearestAttackableTargetGoal<Player> {
    HuntPlayerGoal(Mob mob) {
      super(mob, Player.class, false);
      targetConditions.ignoreLineOfSight();
    }

    @Override
    public boolean canUse() {
      return mob.getTarget() == null && super.canUse();
    }
  }

  private static final class GlideAttackGoal extends Goal {
    private static final int ATTACK_COOLDOWN_TICKS = 20;
    private static final double SIGHT_STOP_DISTANCE = 1.0D;
    private static final double BLIND_STOP_DISTANCE = 0.3D;
    private static final double SPEED_FACTOR = 0.8D;
    private static final double BLEND = 0.5D;
    private static final double HORIZONTAL_DRAG = 0.91D;
    private static final double VERTICAL_DRAG = 0.98D;

    private final Mob mob;
    private int attackCooldown;

    GlideAttackGoal(Mob mob) {
      this.mob = mob;
      setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
      LivingEntity target = mob.getTarget();
      return target != null && mob.canAttack(target);
    }

    @Override
    public void start() {
      mob.getNavigation().stop();
      attackCooldown = 0;
    }

    @Override
    public void stop() {
      mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
      return true;
    }

    @Override
    public void tick() {
      LivingEntity target = mob.getTarget();
      if (target == null) {
        return;
      }
      boolean sight = mob.hasLineOfSight(target);
      mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
      if (attackCooldown > 0) {
        attackCooldown--;
      }
      if (attackCooldown <= 0
          && mob.isWithinMeleeAttackRange(target)
          && (sight || mob.getBoundingBox().intersects(target.getBoundingBox()))) {
        //? if >=26.1 {
        /*mob.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT);
        *///?} else {
        mob.swing(InteractionHand.MAIN_HAND);
        //?}
        //? if >=1.21.11 {
        /*mob.doHurtTarget((ServerLevel) mob.level(), target);
        *///?} else {
        mob.doHurtTarget(target);
        //?}
        attackCooldown = ATTACK_COOLDOWN_TICKS;
      }
      glideToward(target, sight);
    }

    private void glideToward(LivingEntity target, boolean sight) {
      Vec3 offset = target.position().subtract(mob.position());
      double distance = offset.length();
      double stopDistance = sight ? SIGHT_STOP_DISTANCE : BLIND_STOP_DISTANCE;
      if (distance <= stopDistance || distance < 1.0E-6D) {
        return;
      }
      double speed = SPEED_FACTOR * mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
      Vec3 unit = offset.scale(1.0D / distance);
      double oldWeight = 1.0D - BLEND;
      double horizontalScale = (1.0D - oldWeight * HORIZONTAL_DRAG) / BLEND;
      double verticalScale = (1.0D - oldWeight * VERTICAL_DRAG) / BLEND;
      Vec3 desired =
          new Vec3(
              unit.x * speed * horizontalScale,
              unit.y * speed * verticalScale,
              unit.z * speed * horizontalScale);
      mob.setDeltaMovement(mob.getDeltaMovement().scale(oldWeight).add(desired.scale(BLEND)));
    }
  }
}
