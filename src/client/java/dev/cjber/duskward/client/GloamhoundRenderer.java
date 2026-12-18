package dev.cjber.duskward.client;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.entity.GloamhoundEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public final class GloamhoundRenderer extends MobRenderer<GloamhoundEntity, GloamhoundModel> {
  private static final ResourceLocation TEXTURE =
      new ResourceLocation(Duskward.MOD_ID, "textures/entity/gloamhound.png");
  private static final RenderType EYES =
      RenderType.eyes(new ResourceLocation(Duskward.MOD_ID, "textures/entity/gloamhound_eyes.png"));

  public GloamhoundRenderer(EntityRendererProvider.Context context) {
    super(context, new GloamhoundModel(context.bakeLayer(GloamhoundModel.LAYER)), 0.5F);
    addLayer(
        new EyesLayer<>(this) {
          @Override
          public RenderType renderType() {
            return EYES;
          }
        });
  }

  @Override
  public ResourceLocation getTextureLocation(GloamhoundEntity entity) {
    return TEXTURE;
  }
}
