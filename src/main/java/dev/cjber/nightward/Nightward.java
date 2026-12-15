package dev.cjber.nightward;

import dev.cjber.nightward.command.NightwardCommand;
import dev.cjber.nightward.config.NightwardConfig;
import dev.cjber.nightward.registry.ModBlocks;
import dev.cjber.nightward.registry.ModItems;
import dev.cjber.nightward.world.NightwardTracker;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Nightward implements ModInitializer {
  public static final String MOD_ID = "nightward";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  @Override
  public void onInitialize() {
    NightwardConfig config = NightwardConfig.load();
    ModBlocks.init();
    ModItems.init();
    NightwardTracker.register(config);
    NightwardCommand.register();
  }
}
