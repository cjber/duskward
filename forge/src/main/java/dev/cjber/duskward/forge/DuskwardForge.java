package dev.cjber.duskward.forge;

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
import dev.cjber.duskward.world.DuskwardPortalHelper;
import dev.cjber.duskward.world.DuskwardTracker;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.RegisterEvent;

@Mod(Duskward.MOD_ID)
public final class DuskwardForge {
  @SuppressWarnings("removal")
  public DuskwardForge() {
    DuskwardTracker.register(DuskwardConfig.load(FMLPaths.CONFIGDIR.get()));
    DuskwardPortalHelper.setTransfer(
        (entity, level, info) -> entity.changeDimension(level, new Transfer(info)));
    var bus = FMLJavaModLoadingContext.get().getModEventBus();
    bus.addListener(this::register);
    bus.addListener((EntityAttributeCreationEvent event) -> {
      event.put(ModEntities.DUSKWRAITH, DuskwraithEntity.createAttributes().build());
      event.put(ModEntities.GLOAMHOUND, GloamhoundEntity.createAttributes().build());
    });
    bus.addListener((BuildCreativeModeTabContentsEvent event) ->
        ModItems.tabs((tab, items) -> {
          if (event.getTabKey().equals(tab)) {
            items.forEach(event::accept);
          }
        }));
    var events = MinecraftForge.EVENT_BUS;
    events.addListener(
        (RegisterCommandsEvent event) -> DuskwardCommand.register(event.getDispatcher()));
    events.addListener((TickEvent.LevelTickEvent event) -> {
      if (event.level instanceof ServerLevel level) {
        if (event.phase == TickEvent.Phase.START) {
          DuskwardTracker.discardPendingMobs(level);
        } else {
          DuskwardTracker.tickDuskwardLevel(level);
        }
      }
    });
    events.addListener((TickEvent.ServerTickEvent event) -> {
      if (event.phase == TickEvent.Phase.END) {
        DuskwardTracker.tickServer(event.getServer());
      }
    });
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
    events.addListener(
        EventPriority.NORMAL,
        true,
        LivingDropsEvent.class,
        event ->
            DuskwardTracker.onDeath(
                event.getEntity(),
                event.getSource(),
                event.isCanceled() ? null : event.getDrops()::add));
    events.addListener((ServerStoppedEvent event) -> DuskwardTracker.resetCaches());
  }

  private void register(RegisterEvent event) {
    event.register(Registries.BLOCK, registry -> ModBlocks.register(registry::register));
    event.register(Registries.ITEM, registry -> ModItems.register(registry::register));
    event.register(Registries.ENTITY_TYPE, registry -> ModEntities.register(registry::register));
    event.register(Registries.PARTICLE_TYPE, registry -> ModParticles.register(registry::register));
    event.register(Registries.FEATURE, registry -> ModFeatures.register(registry::register));
  }

  private record Transfer(PortalInfo target) implements ITeleporter {
    @Override
    public PortalInfo getPortalInfo(
        Entity entity, ServerLevel level, Function<ServerLevel, PortalInfo> vanilla) {
      return target;
    }

    @Override
    public Entity placeEntity(
        Entity entity,
        ServerLevel from,
        ServerLevel to,
        float yaw,
        Function<Boolean, Entity> reposition) {
      return reposition.apply(false);
    }
  }
}
