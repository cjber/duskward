package dev.cjber.duskward.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.cjber.duskward.world.DuskwardMessages;
import dev.cjber.duskward.world.DuskwardState;
import dev.cjber.duskward.world.DuskwardTracker;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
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
            .executes(context -> status(context.getSource()))
            .then(Commands.literal("status").executes(context -> status(context.getSource()))));
  }

  private static int status(CommandSourceStack source) throws CommandSyntaxException {
    ServerPlayer player = source.getPlayerOrException();
    DuskwardState state = DuskwardState.get(source.getServer());
    int nights = state.getNights(player.getUUID());
    int best = state.getBest(player.getUUID());
    boolean inside = DuskwardTracker.isInDuskward(player);
    boolean activeNight = inside && DuskwardTracker.isEncounterNight(player.serverLevel());
    source.sendSuccess(() -> DuskwardMessages.status(inside, activeNight, nights, best), false);
    return nights;
  }
}
