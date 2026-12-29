package dev.cjber.duskward.gametest.mixin;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.server.WorldLoader;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The flat test preset bakes an empty dimension registry. Include the loaded data pack stems. */
@Mixin(GameTestServer.class)
public abstract class GameTestServerMixin {
  @Redirect(
      // Loom's intermediary and official names for the world loader callback.
      method = {"method_40377", "lambda$create$1"},
      allow = 1,
      at = @At(value = "INVOKE",
          target = "Lnet/minecraft/world/level/levelgen/WorldDimensions;bake(Lnet/minecraft/core/Registry;)Lnet/minecraft/world/level/levelgen/WorldDimensions$Complete;"))
  private static WorldDimensions.Complete duskward$includeDatapackDimensions(
      WorldDimensions preset, Registry<LevelStem> empty, LevelSettings settings,
      WorldLoader.DataLoadContext context) {
    //? if >=1.21.11 {
    /*return preset.bake(context.datapackDimensions().lookupOrThrow(Registries.LEVEL_STEM));
    *///?} else {
    return preset.bake(context.datapackDimensions().registryOrThrow(Registries.LEVEL_STEM));
    //?}
  }
}
