package dev.cjber.duskward.entity;

import dev.cjber.duskward.block.DawnLanternBlock;
import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.logic.Lantern;
import net.minecraft.server.level.ServerLevel;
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
 * A hooded spectre that comes from the fourth night. It is quick, and every hit it lands blinds its
 * target with Darkness. Its Dusk Essence is the fuel for a Dawn Lantern.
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
    goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
    goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
    goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
    goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    targetSelector.addGoal(1, new HurtByTargetGoal(this));
    targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
  }

  @Override
  public boolean doHurtTarget(Entity target) {
    boolean hit = super.doHurtTarget(target);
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
  public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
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
}
