package dev.cjber.duskward.forge;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.client.DuskMoteParticle;
import dev.cjber.duskward.client.DuskwardMobRenderer;
import dev.cjber.duskward.client.DuskwraithModel;
import dev.cjber.duskward.client.GloamhoundModel;
import dev.cjber.duskward.registry.ModEntities;
import dev.cjber.duskward.registry.ModParticles;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
    modid = Duskward.MOD_ID,
    bus = Mod.EventBusSubscriber.Bus.MOD,
    value = Dist.CLIENT)
public final class ForgeClientEvents {
  private ForgeClientEvents() {}

  @SubscribeEvent
  public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
    event.registerLayerDefinition(DuskwraithModel.LAYER, DuskwraithModel::createBodyLayer);
    event.registerLayerDefinition(GloamhoundModel.LAYER, GloamhoundModel::createBodyLayer);
  }

  @SubscribeEvent
  public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
    event.registerEntityRenderer(ModEntities.DUSKWRAITH, DuskwardMobRenderer.DUSKWRAITH);
    event.registerEntityRenderer(ModEntities.GLOAMHOUND, DuskwardMobRenderer.GLOAMHOUND);
  }

  @SubscribeEvent
  public static void registerParticles(RegisterParticleProvidersEvent event) {
    event.registerSpriteSet(ModParticles.DUSK_MOTE, DuskMoteParticle::provider);
  }
}
