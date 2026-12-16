package dev.cjber.nightward.gametest.mixin;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.server.WorldLoader;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fabric's game test server bakes the flat preset against an empty level stem registry, which drops
 * mod data pack dimensions. Bake it against the loaded datapack registry instead so the Nightward
 * dimension exists during tests, as it does in a normal world.
 */
@Mixin(GameTestServer.class)
public abstract class GameTestServerMixin {
  @Shadow @Final private static WorldOptions WORLD_OPTIONS;

  @Inject(method = "method_40377", at = @At("HEAD"), cancellable = true)
  private static void nightward$includeDatapackDimensions(
      LevelSettings settings,
      WorldLoader.DataLoadContext context,
      CallbackInfoReturnable<WorldLoader.DataLoadOutput<PrimaryLevelData>> cir) {
    Registry<LevelStem> levelStems =
        context.datapackDimensions().registryOrThrow(Registries.LEVEL_STEM);
    WorldDimensions flat =
        context
            .datapackWorldgen()
            .registryOrThrow(Registries.WORLD_PRESET)
            .getHolderOrThrow(WorldPresets.FLAT)
            .value()
            .createWorldDimensions();
    WorldDimensions.Complete complete = flat.bake(levelStems);
    PrimaryLevelData data =
        new PrimaryLevelData(
            settings, WORLD_OPTIONS, complete.specialWorldProperty(), complete.lifecycle());
    cir.setReturnValue(new WorldLoader.DataLoadOutput<>(data, complete.dimensionsRegistryAccess()));
  }
}
