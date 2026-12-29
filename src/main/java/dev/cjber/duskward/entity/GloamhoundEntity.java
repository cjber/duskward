package dev.cjber.duskward.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * A lean hound of the Duskward that runs down anyone in the open. It is faster than a player on
 * foot and every bite slows its target, so running from a pack does not work for long.
 */
public final class GloamhoundEntity extends Monster {
  public static final int SLOW_TICKS = 60;

  public GloamhoundEntity(EntityType<? extends GloamhoundEntity> type, Level level) {
    super(type, level);
    this.xpReward = 5;
  }

  public static AttributeSupplier.Builder createAttributes() {
    return Monster.createMonsterAttributes()
        .add(Attributes.MAX_HEALTH, 16.0)
        .add(Attributes.MOVEMENT_SPEED, 0.36)
        .add(Attributes.ATTACK_DAMAGE, 3.0)
        .add(Attributes.FOLLOW_RANGE, 36.0);
  }

  @Override
  protected void registerGoals() {
    goalSelector.addGoal(0, new FloatGoal(this));
    goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false));
    goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
    goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
    goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    targetSelector.addGoal(1, new HurtByTargetGoal(this));
    targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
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
      //? if >=1.21.11 {
      /*var slowness = MobEffects.SLOWNESS;
      *///?} else {
      var slowness = MobEffects.MOVEMENT_SLOWDOWN;
      //?}
      living.addEffect(new MobEffectInstance(slowness, SLOW_TICKS, 1), this);
    }
    return hit;
  }

  //? if >=1.21.11 {
  /*private static final net.minecraft.world.entity.animal.wolf.WolfSoundVariant WOLF =
      SoundEvents.WOLF_SOUNDS.get(net.minecraft.world.entity.animal.wolf.WolfSoundVariants.SoundSet.CLASSIC);
  *///?}

  @Override
  protected SoundEvent getAmbientSound() {
    //? if >=26.4 {
    /*return WOLF.adultSounds().growlSound().orElseThrow().value();
    *///?} elif >=26.3 {
    /*return WOLF.adultSounds().growlSound().value();
    *///?} elif >=1.21.11 {
    /*return WOLF.growlSound().value();
    *///?} else {
    return SoundEvents.WOLF_GROWL;
    //?}
  }

  @Override
  protected SoundEvent getHurtSound(DamageSource source) {
    //? if >=26.4 {
    /*return WOLF.adultSounds().hurtSound().orElseThrow().value();
    *///?} elif >=26.3 {
    /*return WOLF.adultSounds().hurtSound().value();
    *///?} elif >=1.21.11 {
    /*return WOLF.hurtSound().value();
    *///?} else {
    return SoundEvents.WOLF_HURT;
    //?}
  }

  @Override
  protected SoundEvent getDeathSound() {
    //? if >=26.4 {
    /*return WOLF.adultSounds().deathSound().orElseThrow().value();
    *///?} elif >=26.3 {
    /*return WOLF.adultSounds().deathSound().value();
    *///?} elif >=1.21.11 {
    /*return WOLF.deathSound().value();
    *///?} else {
    return SoundEvents.WOLF_DEATH;
    //?}
  }
}
