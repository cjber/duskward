package dev.cjber.duskward.fabric;

import dev.cjber.duskward.client.DuskMoteParticle;
import dev.cjber.duskward.client.DuskwardMobRenderer;
import dev.cjber.duskward.client.DuskwraithModel;
import dev.cjber.duskward.client.GloamhoundModel;
import dev.cjber.duskward.registry.ModEntities;
import dev.cjber.duskward.registry.ModParticles;
import net.fabricmc.api.ClientModInitializer;
//? if >=26.4 {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.EntityType;
*///?} elif >=1.21.11 {
/*import net.minecraft.client.renderer.entity.EntityRenderers;
*///?}
//? if >=26.1 {
/*import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
*///?} else {
import dev.cjber.duskward.registry.ModBlocks;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
//? if >=1.21.11 {
/*import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
*///?} else {
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;
//?}
//?}

public final class DuskwardFabricClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    //? if >=26.4 {
    /*Registry.register(BuiltInClientRegistries.ENTITY_RENDERER,
        EntityType.getKey(ModEntities.DUSKWRAITH), DuskwardMobRenderer.DUSKWRAITH);
    Registry.register(BuiltInClientRegistries.ENTITY_RENDERER,
        EntityType.getKey(ModEntities.GLOAMHOUND), DuskwardMobRenderer.GLOAMHOUND);
    *///?} elif >=1.21.11 {
    /*EntityRenderers.register(ModEntities.DUSKWRAITH, DuskwardMobRenderer.DUSKWRAITH);
    EntityRenderers.register(ModEntities.GLOAMHOUND, DuskwardMobRenderer.GLOAMHOUND);
    *///?}
    //? if >=26.1 {
    /*ModelLayerRegistry.registerModelLayer(DuskwraithModel.LAYER, DuskwraithModel::createBodyLayer);
    ModelLayerRegistry.registerModelLayer(GloamhoundModel.LAYER, GloamhoundModel::createBodyLayer);
    ParticleProviderRegistry.getInstance()
        .register(ModParticles.DUSK_MOTE, DuskMoteParticle::provider);
    *///?} else {
    //? if >=1.21.11 {
    /*BlockRenderLayerMap.putBlock(ModBlocks.DUSKWARD_PORTAL, ChunkSectionLayer.TRANSLUCENT);
    BlockRenderLayerMap.putBlocks(ChunkSectionLayer.CUTOUT, ModBlocks.DAWN_LANTERN, ModBlocks.DUSKBLOOM);
    *///?} else {
    BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DUSKWARD_PORTAL, RenderType.translucent());
    BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DAWN_LANTERN, RenderType.cutout());
    BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DUSKBLOOM, RenderType.cutout());
    EntityRendererRegistry.register(ModEntities.DUSKWRAITH, DuskwardMobRenderer.DUSKWRAITH);
    EntityRendererRegistry.register(ModEntities.GLOAMHOUND, DuskwardMobRenderer.GLOAMHOUND);
    //?}
    EntityModelLayerRegistry.registerModelLayer(
        DuskwraithModel.LAYER, DuskwraithModel::createBodyLayer);
    EntityModelLayerRegistry.registerModelLayer(
        GloamhoundModel.LAYER, GloamhoundModel::createBodyLayer);
    ParticleFactoryRegistry.getInstance()
        .register(ModParticles.DUSK_MOTE, DuskMoteParticle::provider);
    //?}
  }
}
