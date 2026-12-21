package dev.cjber.duskward.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.cjber.duskward.logic.Escalation;
import dev.cjber.duskward.world.DuskwardState;
import dev.cjber.duskward.world.DuskwardTracker;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class DuskwardCommand {
  private DuskwardCommand() {}

  public static void register() {
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess, environment) -> register(dispatcher));
  }

  private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    dispatcher.register(
        Commands.literal("duskward")
            .then(Commands.literal("status").executes(context -> status(context.getSource()))));
  }

  private static int status(CommandSourceStack source) throws CommandSyntaxException {
    ServerPlayer player = source.getPlayerOrException();
    DuskwardState state = DuskwardState.get(source.getServer());
    int nights = state.getNights(player.getUUID());
    int best = state.getBest(player.getUUID());
    int nextNight = Escalation.nightNumber(nights);
    String key;
    if (DuskwardTracker.isInDuskward(player)) {
      key =
          DuskwardTracker.isEncounterNight(player.serverLevel())
              ? "command.duskward.status.in.night"
              : "command.duskward.status.in";
    } else {
      key = "command.duskward.status.out";
    }
    source.sendSuccess(() -> Component.translatable(key, nights, best, nextNight), false);
    return nights;
  }
}
