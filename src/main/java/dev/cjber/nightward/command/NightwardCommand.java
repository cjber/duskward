package dev.cjber.nightward.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.cjber.nightward.logic.Escalation;
import dev.cjber.nightward.world.NightwardState;
import dev.cjber.nightward.world.NightwardTracker;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class NightwardCommand {
  private NightwardCommand() {}

  public static void register() {
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess, environment) -> register(dispatcher));
  }

  private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    dispatcher.register(
        Commands.literal("nightward")
            .then(Commands.literal("status").executes(context -> status(context.getSource()))));
  }

  private static int status(CommandSourceStack source) throws CommandSyntaxException {
    ServerPlayer player = source.getPlayerOrException();
    int nights = NightwardState.get(source.getServer()).getNights(player.getUUID());
    int nextNight = Escalation.nightNumber(nights);
    String where =
        NightwardTracker.isInNightward(player) ? "in the Nightward" : "outside the Nightward";
    source.sendSuccess(
        () ->
            Component.literal(
                "You are "
                    + where
                    + ". Nights survived: "
                    + nights
                    + ". Next night: "
                    + nextNight
                    + "."),
        false);
    return nights;
  }
}
