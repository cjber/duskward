package dev.cjber.duskward.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
//? if >=1.21.11 {
/*import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
*///?} else {
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
//?}
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;

/** A pale mote that rises slowly from the ground of the Duskward and fades out, lit from within. */
//? if >=1.21.11 {
/*public final class DuskMoteParticle extends SingleQuadParticle {
*///?} else {
public final class DuskMoteParticle extends TextureSheetParticle {
  //?}
  private static final int FULL_BRIGHT = 15728880;

  //? if >=1.21.11 {
  /*private DuskMoteParticle(
      ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) {
    super(level, x, y, z, sprite);
  *///?} else {
  private DuskMoteParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
    super(level, x, y, z);
    pickSprite(sprites);
    //?}
    this.lifetime = 80 + random.nextInt(60);
    this.quadSize = 0.04F + random.nextFloat() * 0.04F;
    this.yd = 0.006 + random.nextDouble() * 0.01;
    this.xd = (random.nextDouble() - 0.5) * 0.004;
    this.zd = (random.nextDouble() - 0.5) * 0.004;
    this.hasPhysics = false;
  }

  @Override
  public void tick() {
    super.tick();
    this.alpha = 1.0F - (float) age / (float) lifetime;
  }

  @Override
  //? if >=1.21.11 {
  /*protected Layer getLayer() {
    return Layer.TRANSLUCENT;
  }
  *///?} else {
  public ParticleRenderType getRenderType() {
    return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
  }
  //?}

  @Override
  //? if >=26.1 {
  /*protected int getLightCoords(float partialTick) {
  *///?} else {
  protected int getLightColor(float partialTick) {
    //?}
    return FULL_BRIGHT;
  }

  public static ParticleProvider<SimpleParticleType> provider(SpriteSet sprites) {
    //? if >=1.21.11 {
    /*return (type, level, x, y, z, dx, dy, dz, random) ->
        new DuskMoteParticle(level, x, y, z, sprites.get(random));
    *///?} else {
    return (type, level, x, y, z, dx, dy, dz) -> new DuskMoteParticle(level, x, y, z, sprites);
    //?}
  }
}
