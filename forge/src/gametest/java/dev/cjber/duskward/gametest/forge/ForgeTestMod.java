package dev.cjber.duskward.gametest.forge;

import dev.cjber.duskward.gametest.DuskwardGameTests;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("duskward_test")
public final class ForgeTestMod {
  @SuppressWarnings("removal")
  public ForgeTestMod() {
    IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
    modBus.addListener((RegisterGameTestsEvent event) -> event.register(ForgeGameTests.class));
    MinecraftForge.EVENT_BUS.addListener(
        EventPriority.HIGH,
        (LivingDropsEvent event) -> {
          if (event.getEntity().getTags().contains(DuskwardGameTests.CANCEL_DROPS_TAG)) {
            event.setCanceled(true);
          }
        });
  }
}
