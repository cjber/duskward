package dev.cjber.nightward.mixin;

import dev.cjber.nightward.world.NightwardDimension;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Nightward's hostile spawns are controlled by NightwardSpawner so day stays peaceful and each
 * night scales with the player's streak. Block vanilla monster spawns in the dimension.
 */
@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
  @Inject(method = "spawnCategoryForChunk", at = @At("HEAD"), cancellable = true)
  private static void nightward$blockNaturalMonsters(
      MobCategory category,
      ServerLevel level,
      LevelChunk chunk,
      NaturalSpawner.SpawnPredicate predicate,
      NaturalSpawner.AfterSpawnCallback callback,
      CallbackInfo ci) {
    if (category == MobCategory.MONSTER && NightwardDimension.isNightward(level)) {
      ci.cancel();
    }
  }
}
