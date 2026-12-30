package dev.cjber.duskward.client;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.entity.DuskwraithEntity;
import dev.cjber.duskward.entity.GloamhoundEntity;
import net.minecraft.client.model.EntityModel;
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
*///?} else {
import net.minecraft.client.renderer.RenderType;
//?}
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

//? if >=1.21.11 {
/*public final class DuskwardMobRenderer<T extends Mob, M extends EntityModel<DuskwardMobRenderer.State>>
    extends MobRenderer<T, DuskwardMobRenderer.State, M> {
  static final class State extends LivingEntityRenderState {
    boolean aggressive;
  }

  @Override
  public State createRenderState() {
    return new State();
  }

  @Override
  public void extractRenderState(T entity, State state, float partialTick) {
    super.extractRenderState(entity, state, partialTick);
    state.aggressive = entity.isAggressive();
  }

  @Override
  public ResourceLocation getTextureLocation(State state) {
    return texture;
  }
*///?} else {
public final class DuskwardMobRenderer<T extends Mob, M extends EntityModel<T>>
    extends MobRenderer<T, M> {
  @Override
  public ResourceLocation getTextureLocation(T entity) {
    return texture;
  }
  //?}

  public static final EntityRendererProvider<DuskwraithEntity> DUSKWRAITH =
      context -> new DuskwardMobRenderer<>(
          context, new DuskwraithModel(context.bakeLayer(DuskwraithModel.LAYER)), 0.4F, "duskwraith");
  public static final EntityRendererProvider<GloamhoundEntity> GLOAMHOUND =
      context -> new DuskwardMobRenderer<>(
          context, new GloamhoundModel(context.bakeLayer(GloamhoundModel.LAYER)), 0.5F, "gloamhound");

  private final ResourceLocation texture;

  private DuskwardMobRenderer(
      EntityRendererProvider.Context context, M model, float shadowRadius, String name) {
    super(context, model, shadowRadius);
    texture = Duskward.id("textures/entity/" + name + ".png");
    ResourceLocation eyes = Duskward.id("textures/entity/" + name + "_eyes.png");
    //? if >=1.21.11 {
    /*RenderType layer = RenderTypes.eyes(eyes);
    *///?} else {
    RenderType layer = RenderType.eyes(eyes);
    //?}
    addLayer(
        new EyesLayer<>(this) {
          @Override
          public RenderType renderType() {
            return layer;
          }
        });
  }
}
