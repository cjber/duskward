package dev.cjber.duskward.neoforge;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.command.DuskwardCommand;
import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.entity.DuskwraithEntity;
import dev.cjber.duskward.entity.GloamhoundEntity;
import dev.cjber.duskward.registry.ModBlocks;
import dev.cjber.duskward.registry.ModEntities;
import dev.cjber.duskward.registry.ModFeatures;
import dev.cjber.duskward.registry.ModItems;
import dev.cjber.duskward.registry.ModParticles;
//? if <1.21.11 {
import dev.cjber.duskward.world.DuskwardDimension;
import dev.cjber.duskward.world.DuskwardMessages;
//?}
import dev.cjber.duskward.world.DuskwardTracker;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
//? if <1.21.11 {
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
//?}
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
//? if <1.21.11 {
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
//?}
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Duskward.MOD_ID)
public final class DuskwardNeoForge {
  public DuskwardNeoForge(IEventBus bus) {
    DuskwardTracker.register(DuskwardConfig.load(FMLPaths.CONFIGDIR.get()));
    bus.addListener(this::register);
    bus.addListener((EntityAttributeCreationEvent event) -> {
      event.put(ModEntities.DUSKWRAITH, DuskwraithEntity.createAttributes().build());
      event.put(ModEntities.GLOAMHOUND, GloamhoundEntity.createAttributes().build());
    });
    bus.addListener((BuildCreativeModeTabContentsEvent event) -> ModItems.tabs((tab, items) -> {
      if (event.getTabKey().equals(tab)) {
        items.forEach(event::accept);
      }
    }));
    var events = NeoForge.EVENT_BUS;
    events.addListener((RegisterCommandsEvent event) -> DuskwardCommand.register(event.getDispatcher()));
    events.addListener((LevelTickEvent.Pre event) -> {
      if (event.getLevel() instanceof ServerLevel level) {
        DuskwardTracker.discardPendingMobs(level);
      }
    });
    events.addListener((LevelTickEvent.Post event) -> {
      if (event.getLevel() instanceof ServerLevel level) {
        DuskwardTracker.tickDuskwardLevel(level);
      }
    });
    events.addListener((ServerTickEvent.Post event) -> DuskwardTracker.tickServer(event.getServer()));
    events.addListener((EntityJoinLevelEvent event) -> {
      if (event.getLevel() instanceof ServerLevel level) {
        DuskwardTracker.onEntityLoad(event.getEntity(), level);
      }
    });
    events.addListener((EntityLeaveLevelEvent event) -> {
      if (event.getLevel() instanceof ServerLevel level) {
        DuskwardTracker.onEntityUnload(event.getEntity(), level);
      }
    });
    // The kill counts even when another mod cancels its drops; bonus loot joins the event drops.
    events.addListener(EventPriority.NORMAL, true, LivingDropsEvent.class,
        event -> DuskwardTracker.onDeath(
            event.getEntity(),
            event.getSource(),
            event.isCanceled() ? null : event.getDrops()::add));
    //? if <1.21.11 {
    // NeoForge posts this after validating the bed and setting the respawn point.
    events.addListener((CanPlayerSleepEvent event) -> {
      if (!DuskwardDimension.isDuskward(event.getLevel())) return;
      var problem = event.getProblem();
      if (problem == BedSleepingProblem.TOO_FAR_AWAY
          || problem == BedSleepingProblem.OBSTRUCTED
          || problem == BedSleepingProblem.OTHER_PROBLEM) return;
      DuskwardMessages.overlay(event.getEntity(), DuskwardMessages.noSleep());
      event.setProblem(BedSleepingProblem.OTHER_PROBLEM);
    });
    //?}
    events.addListener((ServerStoppedEvent event) -> DuskwardTracker.resetCaches());
  }

  private void register(RegisterEvent event) {
    event.register(Registries.BLOCK, registry -> ModBlocks.register(registry::register));
    event.register(Registries.ITEM, registry -> ModItems.register(registry::register));
    event.register(Registries.ENTITY_TYPE, registry -> ModEntities.register(registry::register));
    event.register(Registries.PARTICLE_TYPE, registry -> ModParticles.register(registry::register));
    //? if >=26.1 {
    /*event.register(Registries.FEATURE_TYPE, registry -> ModFeatures.register(registry::register));
    *///?} else {
    event.register(Registries.FEATURE, registry -> ModFeatures.register(registry::register));
    //?}
  }
}
