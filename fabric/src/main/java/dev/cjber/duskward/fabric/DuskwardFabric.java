package dev.cjber.duskward.fabric;

import dev.cjber.duskward.command.DuskwardCommand;
import dev.cjber.duskward.config.DuskwardConfig;
import dev.cjber.duskward.entity.DuskwraithEntity;
import dev.cjber.duskward.entity.GloamhoundEntity;
import dev.cjber.duskward.registry.ModBlocks;
import dev.cjber.duskward.registry.ModEntities;
import dev.cjber.duskward.registry.ModFeatures;
import dev.cjber.duskward.registry.ModItems;
import dev.cjber.duskward.registry.ModParticles;
//? if <=1.20.1 {
/*import dev.cjber.duskward.world.DuskwardPortalHelper;
*///?}
import dev.cjber.duskward.world.DuskwardTracker;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
*///?} else {
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
//?}
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class DuskwardFabric implements ModInitializer {
  //? if <1.21.11 {
  // These Fabric versions allow saved entities without a vanilla data fixer.
  private static <T extends net.minecraft.world.entity.Entity>
      net.minecraft.world.entity.EntityType<T> createMonster(ModEntities.Monster<T> monster) {
    //? if <=1.20.1 {
    /*return net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder
        .create(net.minecraft.world.entity.MobCategory.MONSTER, monster.factory())
        .dimensions(net.minecraft.world.entity.EntityDimensions.scalable(monster.width(), monster.height()))
        .trackRangeChunks(8)
        .build();
    *///?} else {
    return monster.builder().build(null);
    //?}
  }
  //?}

  @Override
  public void onInitialize() {
    DuskwardTracker.register(DuskwardConfig.load(FabricLoader.getInstance().getConfigDir()));
    ModBlocks.register((id, block) -> Registry.register(BuiltInRegistries.BLOCK, id, block));
    ModItems.register((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
    //? if >=26.1 {
    /*ModFeatures.register((id, codec) -> Registry.register(BuiltInRegistries.FEATURE_TYPE, id, codec));
    *///?} else {
    ModFeatures.register((id, feature) -> Registry.register(BuiltInRegistries.FEATURE, id, feature));
    //?}
    ModParticles.register((id, particle) -> Registry.register(BuiltInRegistries.PARTICLE_TYPE, id, particle));
    //? if >=1.21.11 {
    /*ModEntities.register((id, type) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type));
    *///?} else {
    ModEntities.register(
        (id, type) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type),
        DuskwardFabric::createMonster);
    //?}
    FabricDefaultAttributeRegistry.register(ModEntities.DUSKWRAITH, DuskwraithEntity.createAttributes());
    FabricDefaultAttributeRegistry.register(ModEntities.GLOAMHOUND, GloamhoundEntity.createAttributes());
    //? if >=26.1 {
    /*ModItems.tabs((tab, items) -> CreativeModeTabEvents.modifyOutputEvent(tab)
    *///?} else {
    ModItems.tabs((tab, items) -> ItemGroupEvents.modifyEntriesEvent(tab)
    //?}
        .register(entries -> items.forEach(entries::accept)));
    //? if <=1.20.1 {
    /*DuskwardPortalHelper.setTransfer(net.fabricmc.fabric.api.dimension.v1.FabricDimensions::teleport);
    *///?}
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registry, environment) -> DuskwardCommand.register(dispatcher));
    // Remove daytime mobs before they can act. The end tick catches later arrivals.
    //? if >=26.1 {
    /*ServerTickEvents.START_LEVEL_TICK.register(DuskwardTracker::discardPendingMobs);
    ServerTickEvents.END_LEVEL_TICK.register(DuskwardTracker::tickDuskwardLevel);
    *///?} else {
    ServerTickEvents.START_WORLD_TICK.register(DuskwardTracker::discardPendingMobs);
    ServerTickEvents.END_WORLD_TICK.register(DuskwardTracker::tickDuskwardLevel);
    //?}
    ServerTickEvents.END_SERVER_TICK.register(DuskwardTracker::tickServer);
    ServerEntityEvents.ENTITY_LOAD.register(DuskwardTracker::onEntityLoad);
    ServerLivingEntityEvents.AFTER_DEATH.register(DuskwardTracker::onDeath);
    ServerEntityEvents.ENTITY_UNLOAD.register(DuskwardTracker::onEntityUnload);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> DuskwardTracker.resetCaches());
  }
}
