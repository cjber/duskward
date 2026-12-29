package dev.cjber.duskward.mixin;

import com.mojang.datafixers.util.Either;
import dev.cjber.duskward.world.DuskwardDimension;
import dev.cjber.duskward.world.DuskwardMessages;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Forge fires its bed event before validation. Cancel only after a valid bed sets the spawn. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
  @Inject(
      method = "startSleepInBed",
      at = @At(
          value = "INVOKE",
          //? if >=1.21.11 {
          /*target = "Lnet/minecraft/server/level/ServerPlayer;setRespawnPosition(Lnet/minecraft/server/level/ServerPlayer$RespawnConfig;Z)V",
          *///?} else {
          target = "Lnet/minecraft/server/level/ServerPlayer;setRespawnPosition(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/core/BlockPos;FZZ)V",
          //?}
          shift = At.Shift.AFTER),
      cancellable = true)
  private void duskward$keepSpawn(CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> cir) {
    ServerPlayer player = (ServerPlayer) (Object) this;
    if (DuskwardDimension.isDuskward(player.level())) {
      DuskwardMessages.overlay(player, DuskwardMessages.noSleep());
      cir.setReturnValue(Either.left(Player.BedSleepingProblem.OTHER_PROBLEM));
    }
  }
}
