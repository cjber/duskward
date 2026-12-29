package dev.cjber.duskward.registry;

import dev.cjber.duskward.Duskward;
import java.util.function.BiConsumer;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;

public final class ModParticles {
  /** The motes that drift up from the ground of the Duskward, the biome's ambient particle. */
  public static SimpleParticleType DUSK_MOTE;

  private ModParticles() {}

  public static void register(BiConsumer<ResourceLocation, SimpleParticleType> registry) {
    DUSK_MOTE = new SimpleParticleType(false) {};
    registry.accept(Duskward.id("dusk_mote"), DUSK_MOTE);
  }
}
