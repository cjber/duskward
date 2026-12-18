package dev.cjber.duskward.client;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** A pale mote that rises slowly from the ground of the Duskward and fades out, lit from within. */
public final class DuskMoteParticle extends TextureSheetParticle {
  private static final int FULL_BRIGHT = 15728880;

  private DuskMoteParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
    super(level, x, y, z);
    this.lifetime = 80 + random.nextInt(60);
    this.quadSize = 0.04F + random.nextFloat() * 0.04F;
    this.yd = 0.006 + random.nextDouble() * 0.01;
    this.xd = (random.nextDouble() - 0.5) * 0.004;
    this.zd = (random.nextDouble() - 0.5) * 0.004;
    this.hasPhysics = false;
    pickSprite(sprites);
  }

  @Override
  public void tick() {
    super.tick();
    this.alpha = 1.0F - (float) age / (float) lifetime;
  }

  @Override
  public ParticleRenderType getRenderType() {
    return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
  }

  @Override
  protected int getLightColor(float partialTick) {
    return FULL_BRIGHT;
  }

  public static ParticleFactoryRegistry.PendingParticleFactory<SimpleParticleType> factory() {
    return sprites ->
        (type, level, x, y, z, dx, dy, dz) -> new DuskMoteParticle(level, x, y, z, sprites);
  }
}
