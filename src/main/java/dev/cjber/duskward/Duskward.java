package dev.cjber.duskward;

import dev.cjber.duskward.command.DuskwardCommand;
import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.registry.ModBlocks;
import dev.cjber.duskward.registry.ModEntities;
import dev.cjber.duskward.registry.ModFeatures;
import dev.cjber.duskward.registry.ModItems;
import dev.cjber.duskward.registry.ModParticles;
import dev.cjber.duskward.world.DuskwardTracker;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Duskward implements ModInitializer {
  public static final String MOD_ID = "duskward";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  @Override
  public void onInitialize() {
    DuskwardConfig config = DuskwardConfig.load();
    ModBlocks.init();
    ModEntities.init();
    ModFeatures.init();
    ModParticles.init();
    ModItems.init();
    DuskwardTracker.register(config);
    DuskwardCommand.register();
  }
}
