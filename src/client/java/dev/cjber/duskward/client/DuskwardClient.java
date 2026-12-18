package dev.cjber.duskward.client;

import dev.cjber.duskward.registry.ModBlocks;
import dev.cjber.duskward.registry.ModEntities;
import dev.cjber.duskward.registry.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;

public final class DuskwardClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DUSKWARD_PORTAL, RenderType.translucent());
    BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DAWN_LANTERN, RenderType.cutout());
    EntityModelLayerRegistry.registerModelLayer(
        DuskwraithModel.LAYER, DuskwraithModel::createBodyLayer);
    EntityRendererRegistry.register(ModEntities.DUSKWRAITH, DuskwraithRenderer::new);
    EntityModelLayerRegistry.registerModelLayer(
        GloamhoundModel.LAYER, GloamhoundModel::createBodyLayer);
    EntityRendererRegistry.register(ModEntities.GLOAMHOUND, GloamhoundRenderer::new);
    BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DUSKBLOOM, RenderType.cutout());
    ParticleFactoryRegistry.getInstance()
        .register(ModParticles.DUSK_MOTE, DuskMoteParticle.factory());
  }
}
