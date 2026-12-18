package dev.cjber.duskward.registry;

import dev.cjber.duskward.Duskward;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public final class ModParticles {
  /** The motes that drift up from the ground of the Duskward, the biome's ambient particle. */
  public static final SimpleParticleType DUSK_MOTE =
      Registry.register(
          BuiltInRegistries.PARTICLE_TYPE,
          new ResourceLocation(Duskward.MOD_ID, "dusk_mote"),
          FabricParticleTypes.simple());

  private ModParticles() {}

  public static void init() {}
}
