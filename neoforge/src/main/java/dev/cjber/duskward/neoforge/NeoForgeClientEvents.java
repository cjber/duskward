package dev.cjber.duskward.neoforge;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.client.DuskMoteParticle;
import dev.cjber.duskward.client.DuskwardMobRenderer;
import dev.cjber.duskward.client.DuskwraithModel;
import dev.cjber.duskward.client.GloamhoundModel;
import dev.cjber.duskward.registry.ModEntities;
import dev.cjber.duskward.registry.ModParticles;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//? if >=26.1 {
/*import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?} else {
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
//?}

@EventBusSubscriber(modid = Duskward.MOD_ID, value = Dist.CLIENT)
public final class NeoForgeClientEvents {
  private NeoForgeClientEvents() {}

  @SubscribeEvent
  public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
    event.registerLayerDefinition(DuskwraithModel.LAYER, DuskwraithModel::createBodyLayer);
    event.registerLayerDefinition(GloamhoundModel.LAYER, GloamhoundModel::createBodyLayer);
  }

  @SubscribeEvent
  //? if >=26.1 {
  /*public static void registerProviders(RegisterEvent event) {
    event.register(ClientRegistries.ENTITY_RENDERER, registry -> {
      registry.register(EntityType.getKey(ModEntities.DUSKWRAITH), DuskwardMobRenderer.DUSKWRAITH);
      registry.register(EntityType.getKey(ModEntities.GLOAMHOUND), DuskwardMobRenderer.GLOAMHOUND);
    });
    event.register(ClientRegistries.PARTICLE_PROVIDER, registry ->
        registry.register(BuiltInRegistries.PARTICLE_TYPE.getKey(ModParticles.DUSK_MOTE),
            ParticleResources.instantiateSpriteParticleRegistration(
                ModParticles.DUSK_MOTE, DuskMoteParticle::provider)));
  }
  *///?} else {
  public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
    event.registerEntityRenderer(ModEntities.DUSKWRAITH, DuskwardMobRenderer.DUSKWRAITH);
    event.registerEntityRenderer(ModEntities.GLOAMHOUND, DuskwardMobRenderer.GLOAMHOUND);
  }

  @SubscribeEvent
  public static void registerParticles(RegisterParticleProvidersEvent event) {
    event.registerSpriteSet(ModParticles.DUSK_MOTE, DuskMoteParticle::provider);
  }
  //?}
}
